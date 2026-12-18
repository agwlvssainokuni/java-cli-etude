# CLI の仕組み（java-cli-etude）仕様書

この文書は、Spring Boot の実行可能 JAR でサブコマンドを実行する CLI の仕組み（座標 `cherry.cli:java-cli-etude`、パッケージ `cherry.cli.core` とサブパッケージ）と、それを使う事例（`examples/cli-sample`）の仕様である。この文書だけを読んで、同じ公開 API と同じ観察可能な振る舞い（終了コード・標準出力・標準エラー・ログ・例外とそのメッセージ）を持つものを作れることを目指す。

- 使い方の説明と例は [README](../README.md)、事例の説明は [事例の README](../examples/cli-sample/README.md) を参照。
- テストの観点は [マトリクス型 PCL](pcl/README.md) を参照。
- ファイル操作の基盤（`cherry.filespace`）の仕様は、[基盤の仕様書](../vendor/java-file-space-manager/docs/specification.md) を参照。この文書では、基盤の API を前提として使う。

---

## 1. 目的と範囲

### 1.1 目的

バッチなどの CLI を、Spring Boot のアプリケーションとして、サブコマンドの形で作るための仕組みを提供する。

- アプリケーションは、`SubCommand` を実装した Bean を置き、`main` から `CliLauncher` を呼ぶだけで CLI になる。仕組みの Bean は Spring Boot の自動構成が登録する。
- コマンドラインは `[--spring.prop=value ...] <subcommand> [name=value ...]` の形。`--` で始まる引数は Spring Boot のパラメータ、それ以外の先頭がサブコマンド名、残りがサブコマンドの引数。
- 終了コードは 3 種類（正常 `0`・警告 `4`・異常 `8`）に限る。
- サブコマンドの引数は、サブコマンドが返す仕様（`ArgumentSpec`）で定義し、実行の前に検証・変換する。
- ファイルは、ファイル操作の基盤（`FileSpaceManager`）を通して扱う。機能ID はサブコマンド名とする。

### 1.2 範囲

| 含む | 含まない |
|---|---|
| サブコマンドの解決・引数の解析・実行・終了コード・ログ | Web、対話型の入力、シェルの補完 |
| 組み込みの `help` | サブコマンドの並行実行、二重起動の防止 |
| 中断（Ctrl+C・SIGTERM）の扱い | 時間の上限（タイムアウト） |
| ファイル領域の設定（`cli.file-space.*`）から基盤の設定を組み立てること | 基盤そのもの（git submodule で取り込む） |
| 利用側に配るテストの道具と ArchUnit のルール（testFixtures） | |
| 事例のアプリケーション（`examples/cli-sample`） | |

### 1.3 用語

| 用語 | 意味 |
|---|---|
| 仕組み | この文書で定義するライブラリ（`cherry.cli.core` とサブパッケージ） |
| アプリケーション | 仕組みに依存し、`SubCommand` の Bean を持つ Spring Boot のアプリケーション |
| サブコマンド名 | コマンドラインでサブコマンドを指す名前（kebab-case。例：`count-lines`） |
| Bean 名 | サブコマンドの Bean の名前（PascalCase。例：`CountLines`） |
| 引数 | サブコマンドの引数（`name=value`）。Spring Boot のパラメータ（`--name=value`）とは別 |
| 引数の仕様 | サブコマンドが受け取る引数の定義の並び（`ArgumentSpec`） |
| 省略時の値 | 任意の引数を指定しなかったときに使う値 |
| 秘密の値 | 記録・メッセージ・使い方に出さない引数の値（パスワード・トークンなど） |
| 制約 | 型に変換したあとの値に課す条件（範囲・形・要素の数など） |
| 中断 | 実行中に JVM がシャットダウンを始めること（Ctrl+C・SIGTERM など） |
| 機能ID・実行識別名 | 基盤の用語。機能ID はサブコマンド名、実行識別名は予約した引数 `run-name` の値 |

---

## 2. リポジトリとビルド

### 2.1 構成

```
java-cli-etude/
  settings.gradle.kts          ルートのビルド（仕組み）。includeBuild("vendor/java-file-space-manager")
  build.gradle.kts
  gradle/libs.versions.toml    依存とプラグインの版（バージョンカタログ。事例のビルドと共有）
  src/main/java                cherry.cli.core とサブパッケージ
  src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports
  src/testFixtures/java        cherry.cli.core.archunit・cherry.cli.core.testing
  src/test/java                仕組みのテスト
  docs/                        この仕様書、PCL（docs/pcl）と、その生成の道具（docs/pcl/tools）
  examples/cli-sample/         事例（別の Gradle のビルド。自前の Gradle Wrapper を持つ）
  vendor/java-file-space-manager/   基盤（git submodule。版 v0.3.0）
  .github/workflows/ci.yml     CI
```

### 2.2 仕組みのビルド（ルート）

| 項目 | 値 |
|---|---|
| 座標 | `group = "cherry.cli"`、`rootProject.name = "java-cli-etude"`、`version = "0.0.0"` |
| Java | ツールチェーン 25 |
| プラグイン | `java-library`、`java-test-fixtures`、`org.springframework.boot` 4.2.1（`apply false`。BOM の座標 `SpringBootPlugin.BOM_COORDINATES` を使うためだけ）、`net.ltgt.errorprone` 5.2.0、`com.diffplug.spotless` 8.12.0、`jacoco` |
| 依存（`api`） | `platform(SpringBootPlugin.BOM_COORDINATES)`、`org.springframework.boot:spring-boot-starter`、`cherry.filespace:java-file-space-manager` |
| 依存（`testFixturesApi`） | `com.tngtech.archunit:archunit-junit5` 1.5.1 |
| 依存（テスト） | `spring-boot-starter-test`、`testFixtures("cherry.filespace:java-file-space-manager")`、`junit-platform-launcher`（実行時） |
| Error Prone | `error_prone_core` 2.54.0、`nullaway` 0.14.4 |
| 配布物 | 本体の jar、ソースの jar（`withSourcesJar`）、Javadoc の jar（`withJavadocJar`）、testFixtures の jar（`assemble` に含める）。実行可能 JAR は作らない |

版はバージョンカタログ（`gradle/libs.versions.toml`）に書き、ビルドスクリプトは `libs.*` で参照する（版を持つのはプラグイン・ArchUnit・Error Prone・NullAway・JaCoCo。ほかのライブラリの版は Spring Boot の BOM か複合ビルドが決める）。

基盤は座標 `cherry.filespace:java-file-space-manager` で依存し、`settings.gradle.kts` の `includeBuild("vendor/java-file-space-manager")` で、submodule のビルドの成果物に置き換える。

### 2.3 検査

ビルド（`./gradlew build`）は、次のどれかに違反すると失敗する。

