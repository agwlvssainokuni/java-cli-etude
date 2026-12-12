# java-cli-etude

Spring Boot の実行可能 JAR で、サブコマンドを実行する CLI の仕組みです。

## ビルド

ファイル操作の基盤 [java-file-space-manager](https://github.com/agwlvssainokuni/java-file-space-manager) を git submodule（`vendor/java-file-space-manager`）に置き、Gradle の複合ビルド（`includeBuild`）で取り込みます。

```sh
git submodule update --init
./gradlew build          # build/libs/java-cli-etude.jar
```

## 使い方

```sh
java -jar build/libs/java-cli-etude.jar [--spring.prop=value ...] <subcommand> [name=value ...]
```

- `--` で始まる引数は Spring Boot のパラメータ（`--aaa.bbb=ccc`）です。位置はどこでもかまいません。
- それ以外の引数のうち、先頭がサブコマンド名（kebab-case）、残りがサブコマンドの引数（`name=value`）です。
- 終了コード：正常 `0`、警告 `4`、異常 `8`。サブコマンドがない・不明・引数の誤り・実行中の例外・起動の失敗は `8` です。

```sh
java -jar build/libs/java-cli-etude.jar hello name=world
java -jar build/libs/java-cli-etude.jar \
    --cli.file-space.base-directory=/var/app/data \
    --cli.file-space.spaces.count-lines=functions/count-lines \
    count-lines file=in.txt output=out/count.txt
```

## サブコマンドの作り方

`SubCommand` を実装し、サブコマンド名を PascalCase にした名前で Bean にします（`count-lines` → `CountLines`）。
引数は型付きの `Argument<T>` を定数で宣言し、`ArgumentSpec.builder()`（または `ArgumentSpec.of(...)`）でまとめます。値は同じ定数で型付きで取り出します。

```java
@Component("CountLines")
public class CountLines implements SubCommand {

    static final Argument<String> FILE = Argument.required("file", ArgumentType.STRING, "入力ファイル");
    static final Argument<String> OUTPUT = Argument.optional("output", ArgumentType.STRING, "出力ファイル");
    static final Argument<Charset> ENCODING =
            Argument.optional("encoding", ArgumentType.CHARSET, StandardCharsets.UTF_8, "文字コード");

    @Override
    public ArgumentSpec argumentSpec() {
        return ArgumentSpec.builder()
                .add(FILE)
                .add(OUTPUT)
                .add(ENCODING)
                .build();
    }

    @Override
    public ExitStatus execute(CommandContext context) throws Exception {
        String file = context.arguments().get(FILE);                  // 必須・省略時の値あり
        Optional<String> output = context.arguments().find(OUTPUT);   // 省略時は値なし
        Charset charset = context.arguments().get(ENCODING);
        FileSpaceManager manager = context.fileSpaceManager();
        ...
        return ExitStatus.NORMAL;
    }
}
```

型名のメソッドで定義し、名前で取り出すこともできます。省略時の値を渡さなければ必須、渡せば任意で、直後に `optional()` を付けると任意（省略時は値なし）になります。

```java
ArgumentSpec.builder()
        .string("file", "入力ファイル")                            // 必須
        .string("output", "出力ファイル").optional()               // 任意・省略時は値なし
        .charset("encoding", StandardCharsets.UTF_8, "文字コード")  // 任意・省略時は UTF-8
        .integer("limit", 100, "上限")
        .build();

String file = args.getString("file");
Optional<String> output = args.findString("output");
int limit = args.getInteger("limit");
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
| 独自の型 | `argument(name, type, ...)` | `get(name, type)` / `find(name, type)` |

定義と違う型のゲッターで取り出すと `IllegalArgumentException` になります（プログラムの誤り）。

- 引数は `execute` の前に検証・変換します。`name=value` の形でないもの、未定義の名前、重複、型に変換できない値、必須の欠落は `8` になり、使い方を標準エラーに出します。
- 用意している型（`ArgumentType`）：`STRING`、`INTEGER`、`LONG`、`DECIMAL`、`BOOLEAN`（`true`/`false`）、`DATE`（`yyyy-MM-dd`）、`DATE_TIME`、`CHARSET`、`enumOf(列挙型)`（`dry-run` → `DRY_RUN`）。独自の型は `ArgumentType.of("表示名", 変換の関数)` で作ります（関数が例外を投げれば変換できない値として扱います）。
- ファイルは `context.fileSpaceManager()` を通して扱います（`Files` などを直接使わない。`FileAccessArchTest` で検査します）。窓口は初回に開き、終了時に閉じます。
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
java -jar build/libs/java-cli-etude.jar \
    --cli.file-space.base-directory=/var/app/data \
    --cli.file-space.spaces.count-lines=functions/count-lines \
    --cli.file-space.run-spaces[0].function-id=count-lines \
    --cli.file-space.run-spaces[0].run-name=run-1 \
    --cli.file-space.run-spaces[0].sub-path=runs/count-lines/run-1 \
    count-lines file=in.txt run-name=run-1
```

## 設定（`cli.*`）

| プロパティ | 内容 |
|---|---|
| `cli.file-space.base-directory` | 基底ディレクトリ `app`。指定したときだけファイル領域が有効になる。あらかじめ作っておく |
| `cli.file-space.temp-space` | 一時領域のサブパス（既定 `temp`） |
| `cli.file-space.spaces.<機能ID>` | 機能ID 領域のサブパス。機能ID はサブコマンド名 |
| `cli.file-space.shared-spaces.<ID>.*` | 共用領域（`sub-path`、`function-ids`） |
| `cli.file-space.run-spaces[n].*` | 実行領域（`function-id`、`run-name`、`sub-path`） |
| `cli.file-space.transfers[n].*` | 許可ルール（`from`、`to`、`actions`） |
