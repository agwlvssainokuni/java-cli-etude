# java-cli-etude

Spring Boot の実行可能 JAR で、サブコマンドを実行する CLI の仕組みです。アプリケーションが依存するライブラリとして作っています。

仕組みを使うアプリケーションの事例は [examples/cli-sample](examples/cli-sample/README.md) にあります（サブコマンド `hello`・`count-lines`）。

仕組みの仕様（ゼロから作り直せる粒度の、公開 API と観察できる振る舞い）は [docs/specification.md](docs/specification.md) にあります。

## ビルド

ファイル操作の基盤 [java-file-space-manager](https://github.com/agwlvssainokuni/java-file-space-manager) を git submodule（`vendor/java-file-space-manager`）に置き、Gradle の複合ビルド（`includeBuild`）で取り込みます。

```sh
git submodule update --init
./gradlew build                          # 仕組み：build/libs/java-cli-etude-0.0.0.jar（と testFixtures の jar）
(cd examples/cli-sample && ./gradlew build)   # 事例：examples/cli-sample/build/libs/cli-sample.jar
```

事例は別の Gradle のビルドです。仕組みのビルドを複合ビルドで取り込み、仕組みはさらに基盤を取り込みます。

CI（`.github/workflows/ci.yml`）は、`main` への push と pull request のたびに、Ubuntu・macOS・Windows で仕組みと事例をそれぞれ `./gradlew build` し、PCL を `python3 docs/pcl/tools/generate.py --check` で検査します。

## 使い方

```sh
java -jar <アプリケーションの jar> [--spring.prop=value ...] <subcommand> [name=value ...]
```

- `--` で始まる引数は Spring Boot のパラメータ（`--aaa.bbb=ccc`）です。位置はどこでもかまいません。
- それ以外の引数のうち、先頭がサブコマンド名（kebab-case）、残りがサブコマンドの引数（`name=value`）です。
- 終了コード：正常 `0`、警告 `4`、異常 `8`。サブコマンドがない・不明・引数の誤り・実行中の例外・起動の失敗は `8` です。
- 開始のログには引数（秘密の値は `***`）を、終了のログには終了状態・終了コード・経過時間（例：`NORMAL(0) 1.234s`）を出します。
- 実行中に中断（Ctrl+C・SIGTERM）を受け取ると、サブコマンドに中断を知らせ（`context.isCancelled()`・スレッドの割り込み）、終わるのを待ってから（上限は `cli.shutdown.grace-period`、既定 10 秒）、「サブコマンドが中断されました」と記録して `8` で終わります。上限を過ぎたら、待たずに `8` で打ち切ります。
- 組み込みの `help` は、使い方を標準出力に出して `0` で終わります。`help` は全体の使い方とサブコマンドの一覧、`help <subcommand>` はそのサブコマンドの引数です。`help` は予約した名前で、Bean 名 `Help` のサブコマンドは呼べません。

```sh
cd examples/cli-sample
mkdir -p clidata   # 事例の基底ディレクトリの既定値（作業ディレクトリの clidata）
java -jar build/libs/cli-sample.jar hello name=world
java -jar build/libs/cli-sample.jar \
    --cli.file-space.base-directory=/var/app/data \
    --cli.file-space.spaces.count-lines=functions/count-lines \
    count-lines file=in.txt output=out/count.txt
```

## アプリケーションの作り方

仕組み（座標 `cherry.cli:java-cli-etude`）に依存し、`@SpringBootApplication` のクラスの `main` から `CliLauncher` を呼びます。
仕組みの Bean（サブコマンドを実行する Runner とファイル領域）は、Spring Boot の自動構成が登録するので、アプリケーションがコンポーネントスキャンする必要はありません。

```kotlin
// build.gradle.kts
dependencies {
    implementation(platform(SpringBootPlugin.BOM_COORDINATES))
    implementation("cherry.cli:java-cli-etude")
    testImplementation(testFixtures("cherry.cli:java-cli-etude"))   // テストの道具（CliTester）と ArchUnit のルール（CliArchRules）
}
```

```java
@SpringBootApplication
public class MyApplication {
    public static void main(String[] args) {
        System.exit(CliLauncher.run(MyApplication.class, args));
    }
}
```

- `CliLauncher.run` は終了コードを返します。コンテキストの起動に失敗したとき（設定の誤りなど）は `8` を返します。
- ファイル領域の設定（`cli.file-space.*`）は必須です。仕組みには既定値がないので、アプリケーションの `application.yml` などで指定します。
- CLI として静かに動かすための設定（バナーを出さない、Web として起動しない、ログのレベル）は、アプリケーションの `application.yml` に書きます（事例を参照）。
- testFixtures の `CliArchRules.NO_INTERNAL_ACCESS` は、アプリケーションのクラスが仕組みの内部（`core.runner`・`core.config`）に依存しないことを検査する ArchUnit のルールです。
- testFixtures の `CliTester` は、アプリケーションを実際に起動して、終了コードと、その実行の標準出力・標準エラー（ログを含む）を取るテストの道具です。

```java
@TempDir Path baseDir;

@Test
void greets() {
    CliResult result = CliTester.of(MyApplication.class).baseDirectory(baseDir).run("hello", "name=CLI");
    assertThat(result.exitCode()).isZero();
    assertThat(result.out()).contains("Hello, CLI!");
}
```

## サブコマンドの作り方

`SubCommand` を実装し、サブコマンド名を PascalCase にした名前で Bean にします（`count-lines` → `CountLines`）。アプリケーションのコンポーネントスキャンの範囲に置きます。
次の例は、事例の `count-lines`（`examples/cli-sample`）です。
引数は `ArgumentSpec.builder()` の型名のメソッドで定義し、型名のゲッターで名前を指定して取り出します。
型名のメソッドは、省略時の値を渡さなければ必須、渡せば任意で、直後に `optional()` を付けると任意（省略時は値なし）になります。
複数の値を受け取る引数は `list(名前, 要素の型, 説明)` で定義し、コマンドラインでは要素をカンマ区切りで書きます（`files=a.txt,b.txt`。値にカンマは含められません。`files=` は空のリスト）。取り出しは `getList(名前, 要素の型)` です。

値の範囲や形は、直後に制約を付けて宣言します。制約に合わない値は、引数の誤り（`8`）になり、使い方に制約が出ます。省略時の値も制約に合わなければなりません。

| 制約 | 付けられる型 | 例 |
|---|---|---|
| `min(下限)`・`max(上限)` | 整数・10 進数 | `.integer("times", 1, "回数").min(1).max(10)` |
| `matches(正規表現)` | 文字列（値の全体が一致） | `.string("code", "コード").matches("[A-Z]{3}")` |
| `minSize(下限)`・`maxSize(上限)` | リスト（要素の数） | `.list("files", ArgumentType.STRING, "ファイル").minSize(1)` |
| `Argument#withConstraint(説明, 条件)` | すべて（定数で宣言する場合） | `Argument.required("port", ArgumentType.INTEGER, "ポート").withConstraint("1〜65535", p -> 1 <= p && p <= 65535)` |

パスワードやトークンなどの秘密の値は、直後に `sensitive()` を付けます（`optional()` の前でも後でもよい）。開始のログ（`asMap()`）、解析の誤りのメッセージ、使い方の省略時の値に、値の代わりに `***` を出します。取り出す値は、指定した値のままです。

```java
@Component("CountLines")
public class CountLines implements SubCommand {

    private static final ArgumentSpec SPEC = ArgumentSpec.builder()
            .string("file", "入力ファイル")                            // 必須
            .string("output", "出力ファイル").optional()               // 任意・省略時は値なし
            .charset("encoding", StandardCharsets.UTF_8, "文字コード")  // 任意・省略時は UTF-8
            .build();

    @Override
    public ArgumentSpec argumentSpec() {
        return SPEC;
    }

    @Override
    public ExitStatus execute(CommandContext context) throws Exception {
        Arguments args = context.arguments();
        String file = args.getString("file");
        Optional<String> output = args.findString("output");
        Charset charset = args.getCharset("encoding");
        FileSpaceManager manager = context.fileSpaceManager();
        ...
        return ExitStatus.NORMAL;
    }
}
```

| 型 | Builder | 取り出し |
|---|---|---|
| `STRING` | `string` | `getString` / `findString` |
| `INTEGER` | `integer` | `getInteger` / `findInteger` |
| `LONG` | `longValue` | `getLong` / `findLong` |
| `DECIMAL` | `decimal` | `getDecimal` / `findDecimal` |
| `BOOLEAN` | `bool` | `getBoolean` / `findBoolean` |
| `DATE` | `date` | `getDate` / `findDate` |
| `DATE_TIME` | `dateTime` | `getDateTime` / `findDateTime` |
| `CHARSET` | `charset` | `getCharset` / `findCharset` |
| `enumOf(列挙型)` | `enumeration` | `getEnum` / `findEnum` |
| `listOf(要素の型)` | `list` | `getList(名前, 要素の型)` / `findList` |
| 独自の型 | `argument(name, type, ...)` | `get(name, type)` / `find(name, type)` |

定義と違う型のゲッターで取り出すと `IllegalArgumentException` になります（プログラムの誤り）。

型付きの `Argument<T>` を定数で宣言し、`add(...)` でまとめることもできます。値は同じ定数で取り出すので、名前や型の取り違えをコンパイル時に防げます。

```java
static final Argument<String> FILE = Argument.required("file", ArgumentType.STRING, "入力ファイル");
static final Argument<Integer> LIMIT = Argument.optional("limit", ArgumentType.INTEGER, 100, "上限");

ArgumentSpec.builder().add(FILE).add(LIMIT).build();

String file = args.get(FILE);
int limit = args.get(LIMIT);
```

- 引数は `execute` の前に検証・変換します。`name=value` の形でないもの、未定義の名前、重複、型に変換できない値、必須の欠落は `8` になり、使い方を標準エラーに出します。
- 用意している型（`ArgumentType`）：`STRING`、`INTEGER`、`LONG`、`DECIMAL`、`BOOLEAN`（`true`/`false`）、`DATE`（`yyyy-MM-dd`）、`DATE_TIME`、`CHARSET`、`enumOf(列挙型)`（`dry-run` → `DRY_RUN`）。独自の型は `ArgumentType.of("表示名", 変換の関数)` で作ります（関数が例外を投げれば変換できない値として扱います。`null` を返すのはプログラムの誤りで、使い方を出さずに異常終了（`8`）します）。
- 省略時の値は、使い方の表示と開始のログに、コマンドラインでの書き方で出します（列挙型は `DRY_RUN` → `dry-run`、`DECIMAL` は指数表記にしない、`CHARSET` は正規名）。独自の型の書き方は、`ArgumentType.of("表示名", 変換の関数, 書き方の関数)` で指定できます（既定は `String.valueOf`）。
- ファイルは `context.fileSpaceManager()` を通して扱います（`Files` などを直接使わない。`FileAccessArchTest` で検査します）。窓口は仕組み（Runner）が実行の前に try-with-resources で開いて `CommandContext` に入れ、終了時に閉じます。サブコマンドは閉じません。
- 実行中は、基盤の機能ID（`ExecutionContext.FUNCTION_ID`）としてサブコマンド名を束縛します。

### 実行識別名（`run-name`）

同じサブコマンドを実行領域ごとに並行に動かす場合は、引数の仕様で `runName(...)` を宣言します。宣言したサブコマンドだけが `run-name=...` を受け取ります（宣言していなければ未定義の引数として `8`）。

```java
ArgumentSpec.builder()
        .string("file", "入力ファイル")
        .runName("実行識別名")              // 必須。.optional() を付ければ任意
        .build();

Optional<String> runName = context.runName();
Space space = runName.isPresent() ? manager.currentRunSpace() : manager.currentSpace();
```

- 値があれば、実行中は基盤の実行識別名（`ExecutionContext.RUN_NAME`）に束縛します。省略した場合は束縛しません（基盤では、その機能IDのすべての実行領域を使えます）。
- 空文字と `/` を含む値は引数の誤り（`8`）です。`run-name` は予約した名前で、`runName(...)` 以外では定義できません。

```sh
java -jar build/libs/cli-sample.jar \
    --cli.file-space.base-directory=/var/app/data \
    --cli.file-space.spaces.count-lines=functions/count-lines \
    --cli.file-space.run-spaces[0].function-id=count-lines \
    --cli.file-space.run-spaces[0].run-name=run-1 \
    --cli.file-space.run-spaces[0].sub-path=runs/count-lines/run-1 \
    count-lines file=in.txt run-name=run-1
```

### 試しに動かす（`dry-run`）

書き込みなどの副作用を起こさずに、何をするかだけを確かめたいサブコマンドは、引数の仕様で `dryRun(...)` を宣言します。宣言したサブコマンドだけが `dry-run=true` を受け取ります（省略時は `false`。宣言していなければ未定義の引数として `8`）。

```java
ArgumentSpec.builder()
        .string("file", "入力ファイル")
        .dryRun("true なら書き込まない")
        .build();

if (!context.dryRun()) {
    manager.write(...);
}
```

- `dry-run=true` のとき、開始のログは「サブコマンドを開始します（dry-run）」になります。何をしないかは、サブコマンドが決めます。
- `dry-run` は予約した名前で、`dryRun(...)` 以外では定義できません。

## パッケージ

| パッケージ | 内容 |
|---|---|
| `cherry.cli.core` | サブコマンドを書くための型（`SubCommand`・`CommandContext`・`ExitStatus`）と、起動（`CliLauncher`） |
| `cherry.cli.core.argument` | 引数（`ArgumentSpec`・`Argument`・`ArgumentType`・`Arguments` など） |
| `cherry.cli.core.runner` | 実行の仕組み（`SubCommandRunner`・台帳・使い方の出力・名前の変換・自動構成）。サブコマンドからは使わない |
| `cherry.cli.core.config` | 設定（`CliProperties`）とファイル領域の組み立て（自動構成）。サブコマンドからは使わない |
| `cherry.cli.core.archunit` | 利用側に配る ArchUnit のルール（testFixtures） |
| `cherry.cli.core.testing` | 利用側に配るテストの道具（`CliTester`。testFixtures） |

サブコマンドを書くための型（`core`・`core.argument`）は、`core.runner`・`core.config` に依存しません。パッケージの間に循環も作りません。これは `PackageDependencyArchTest` で検査します。

## 設定（`cli.*`）

| プロパティ | 内容 |
|---|---|
| `cli.file-space.base-directory` | 基底ディレクトリ `app`（必須。指定がない・空なら起動に失敗し `8`。事例の既定は作業ディレクトリの `clidata`）。あらかじめ作っておく（なければ起動に失敗し `8`） |
| `cli.file-space.temp-space` | 一時領域のサブパス（既定 `temp`） |
| `cli.file-space.spaces.<機能ID>` | 機能ID 領域のサブパス。機能ID はサブコマンド名 |
| `cli.file-space.shared-spaces.<ID>.*` | 共用領域（`sub-path`、`function-ids`） |
| `cli.file-space.run-spaces[n].*` | 実行領域（`function-id`、`run-name`、`sub-path`） |
| `cli.file-space.transfers[n].*` | 許可ルール（`from`、`to`、`actions`） |
| `cli.shutdown.grace-period` | 中断（Ctrl+C・SIGTERM）を受け取ってから、サブコマンドが終わるのを待つ時間の上限（既定 `10s`） |