| 検査 | 内容 |
|---|---|
| コンパイル | `-Xlint:all -Werror -parameters`、文字コード UTF-8 |
| Error Prone | すべてのソースセットで標準のチェックを有効にする |
| NullAway | 本体（`compileJava`）だけで `-Xep:NullAway:ERROR`、`-XepOpt:NullAway:OnlyNullMarked=true`、`-XepOpt:NullAway:JSpecifyMode=true`。testFixtures と test では `-Xep:NullAway:OFF` |
| null の注釈 | すべてのパッケージの `package-info.java` に JSpecify の `@NullMarked` を付ける。null を取りうるものは `@Nullable` |
| Javadoc | 文字コード UTF-8、警告も失敗にする（`-Xwerror`）。公開の型・メソッド・コンストラクタにはすべて Javadoc を書く |
| Spotless | すべての Java のソース（`package-info.java` を含む）と `*.gradle.kts` に、Apache License 2.0 の定型のヘッダ（`Copyright $YEAR agwlvssainokuni`）があること。コードの整形の手順は加えない |
| JaCoCo | 版 0.8.16。計測は `cherry.cli.*` だけ。報告は HTML と XML。下限は設けない |
| テスト | JUnit 5（Jupiter）。ArchUnit の検査を含む |

### 2.4 CI

`.github/workflows/ci.yml`（名前 `CI`）。`main` への push と pull request で、Ubuntu・macOS・Windows（`fail-fast: false`）について次を行う。アクションは版をコミットのハッシュで固定する。`permissions: contents: read`。同じ参照の新しい実行が来たら古い実行は取り消す（`concurrency` の group `ci-${{ github.ref }}`、`cancel-in-progress: true`）。手順は `shell: bash` で実行し、Gradle は `--console=plain` で動かす。

1. submodule を含めて取得する（`actions/checkout` の `submodules: true`）
2. Java 25（Temurin）を用意する（`actions/setup-java`）
3. Gradle のキャッシュと Wrapper の検証を用意する（`gradle/actions/setup-gradle`）
4. `./gradlew build`（仕組み）
5. `examples/cli-sample` で `./gradlew build`（事例）
6. Linux だけで `python3 docs/pcl/tools/generate.py --check`（PCL の検査）
7. 失敗したときも、テストとカバレッジの報告（`build/reports/`・`examples/cli-sample/build/reports/`）を成果物 `reports-<OS>` として保存する（ファイルがなくても失敗にしない）

---

## 3. パッケージと依存の規則

| パッケージ | 内容 | 利用側から |
|---|---|---|
| `cherry.cli.core` | サブコマンドを書くための型（`SubCommand`・`CommandContext`・`ExitStatus`）と起動（`CliLauncher`） | 使う |
| `cherry.cli.core.argument` | 引数（`ArgumentSpec`・`ArgumentSpecBuilder`・`Argument`・`ArgumentType`・`ArgumentConstraint`・`Arguments`・`ArgumentException`） | 使う |
| `cherry.cli.core.runner` | 実行の仕組み（`SubCommandRunner`・`SubCommandRegistry`・`UsagePrinter`・`SubCommandNames`・`DefaultCommandContext`・`Cancellation`・`ShutdownGuard`・`SubCommandRunnerConfiguration`） | 使わない |
| `cherry.cli.core.config` | 設定（`CliProperties`）とファイル領域の組み立て（`FileSpacesConfiguration`） | 使わない |
| `cherry.cli.core.archunit`（testFixtures） | 利用側に配る ArchUnit のルール（`CliArchRules`） | テストで使う |
| `cherry.cli.core.testing`（testFixtures） | 利用側に配るテストの道具（`CliTester`・`CliResult`） | テストで使う |

依存の規則（バイトコードの依存。Javadoc の `{@link}` だけの参照は含まない。必要なら完全修飾名でリンクする）：

- `cherry.cli.core`（サブパッケージを含まない）と `cherry.cli.core.argument` は、`core.runner` と `core.config` に依存しない。
- `cherry.cli.core.config` は、`cherry.cli.core`・`cherry.cli.core.argument`・`cherry.cli.core.runner` に依存しない。
- `cherry.cli` のサブパッケージの間に、依存の循環を作らない。
- 仕組みのクラス（testFixtures を含む）は、ファイル API を直接使わない（基盤の `FileSpaceArchRules.NO_DIRECT_FILE_ACCESS`）。
- アプリケーションのクラスは、`core.runner` と `core.config` に依存しない（利用側に配る `CliArchRules.NO_INTERNAL_ACCESS`）。

---

## 4. コマンドライン

### 4.1 引数の分け方

`CliLauncher.run` に渡された引数のうち、Spring Boot の option 引数（`--` で始まるもの）は Spring Boot のパラメータ（`Environment` のプロパティ）として扱い、位置はどこでもよい。それ以外（Spring Boot の non-option 引数）を、出てきた順に次のように扱う。

- 1 つ目：サブコマンド名
- 2 つ目以降：サブコマンドの引数（`name=value`）

### 4.2 サブコマンド名と Bean 名

- サブコマンド名は kebab-case：正規表現 `[a-z][a-z0-9]*(?:-[a-z0-9]+)*`（英小文字で始まり、英小文字と数字の語をハイフン 1 つでつなぐ）。
- Bean 名は、サブコマンド名の各語の先頭を大文字にしてつなげたもの（`hello` → `Hello`、`count-lines` → `CountLines`、`export-v2` → `ExportV2`、`a-b-c` → `ABC`）。
- Bean 名からサブコマンド名への変換（一覧に出すため）：Bean 名が PascalCase（正規表現 `(?:[A-Z][a-z0-9]*)+`）であることを確かめ、2 文字目以降の大文字の前にハイフンを入れて小文字にする。その結果を Bean 名に戻して元の Bean 名と一致しなければ、変換できない（例：`ABC` → `a-b-c` → `ABC` は一致する）。
- 変換は `cherry.cli.core.runner.SubCommandNames`（公開の型。`static Optional<String> toBeanName(String)`・`static Optional<String> toSubcommand(String)`。変換できなければ空）。

### 4.3 サブコマンドの解決

- サブコマンド名を Bean 名に変換し、その名前の Bean があり、型が `SubCommand` なら、それを使う。
- サブコマンド名が kebab-case でない、該当する Bean がない、Bean が `SubCommand` でない場合は、不明なサブコマンドとする。
- `help` は組み込みのサブコマンドのために予約している。Bean 名 `Help` の `SubCommand` があっても、解決せず、一覧にも出さない。
- 使い方の一覧には、型が `SubCommand` の Bean のうち、Bean 名をサブコマンド名に変換できるもの（`help` を除く）を、サブコマンド名の辞書順に出す。

### 4.4 終了コード

| 状況 | 終了コード |
|---|---|
| サブコマンドが `ExitStatus.NORMAL` を返した | 0 |
| サブコマンドが `ExitStatus.WARNING` を返した | 4 |
| サブコマンドが `ExitStatus.ERROR` を返した | 8 |
| サブコマンドが例外（`Exception`）を投げた | 8 |
| サブコマンドが `Error` を投げた | 8 |
| サブコマンドを指定しない、不明なサブコマンド | 8 |
| 引数の誤り（4.6） | 8 |
| 引数の型の変換の関数が `null` を返した（プログラムの誤り） | 8 |
| 起動の失敗（設定の誤り・基底ディレクトリがないなど） | 8 |
| 中断された（7 章） | 8 |
| `help`・`help <subcommand>` | 0 |
| `help` の誤り（不明なサブコマンド、2 つ以上の指定） | 8 |

### 4.5 組み込みの `help`

サブコマンド名が `help` のとき、次のように振る舞う。開始・終了のログは出さない。

| 指定 | 動き |
|---|---|
| `help` | 全体の使い方（4.7.1）を標準出力に出して 0 |
| `help help` | 全体の使い方を標準出力に出して 0 |
| `help <subcommand>`（解決できる） | そのサブコマンドの使い方（4.7.2）を標準出力に出して 0。サブコマンドは実行しない |
| `help <name>`（解決できない） | 標準エラーに `不明なサブコマンドです: <name>` と全体の使い方を出して 8 |
| `help <a> <b> ...`（2 つ以上） | 標準エラーに `help に指定できるサブコマンドは 1 つです: <a> <b> ...`（空白区切り）と全体の使い方を出して 8 |

### 4.6 誤りのときの出力

| 状況 | 標準エラー | 終了コード |
|---|---|---|
| サブコマンドを指定しない | `サブコマンドを指定してください。` のあとに全体の使い方 | 8 |
| 不明なサブコマンド | `不明なサブコマンドです: <name>` のあとに全体の使い方 | 8 |
| 引数の誤り（`ArgumentException`） | 例外のメッセージ（5.5）のあとに、そのサブコマンドの使い方 | 8 |

これらの場合、サブコマンドは実行せず、開始・終了のログも出さない。

### 4.7 使い方の形式

出力先は、`help` なら標準出力、誤りなら標準エラー。改行は `System.lineSeparator()`（`println`・`%n`）。

#### 4.7.1 全体の使い方

```
使い方: java -jar <jar> [--spring.prop=value ...] <subcommand> [name=value ...]
サブコマンド:
  <サブコマンド名を %-20s で>  <説明>            ← サブコマンドごと（辞書順）。書式は "  %-20s %s"
  help                 使い方を出す（help <subcommand> で、サブコマンドの引数）   ← 最後に必ず 1 行
```

#### 4.7.2 サブコマンドの使い方

```
使い方: java -jar <jar> [--spring.prop=value ...] <name> [name=value ...]
  <説明>                                    ← 説明が空でなければ
引数:                                       ← 引数がなければ、この行と以下の代わりに「引数: なし」
  <name>=<型の名前> を %-24s で （<注記>）<説明>    ← 引数ごと（定義した順）。書式は "  %-24s （%s）%s"
```

- 注記は、必須なら `必須`、任意で省略時の値があれば `省略時: <省略時の値の表示>`、任意で省略時の値がなければ `任意`。
- 制約があれば、注記のあとに `、<制約の説明>` を制約ごとに続ける（例：`（省略時: 1、1 以上、10 以下）`、`（必須、形 [A-Z]{3}）`）。
- 省略時の値の表示は、秘密の値なら `***`、そうでなければ型の書き方（`ArgumentType#format`）。
- `%-20s`・`%-24s` は `String#format` の幅（全角文字も 1 文字と数える）。

### 4.8 ログ

ロガーは `cherry.cli.core.runner.SubCommandRunner`。`{}` は SLF4J の置き換え。

| 時点 | レベル | メッセージ |
|---|---|---|
| サブコマンドを実行する前 | INFO | `サブコマンドを開始します: <name> <引数の記録>`。`dry-run=true` なら `サブコマンドを開始します（dry-run）: <name> <引数の記録>` |
| サブコマンドが例外を投げた | ERROR | `サブコマンドが失敗しました: <name>`（例外のスタックトレース付き） |
| 中断の要求のあとに例外を投げた | WARN | `サブコマンドが中断で例外を投げました: <name>`（スタックトレース付き） |
| 中断の要求のあとに戻った | WARN | `サブコマンドが中断されました: <name>` |
| サブコマンドが終わった | INFO | `サブコマンドを終了します: <name> <終了状態の名前>(<終了コード>) <経過時間>` |
| 中断を受け取った | WARN | `中断を受け取りました。サブコマンドが終わるのを待ちます（上限 <Duration#toString>）: <name>` |
| 待つ時間の上限を過ぎた | ERROR | `サブコマンドが <Duration#toString> 以内に終わらなかったので、打ち切ります: <name>` |

- 引数の記録は `Arguments#asMap()` の `Map#toString()`（例：`{name=CLI, times=1}`。5.6）。
- 経過時間は、開始のログを出した直後から終了のログまでを、`String.format(Locale.ROOT, "%.3fs", 秒)` で書く（例：`0.012s`）。
- 終了状態の名前は `NORMAL`・`WARNING`・`ERROR`。
- サブコマンドが `Error` を投げた場合は、終了のログを出さない（`Error` は Runner の外へ出て、Spring Boot が起動の失敗として記録する）。

---

## 5. 引数

### 5.1 形式

- 引数は `name=value` の形。値は最初の `=` より後ろのすべて（空文字や `=` を含んでよい）。
- 引数名の規則：正規表現 `[A-Za-z][A-Za-z0-9._-]*`（英字で始まり、英数字・`.`・`_`・`-` からなる）。

### 5.2 値の型（`ArgumentType<T>`）

`public final class ArgumentType<T>`。値の型ごとに、表示名・変換の関数（文字列 → 値）・書き方の関数（値 → 文字列）を持つ。

| 定数 | 値の型 | 表示名 | 変換 | 書き方 |
|---|---|---|---|---|
| `STRING` | `String` | `文字列` | そのまま | そのまま |
| `INTEGER` | `Integer` | `整数` | `Integer.valueOf` | `String.valueOf` |
| `LONG` | `Long` | `整数` | `Long.valueOf` | `String.valueOf` |
| `DECIMAL` | `BigDecimal` | `10進数` | `new BigDecimal` | `toPlainString`（指数表記にしない） |
| `BOOLEAN` | `Boolean` | `true\|false` | 大文字と小文字を区別せず `true`・`false`。それ以外は `true または false ではありません: <値>` を投げる | `String.valueOf` |
| `DATE` | `LocalDate` | `yyyy-MM-dd` | `LocalDate.parse`（ISO） | `String.valueOf` |
| `DATE_TIME` | `LocalDateTime` | `yyyy-MM-ddTHH:mm:ss` | `LocalDateTime.parse`（ISO） | `String.valueOf` |
| `CHARSET` | `Charset` | `文字コード` | `Charset.forName` | `Charset#name` |

ファクトリ：

- `static <T> ArgumentType<T> of(String displayName, Function<String, ? extends T> parser)`：書き方は `String.valueOf`。
- `of` のどちらも、引数が `null` なら `NullPointerException`（メッセージは `displayName`・`parser`・`formatter`）。
- `static <T> ArgumentType<T> of(String displayName, Function<String, ? extends T> parser, Function<? super T, String> formatter)`：`formatter` の結果は `parser` で読めるようにする。
- `static <E extends Enum<E>> ArgumentType<E> enumOf(Class<E> enumType)`：
  - 表示名は、定数名を小文字にして `_` を `-` にしたものを、定数の宣言順に `|` でつなげたもの（例：`full|dry-run`）。
  - 変換は、値の `-` を `_` にして、定数名と大文字と小文字を区別せずに比べる（`dry-run`・`DRY_RUN`・`Dry-Run`・`dry_run` は `DRY_RUN`）。一致しなければ `選択肢にない値です: <値>` を投げる。
  - 書き方は、定数名を小文字にして `_` を `-` にしたもの（`DRY_RUN` → `dry-run`）。
  - 同じ列挙型には、いつも同じインスタンスを返す（`ClassValue` でキャッシュする）。
- `static <E> ArgumentType<List<E>> listOf(ArgumentType<E> element)`：
  - 表示名は `<要素の表示名>,...`（例：`文字列,...`）。
  - 変換は、空文字なら空のリスト。そうでなければ `,` で区切り（空の要素も残す。`split(",", -1)`）、要素ごとに要素の型の変換の関数で変換し、変更できないリスト（`List.copyOf`）にする。要素の変換の関数が `null` を返したら、プログラムの誤りとする（5.5）。
  - 書き方は、要素の書き方を `,` でつなげたもの。
  - 同じ要素の型（インスタンス）には、いつも同じインスタンスを返す。
  - 要素の型がリストの型なら、`IllegalArgumentException`（`リストの型を要素にはできません: <要素の表示名>`）。

メソッド：

- `String displayName()`、`String toString()`（表示名を返す）。
- `T parse(String raw)`：変換の関数を呼ぶ。関数が投げた実行時例外はそのまま投げる。結果が `null` なら `IllegalStateException`（`型 <表示名> の変換の関数が null を返しました（null を返してはならない）`）。
- `String format(T value)`：書き方の関数を呼ぶ。

型の同一性：型名のゲッター（5.6）は、定義の型と、ゲッターが使う型が同じインスタンスかで照合する。`BOOLEAN` と、予約した引数 `dry-run` の型（同じ変換をする別のインスタンス）は、別の型として扱う。

### 5.3 引数の定義（`Argument<T>`）

`public record Argument<T>(String name, ArgumentType<T> type, boolean required, @Nullable T defaultValue, String description, boolean sensitive, List<ArgumentConstraint<? super T>> constraints)`

- 定数 `public static final String MASKED = "***"`（秘密の値の代わりに出す文字列）。
- 正準コンストラクタの検査：
  - `name`・`type`・`description` が `null` なら `NullPointerException`（メッセージは `name`・`type`・`description`）。`constraints` が `null` でも `NullPointerException`（`List.copyOf` による）。
  - 以下の違反は `IllegalArgumentException`。
  - 引数名が規則（5.1）に合う。違反は `引数名が規則に合いません: <name>`。
  - 必須なら省略時の値を持たない。違反は `必須の引数に省略時の値は指定できません: <name>`。
  - `constraints` は変更できないリストに写す。省略時の値があれば、すべての制約に合う。違反は `引数 <name> の省略時の値が条件（<制約の説明>）に合いません`。
- 追加のコンストラクタ：`(name, type, required, defaultValue, description)`（秘密でなく制約なし）。
- ファクトリ：
  - `static <T> Argument<T> required(String name, ArgumentType<T> type, String description)`
  - `static <T> Argument<T> optional(String name, ArgumentType<T> type, String description)`（省略時の値なし）
  - `static <T> Argument<T> optional(String name, ArgumentType<T> type, T defaultValue, String description)`（`defaultValue` が `null` なら `NullPointerException`（メッセージ `defaultValue`）。ビルダーの省略時の値ありのメソッドも同じ）
- メソッド：
  - `Argument<T> withConstraint(String description, Predicate<? super T> test)`：制約を末尾に加えた定義を返す（省略時の値が合わなければ `IllegalArgumentException`）。
  - `Argument<T> asSensitive()`：秘密の値として扱う定義を返す。
  - `Optional<String> formattedDefaultValue()`：省略時の値の書き方（なければ空）。
  - `Optional<String> displayedDefaultValue()`：秘密なら（省略時の値があれば）`***`、そうでなければ `formattedDefaultValue()`。
  - `String displayedValue(String raw)`：秘密なら `***`、そうでなければ `raw`。

### 5.4 引数の仕様（`ArgumentSpec`）と組み立て（`ArgumentSpecBuilder`）

`ArgumentSpec`（`public final class`）：

- 定数 `RUN_NAME = "run-name"`、`DRY_RUN = "dry-run"`。
- `static ArgumentSpec none()`：引数を取らない仕様（いつも同じインスタンス）。
- `static ArgumentSpecBuilder builder()`。
- `List<Argument<?>> arguments()`：定義した順の定義。
- `Arguments parse(List<String> rawArguments) throws ArgumentException`：5.5 の規則で解析する。
- 仕組みの内部（package-private）でだけ使うもの：名前による定義の検索、定義を含むかの判定、`run-name`・`dry-run` を宣言したかの判定。

`ArgumentSpecBuilder`（`public final class`。`ArgumentSpec.builder()` で得る）。「直前の引数」は、最後に加えた、または直前の修飾で置き換えた定義。

| メソッド | 内容 | 誤り |
|---|---|---|
| `add(Argument<?>)` | 定義を加える | 名前が `run-name` で型が実行識別名の型でない：`IllegalArgumentException`（`run-name は実行識別名のために予約しています。runName(...) で宣言してください`）。名前が `dry-run` で型が予約の型でない：`dry-run は試しに動かす指定のために予約しています。dryRun(...) で宣言してください`。同じ名前が既にある：`引数名が重複しています: <name>` |
| `argument(name, type, description)` | 必須の引数（独自の型） | `add` と同じ |
| `argument(name, type, defaultValue, description)` | 任意の引数（省略時の値あり） | `add` と同じ |
| `string`・`integer`・`longValue`・`decimal`・`bool`・`date`・`dateTime`・`charset`（それぞれ `(name, description)` と `(name, defaultValue, description)`） | 対応する型の定数（5.2）で必須・任意の引数を加える | `add` と同じ |
| `enumeration(name, Class<E>, description)`・`enumeration(name, Class<E>, E defaultValue, description)` | `enumOf` の型 | `add` と同じ |
| `list(name, ArgumentType<E> element, description)`・`list(name, element, List<E> defaultValue, description)` | `listOf(element)` の型。省略時の値は `List.copyOf` する | `add` と同じ |
| `runName(description)` | 必須の `run-name`（型は実行識別名の型：表示名 `実行識別名`、空文字と `/` を含む値は `実行識別名は空でなく、/ を含まない値にしてください: <値>` を投げる） | 重複は `add` と同じ |
| `dryRun(description)` | 任意の `dry-run`（型は表示名 `true\|false` の予約の型。省略時の値 `false`） | 重複は `add` と同じ |
| `optional()` | 直前の必須の引数を、任意（省略時の値なし）にする。秘密の指定と制約は保つ | 直前の引数がない：`IllegalStateException`（`optional() の前に引数を加えてください`）。直前が必須でない：`必須の引数だけを optional() で任意にできます: <name>` |
| `sensitive()` | 直前の引数を秘密の値にする（`optional()` の前でも後でもよい） | 直前の引数がない：`sensitive() の前に引数を加えてください` |
| `min(long)`・`max(long)` | 直前の整数（`INTEGER`・`LONG`）・10 進数の引数に、下限・上限（その値を含む）の制約を付ける。説明は `<n> 以上`・`<n> 以下`。比べるときは値を `BigDecimal` にする | 直前の引数がない：`<メソッド>() の前に引数を加えてください`。型が違う：`<メソッド>() は整数・10 進数の引数だけに付けられます: <name>`。省略時の値が合わない：`IllegalArgumentException`（5.3） |
| `matches(String regex)` | 直前の文字列の引数に、形の制約を付ける（値の全体が一致）。説明は `形 <regex>` | 最初に正規表現をコンパイルするので、正規表現の誤りは、ほかの検査より先に `PatternSyntaxException`。直前の引数がない：`matches() の前に引数を加えてください`。型が `ArgumentType.STRING` と同じインスタンスでない（`runName()` の直後を含む）：`matches() は文字列の引数だけに付けられます: <name>` |
| `minSize(int)`・`maxSize(int)` | 直前のリストの引数に、要素の数の下限・上限の制約を付ける。説明は `要素 <n> 個以上`・`要素 <n> 個以下` | 直前の引数がない：`<メソッド>() の前に引数を加えてください`。型がリストでない：`<メソッド>() はリストの引数だけに付けられます: <name>` |
| `build()` | 仕様を作る。引数がなければ `ArgumentSpec.none()`。作った仕様は、その後のビルダーの変更の影響を受けない | — |

（「直前の引数がない」「型が違う」は `IllegalStateException`。）

### 5.5 解析

`ArgumentSpec#parse` は、次の手順で解析する。誤りは 1 つだけ報告する（`ArgumentException`。メッセージは利用者に示す文）。

1. 指定された引数を、指定された順に調べる。それぞれについて：
   1. 最初の `=` の位置が 0 以下（`=` がない、または名前が空）なら `引数は name=value の形で指定してください: <引数>`。
   2. 仕様にない名前なら `未定義の引数です: <name>`。
   3. 既に指定された名前なら `引数が重複しています: <name>`。
   4. 型の変換の関数で値を変換する。関数が実行時例外を投げたら `引数 <name> の値を <表示名> として解釈できません: <値>`（秘密の値なら `引数 <name> の値を <表示名> として解釈できません（秘密の値のため表示しない）`）。原因の例外を `cause` に付ける。
   5. 変換の関数が `null` を返した（リストの要素の変換の関数が `null` を返した場合や、独自の変換の関数の中で呼んだ `ArgumentType#parse` が `null` の結果で投げた場合を含む）なら、`ArgumentException` ではなく `IllegalStateException`（`引数 <name> の値を変換できません`。`cause` は 5.2 の `型 … の変換の関数が null を返しました（null を返してはならない）`）を投げる。
   6. 制約を定義した順に調べ、最初に合わない制約で `引数 <name> の値が条件（<制約の説明>）に合いません: <値>`（秘密の値なら `…に合いません（秘密の値のため表示しない）`）。
2. 定義した順に、指定されなかった引数を調べる。必須なら欠落とし、任意で省略時の値があれば、その値を補う。
3. 欠落があれば `必須の引数がありません: <name1>, <name2>, ...`（定義した順に `, ` でつなぐ）。

したがって、指定された引数の誤りは、引数を指定した順で最初のものを報告し、必須の引数の欠落は、指定された引数に誤りがないときだけ報告する。

### 5.6 解析した値（`Arguments`）

`public final class Arguments`。解析で作る（コンストラクタは公開しない）。

| メソッド | 内容 | 誤り |
|---|---|---|
| `<T> Optional<T> find(Argument<T>)`・`<T> T get(Argument<T>)` | 定数の定義で取り出す。定義が仕様の定義と等しい（`equals`）こと | 等しくない：`IllegalArgumentException`（`引数の仕様にない定義です: <name>`） |
| `<T> Optional<T> find(String name, ArgumentType<T> type)`・`get(name, type)` | 名前と型で取り出す | 仕様にない名前：`引数の仕様にない名前です: <name>`。型が違う（インスタンスが違う）：`引数 <name> の型は <定義の表示名> です。<指定の表示名> としては取り出せません`（どちらも `IllegalArgumentException`） |
| `findString`・`getString`、`findInteger`・`getInteger`、`findLong`・`getLong`、`findDecimal`・`getDecimal`、`findBoolean`・`getBoolean`、`findDate`・`getDate`、`findDateTime`・`getDateTime`、`findCharset`・`getCharset` | 型の定数で `find(name, type)`・`get(name, type)` を呼ぶ | 同上 |
| `findEnum(name, Class<E>)`・`getEnum(name, Class<E>)` | `enumOf` の型で取り出す | 同上 |
| `findList(name, ArgumentType<E>)`・`getList(name, ArgumentType<E>)` | `listOf(element)` の型で取り出す | 同上 |
| `Map<String, String> asMap()` | 記録用の、名前と文字列の対応（変更できない） | — |
| `Optional<String> runName()` | `run-name` を宣言していれば、その値（省略なら空）。宣言していなければ空 | — |
| `boolean dryRun()` | `dry-run` を宣言していれば、その値（省略なら `false`）。宣言していなければ `false` | — |

- `get` 系は、値がなければ `IllegalStateException`（`引数に値がありません: <name>`）。`find` 系は空。
- 値は、指定した値を変換したもの、または省略時の値。省略時の値のない任意の引数を省略したら、値はない。
- `asMap()` の並びは、指定した引数を指定した順に、続けて省略時の値を補った引数を定義した順に。値は、指定した文字列そのまま（秘密の値は `***`）、または省略時の値の表示（5.3 の `displayedDefaultValue`）。値のない引数は含めない。

### 5.7 制約（`ArgumentConstraint<T>`）

`public record ArgumentConstraint<T>(String description, Predicate<? super T> test)`。`description`・`test` が `null` なら `NullPointerException`（メッセージは `description`・`test`）。`boolean accepts(T value)` は `test` の結果。

### 5.8 予約した引数

| 名前 | 宣言 | 受け取り | 宣言しないサブコマンドに指定 |
|---|---|---|---|
| `run-name` | `runName(説明)`（必須。`optional()` で任意） | `CommandContext#runName()` | 未定義の引数（8） |
| `dry-run` | `dryRun(説明)`（任意。省略時 `false`） | `CommandContext#dryRun()` | 未定義の引数（8） |

`run-name` の値は、実行中、基盤の `ExecutionContext.RUN_NAME` に束縛する（6.2）。`dry-run=true` のとき、開始のログは「（dry-run）」付き（4.8）。何をしないかはサブコマンドが決める。

### 5.9 `ArgumentException`

`public class ArgumentException extends Exception`（検査例外。`final` でない）。コンストラクタは `(String message)` と `(String message, Throwable cause)`。メッセージは利用者に示す文で、仕組みは標準エラーにそのまま出す（4.6）。

---

## 6. 実行

### 6.1 サブコマンドを書くための型

`public interface SubCommand`：

- `default String description()`：使い方の一覧に出す説明。既定は空文字。
- `default ArgumentSpec argumentSpec()`：引数の仕様。既定は `ArgumentSpec.none()`。
- `ExitStatus execute(CommandContext context) throws Exception`：実行する。

`public interface CommandContext`（仕組みが作って渡す）：

- `String name()`：サブコマンド名。
- `Arguments arguments()`：解析した引数。
- `default Optional<String> runName()`：`arguments().runName()`。
- `default boolean dryRun()`：`arguments().dryRun()`。
- `default boolean isCancelled()`：中断を要求されたか（既定は `false`。仕組みの実装は 7 章のとおり）。
- `FileSpaceManager fileSpaceManager()`：ファイル操作の窓口。仕組みが開いて閉じる。サブコマンドは閉じない。

`public enum ExitStatus`：`NORMAL(0)`・`WARNING(4)`・`ERROR(8)`。`int code()` で終了コードを返す。

### 6.2 実行の流れ（`SubCommandRunner`）

`SubCommandRunner` は `ApplicationRunner` と `ExitCodeGenerator` を実装する。終了状態を持ち（初期値は `ERROR`）、`getExitCode()` でその終了コードを返す。`run(ApplicationArguments)` で、non-option 引数について次を行い、その結果を終了状態にする。

1. 引数がなければ、4.6 のとおり `ERROR`。
2. 1 つ目が `help` なら、4.5 のとおり。
3. サブコマンドを解決する（4.3）。できなければ 4.6 のとおり `ERROR`。
4. 残りの引数を、サブコマンドの引数の仕様で解析する（5.5）。`ArgumentException` なら 4.6 のとおり `ERROR`。
5. 開始のログを出す（4.8）。
6. 中断を受け取るシャットダウンフック（`ShutdownGuard`）を登録する（7 章）。
7. 機能ID（`ExecutionContext.FUNCTION_ID`）にサブコマンド名を、`run-name` の値があれば実行識別名（`ExecutionContext.RUN_NAME`）に、その値を `ScopedValue` で束縛する。その中で、`FileSpaces#openManager()` で窓口を try-with-resources で開き、`CommandContext`（名前・引数・窓口・中断の要求）を作って `execute` を呼ぶ。窓口は、サブコマンドが戻っても例外を投げても閉じる（一時領域も消える）。
8. `execute` の結果を終了状態にする。`Exception` なら、失敗のログ（中断の要求のあとなら中断の例外のログ）を出して `ERROR`。中断を要求されていれば、中断のログを出して `ERROR`。
9. 終了のログを出す。
10. どの場合も（`Error` で抜けた場合も。`finally` で行う）、サブコマンドが終わったことを中断の要求に知らせ、中断を要求されていなければフックを外す（シャットダウンが既に始まっていて外せない場合は無視する）。`Error` は捕まえず、Runner の外へ出る。

### 6.3 起動（`CliLauncher`）

`public final class CliLauncher`：

- `static int run(Class<?> source, String... args)`：`run(new Class<?>[] {source}, args)`。
- `static int run(Class<?>[] sources, String... args)`：
  1. `new SpringApplication(sources)` を作る。
  2. Spring のシャットダウンフックを登録しない（`setRegisterShutdownHook(false)`）。
  3. 既定のプロパティ（`setDefaultProperties`）に `logging.register-shutdown-hook=false` を置く（利用側の設定で上書きできる）。
  4. `SpringApplication.exit(application.run(args))` を返す。
  5. 実行時例外（起動の失敗。サブコマンドの `Error` は Spring Boot が包んで実行時例外になる）なら `8` を返す。原因は Spring Boot が記録する。
- JVM は終了させない。アプリケーションの `main` は `System.exit(CliLauncher.run(MyApplication.class, args))` とする。

### 6.4 公開の範囲

| 型 | 公開 |
|---|---|
| `SubCommandRunner` | `public class`（`final` でない）。コンストラクタ `(SubCommandRegistry, FileSpaces, Duration gracePeriod)` は package-private |
| `SubCommandRunnerConfiguration`・`FileSpacesConfiguration` | `public class`（`final` でない）。引数なしの `public` コンストラクタ（Javadoc 付き）。`FileSpacesConfiguration#fileSpaces(CliProperties)` は `public` の `@Bean` メソッド、`SubCommandRunnerConfiguration` の 2 つの `@Bean` メソッドは package-private |
| `SubCommandNames` | `public final class`（4.2） |
| `SubCommandRegistry`・`UsagePrinter`・`Cancellation`・`ShutdownGuard`・`DefaultCommandContext` | package-private |

### 6.5 自動構成

`META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` に、次の 2 つを書く。

```
cherry.cli.core.config.FileSpacesConfiguration
cherry.cli.core.runner.SubCommandRunnerConfiguration
```

- `FileSpacesConfiguration`（`@AutoConfiguration`、`@EnableConfigurationProperties(CliProperties.class)`）：`FileSpaces` の Bean（8 章）。
- `SubCommandRunnerConfiguration`（`@AutoConfiguration`）：`SubCommandRegistry`（`ListableBeanFactory` から作る）と `SubCommandRunner`（台帳・`FileSpaces`・`CliProperties` の `shutdown().gracePeriod()` から作る）の Bean。`CliProperties` の Bean は、`FileSpacesConfiguration` の `@EnableConfigurationProperties` が登録する。
- 仕組みのクラスにはコンポーネントスキャン用の注釈（`@Component` など）を付けない。アプリケーションが `@SpringBootApplication` で仕組みのパッケージまでスキャンしても、自動構成のクラスはスキャンから外れるので、Runner は 1 つだけになる。

---

## 7. 中断

実行中（6.2 の 6〜10 の間）に JVM がシャットダウンを始めると（Ctrl+C・SIGTERM など）、Runner が登録したシャットダウンフック（`ShutdownGuard`。スレッド名 `cli-shutdown`）が、次のように動く。フックのログは、実行の流れと同じロガー（`SubCommandRunner`）に出す。JVM を止める処理は差し替えられる（本番は `Runtime#halt`。テストでは終了コードを記録する処理）。

1. 中断を要求する。サブコマンドがまだ終わっていなければ、要求を記録し（`CommandContext#isCancelled()` が `true` になる）、サブコマンドを実行するスレッドに割り込む（`Thread#interrupt`）。
   - サブコマンドが既に終わっていた場合は、その終了状態の終了コードで JVM を止める（`Runtime#halt`）。
2. `中断を受け取りました。…` のログを出し、サブコマンドが終わる（6.2 の 10 で知らせる）のを、`cli.shutdown.grace-period`（既定 10 秒）まで待つ。
3. 上限を過ぎたら `…打ち切ります` のログを出す。
4. 終了コード 8 で JVM を止める（`Runtime#halt(8)`。シャットダウンの最中は `System.exit` を呼べないため）。

サブコマンドは、時々 `isCancelled()` を調べるか、`InterruptedException` を受けて、後始末をしてから早めに戻る。中断されたサブコマンドは、戻した終了状態にかかわらず `ERROR` になり（6.2 の 8）、中断のログと終了のログを出す。

要求と終わりの順は、1 つの鍵で決める（要求より先に終わっていれば要求しない）。`Error` で抜けた場合も 6.2 の 10 でフックを外すので、JVM の終了時にフックが待つことはない。

---

## 8. 設定（`cli.*`）

`public record CliProperties(@Nullable FileSpaceProperties fileSpace, @DefaultValue ShutdownProperties shutdown)`（`@ConfigurationProperties("cli")`）。入れ子の record（すべて `public`）：

- `ShutdownProperties(@DefaultValue("10s") Duration gracePeriod)`
- `FileSpaceProperties(@Nullable String baseDirectory, @DefaultValue("temp") String tempSpace, @DefaultValue Map<String, String> spaces, @DefaultValue Map<String, SharedSpaceProperties> sharedSpaces, @DefaultValue List<RunSpaceProperties> runSpaces, @DefaultValue List<TransferProperties> transfers)`。コンパクトコンストラクタで、それぞれ `Map.copyOf`・`List.copyOf` する（変更できない）
- `SharedSpaceProperties(String subPath, @DefaultValue List<String> functionIds)`（`List.copyOf`）
- `RunSpaceProperties(String functionId, String runName, String subPath)`
- `TransferProperties(String from, String to, @DefaultValue List<TransferAction> actions)`（`List.copyOf`）

`@DefaultValue` の付いた対応・リストは、指定しなければ空。ただし、共用領域の `function-ids` を書かずに空にすると、基盤の設定の検査（`共用領域 <ID> の使ってよい機能ID が空です`）で起動に失敗する（8）。

| プロパティ | 型・既定 | 内容 |
|---|---|---|
| `cli.file-space.base-directory` | 文字列（必須） | 基盤の基底ディレクトリ `app` の実際のディレクトリ。あらかじめ存在していること |
| `cli.file-space.temp-space` | 文字列（既定 `temp`） | 一時領域のサブパス |
| `cli.file-space.spaces.<機能ID>` | 文字列の対応 | 機能ID 領域のサブパス。機能ID はサブコマンド名 |
| `cli.file-space.shared-spaces.<ID>.sub-path`・`.function-ids[n]` | 文字列・文字列のリスト | 共用領域と、使ってよい機能ID |
| `cli.file-space.run-spaces[n].function-id`・`.run-name`・`.sub-path` | 文字列 | 実行領域 |
| `cli.file-space.transfers[n].from`・`.to`・`.actions[n]` | 文字列・基盤の `TransferAction` のリスト（`copy`・`move`） | 許可ルール |
| `cli.shutdown.grace-period` | `Duration`（既定 `10s`） | 中断を受け取ってから、サブコマンドが終わるのを待つ時間の上限 |

`FileSpacesConfiguration#fileSpaces(CliProperties)`：

- `cli.file-space` がない、`base-directory` がない、または空白だけなら、`IllegalStateException`（`ファイル領域が設定されていません。cli.file-space.base-directory を指定してください`）。起動は失敗し、終了コードは 8。
- 基盤の設定（`FileSpacesConfig`）を次のように組み立て、`FileSpaces.initialize` で初期化する。基盤の検査に違反した設定（基底ディレクトリがない、サブパスの書き忘れなど）も、起動の失敗（8）になる。
  - 基底ディレクトリ：`app`（`FileSpacesConfig.APP_BASE_DIRECTORY`）を `Path.of(base-directory)` で 1 つだけ。
  - 領域：`spaces` を機能ID の辞書順に `SpaceDefinition.function(機能ID, app, サブパス)`、続けて `SpaceDefinition.temp(app, temp-space)`。
  - 共用領域：`shared-spaces` を ID の辞書順に `new SharedSpaceDefinition(ID, app, sub-path, Set.copyOf(function-ids))`。
  - 実行領域：`run-spaces` の順に `new RunSpaceDefinition(function-id, run-name, app, sub-path)`。
  - 許可ルール：`transfers` の順に `new TransferRule(from, to, Set.copyOf(actions))`。
- 設定の値の誤り（列挙の値の誤りなど）で設定を読み込めない場合も、起動の失敗（8）になる。

---

## 9. 利用側に配るもの（testFixtures）

利用側は `testImplementation(testFixtures("cherry.cli:java-cli-etude"))` で取り込む。

### 9.1 `CliArchRules`

`public final class CliArchRules`（`cherry.cli.core.archunit`）。

- `public static final ArchRule NO_INTERNAL_ACCESS`：`cherry.cli.core..` の外のクラスは、`cherry.cli.core.runner..`・`cherry.cli.core.config..` のクラスに依存しない。説明文は `CLI の仕組みの外のクラスは、実行の仕組み（cherry.cli.core.runner）と設定（cherry.cli.core.config）に依存しない`。検査対象が 0 件でも失敗しない（`allowEmptyShould(true)`）。

### 9.2 `CliTester` と `CliResult`

`public final class CliTester`（`cherry.cli.core.testing`）。変更できない。

- `static CliTester of(Class<?>... sources)`：構成クラスがなければ `IllegalArgumentException`（`構成クラスを 1 つ以上指定してください`）。
- `CliTester property(String name, String value)`：`--<name>=<value>` を加えた新しいインスタンスを返す。
- `CliTester baseDirectory(Path directory)`：`property("cli.file-space.base-directory", directory.toString())`。
- `CliResult run(String... args)`：加えたパラメータ（加えた順）のあとに `args` を並べて `CliLauncher.run(sources, ...)` を呼ぶ。実行のあいだ `System.out`・`System.err` を、元の出力先と取り込み先の両方に書く流れに差し替え（文字コードは元の流れの `charset()`）、終わったら元に戻す。JVM 全体で 1 度に 1 つだけ実行する（`synchronized`）。

`public record CliResult(int exitCode, String out, String err)`：`String all()` は `out + err`。ログ（Spring Boot の既定では標準出力）は `out` に入る。

---

## 10. 事例（`examples/cli-sample`）

### 10.1 ビルド

- 別の Gradle のビルド（自前の Gradle Wrapper）。`settings.gradle.kts` は `rootProject.name = "cli-sample"`、`includeBuild("../..")`（ルートが取り込む基盤も入れ子の複合ビルドとして取り込まれる）。版はルートのバージョンカタログ（`../../gradle/libs.versions.toml`）を `libs` として読み込んで共有する。
- 座標 `group = "cherry.cli.example"`、`version = "0.0.0"`。プラグインは `java`・`org.springframework.boot` 4.2.1・Error Prone・Spotless・JaCoCo（計測は `cherry.cli.example.*`）。検査は、コンパイル・Error Prone・NullAway・Spotless・JaCoCo がルートと同じ。Javadoc の検査と、ソース・Javadoc の jar はない。
- 依存：`implementation(platform(SpringBootPlugin.BOM_COORDINATES))`、`implementation("cherry.cli:java-cli-etude")`、テストに `spring-boot-starter-test`・`testFixtures("cherry.cli:java-cli-etude")`・`testFixtures("cherry.filespace:java-file-space-manager")`・`junit-platform-launcher`。
- 実行可能 JAR は `build/libs/cli-sample.jar`（plain の jar は作らない）。

### 10.2 アプリケーション

- `cherry.cli.example.SampleApplication`：`@SpringBootApplication`。`main` は `System.exit(CliLauncher.run(SampleApplication.class, args))`。
- `src/main/resources/application.yml`：

```yaml
spring:
  main:
    banner-mode: "off"  # YAML では引用符がないと真偽値の false になる
    log-startup-info: false
    web-application-type: none
logging:
  level:
    root: warn
    cherry.cli: info
cli:
  file-space:
    base-directory: clidata
```

### 10.3 サブコマンド

サブコマンドは、Bean 名を明示して登録する（`@Component("Hello")`・`@Component("CountLines")`。Spring の既定の Bean 名 `hello` は PascalCase でないので解決できない）。

`hello`（`cherry.cli.example.command.Hello`、Bean 名 `Hello`）：

- 説明：`挨拶を出す`
- 引数：`name`（文字列、省略時 `world`、`挨拶する相手`）、`times`（整数、省略時 `1`、`繰り返す回数`、制約 `min(1)`）
- `Hello, <name>!` を `times` 回、標準出力に出して `NORMAL`。

`count-lines`（`cherry.cli.example.command.CountLines`、Bean 名 `CountLines`）：

- 説明：`ファイルの行数を数える`
- 引数：`file`（文字列、必須、`入力ファイル（領域からの相対パス）`）、`output`（文字列、任意・値なし、`行数を書くファイル（領域からの相対パス。既にあれば上書き）`）、`encoding`（文字コード、省略時 `UTF-8`、`入力ファイルの文字コード`）、`run-name`（任意、`実行識別名（指定すると実行領域のファイルを扱う）`）、`dry-run`（`true なら行数を数えるだけで、output には書かない`）
- 実行識別名があれば `currentRunSpace()`、なければ `currentSpace()` を自分の領域とする。
- `file` を `encoding` で読み、行数（`BufferedReader#lines` の数）を標準出力に出す。
- `output` があれば、`dry-run` なら `dry-run のため書きません: <output>` を標準出力に出し、そうでなければ `<行数>\n` を `encoding` で `output` に書く（上書き）。
- 行数が 0 なら `WARNING`、そうでなければ `NORMAL`。入力ファイルを開けないなどの例外は、仕組みが `ERROR` にする。

---

## 11. テストと PCL

### 11.1 仕組みのテスト

| テストクラス | 内容 |
|---|---|
| `CliLauncherTest` | 起動の形（`CliLauncher` の入口・構成クラス・コンポーネントスキャン）と、起動の失敗 |
| `SubCommandExecutionTest` | サブコマンドの実行（終了コード・出力・ログ・束縛・秘密の値・`dry-run`） |
| `SubCommandResolutionTest` | サブコマンドの解決と使い方（不明・`help`・引数の誤り） |
| `FileSpaceIntegrationTest` | ファイル領域（窓口の開閉・一時領域・各領域と許可ルールの設定） |

これらは、自動構成だけのテスト用アプリ（`TestApplication`）とテスト用のサブコマンド（`ProbeCommands`）を、共通の部品（`CliTestSupport`）から `CliTester` で起動する。
| `ShutdownTest` | 中断（別の JVM を起動し、`ProcessHandle#destroy()` で SIGTERM を送る。Windows では動かさない） |
| `ShutdownGuardTest` | 中断のフックの判断（同じ JVM。JVM を止める処理を差し替える） |
| `CancellationTest` | 中断の要求とサブコマンドの終わりの順序（同じ JVM） |
| `ArgumentParserTest` | 引数の解析（型の変換・省略時の値・誤りとその報告の順・記録） |
| `ArgumentsTest` | 解析した値の取り出しの誤り |
| `ArgumentSpecBuilderTest` | 引数の仕様の組み立て（定義の誤り・型名のメソッド・引数名の規則・`null`） |
| `ArgumentTypeTest` | 値の型（独自の型・書き方・リスト） |
| `ArgumentConstraintTest` | 値の制約 |
| `SensitiveArgumentTest` | 秘密の値 |
| `ReservedArgumentTest` | 予約した引数（`run-name`・`dry-run`） |
| `UsagePrinterTest` | 使い方の出力 |
| `SubCommandNamesTest` | サブコマンド名と Bean 名の変換 |
| `CliArchRulesTest` | 利用側に配る ArchUnit のルール（`cherry.cli.archprobe` の確認用のクラスに当てる） |
| `CliTesterTest` | 利用側に配るテストの道具 |
| `FileAccessArchTest` | 仕組みがファイル API を直接使わない |
| `PackageDependencyArchTest` | パッケージの依存の向き（3 章） |

### 11.2 事例のテスト

| テストクラス | 内容 |
|---|---|
| `SampleApplicationTest` | `hello`・`count-lines` の動き（`CliTester`） |
| `ApplicationYmlTest` | `application.yml` の既定値 |
| `ArchitectureTest` | `FileSpaceArchRules.NO_DIRECT_FILE_ACCESS` と `CliArchRules.NO_INTERNAL_ACCESS` |

### 11.3 PCL

- テストクラスごとに、マトリクス型の PCL（`docs/pcl/*.md`、事例は `examples/cli-sample/docs/pcl/*.md`）を置く。
- PCL は手で書かず、定義（`docs/pcl/tools/defs/core/*.py`・`defs/example/*.py`）から `python3 docs/pcl/tools/generate.py` で作る。一覧（`README.md`）の列数と行数も、このとき直す。
- `generate.py --check` は、ファイルを書き換えずに、定義との一致、◯ の付け方、テストメソッドと対応表の一致、一覧の数、定義のない PCL を検査する。`--check` なしでも、作り直したあとに同じ整合（定義との一致を除く）を検査する。どちらも、食い違いがあれば終了コード 1。
- 読み方と保守の方針は [PCL の一覧](pcl/README.md) を参照。

---

## 12. 制約と既知の事項

- 引数の値は、OS のコマンドラインの文字列そのまま。コマンドラインに書いた値は、プロセスの一覧やシェルの履歴に残りうる（秘密の値の指定は、記録・メッセージ・使い方に出さないだけ）。
- リストの引数の要素に、カンマは含められない。
- サブコマンドが `Error` を投げた場合は、終了コードは 8 だが、終了のログは出ない（4.8）。
- Windows では、`ProcessHandle#destroy()` などによる終了ではシャットダウンフックが動かないので、中断の扱い（7 章）が働かない場合がある。
- 中断のフックは `Runtime#halt` で JVM を止めるので、ほかのシャットダウンフック（アプリケーションが登録したものを含む）は、最後まで動かない場合がある。
