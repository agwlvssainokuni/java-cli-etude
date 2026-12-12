# マトリクス型 PCL：`SubCommandExecutionTest`（サブコマンドの実行）

対象：`src/test/java/cherry/cli/SubCommandExecutionTest.java`
仕様：`README.md` の「使い方」「サブコマンドの作り方」「設定（`cli.*`）」、[仕様書](../specification.md) の 4・6〜8 章

解決できたサブコマンドの実行を確かめます：終了コード、出力、開始・終了・失敗のログ、機能ID と実行識別名の束縛、秘密の値、`dry-run`、プログラムの誤り。行は大項目（太字）と詳細項目（└）の階層に分け、◯ は詳細項目にだけ付けます。テストの前提は次のとおりです。

- 実行には、`CliTestSupport` の道具（仕組みが配る `CliTester`）を使います。`cli()` は、一時ディレクトリ（`@TempDir`）を基底ディレクトリにし、機能ID 領域 `count-lines` を `functions/count-lines` に置いた道具です。`cliWithoutFileSpace()` は設定を付けません。`capture(...)` は、その実行の終了コードと標準出力・標準エラーを返します（ログは標準出力）。
- アプリケーションの代わりに、自動構成だけを有効にした `TestApplication` と、テスト用のサブコマンドの構成クラス `ProbeCommands` を使います。`hello`・`count-lines` は、事例のサブコマンドと同じ形のテスト用の実装です（仕組みのテストが事例に依存しないため）。
- `warn` は、実行中の `CommandContext#name()`・機能ID・実行識別名・`CommandContext#runName()` を記録して警告を返します。`fail-hard` は例外、`throw-error` は `Error`（`AssertionError`）を投げます。`null-type` は、引数の型の変換の関数が `null` を返します。`secret` は、秘密の値 `token` を受け取って記録します。`cancellation` は、実行中の `isCancelled()` を記録します。

## 1. マトリクス型PCL

| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[起動の設定（Spring Boot のパラメータ）]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 基底ディレクトリ：存在するディレクトリ（一時ディレクトリ） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ 機能ID 領域 `count-lines` を設定 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.3 | └ ほかのパラメータ（`--logging...`・`--spring.main...`）をサブコマンドの前と引数の間に置く |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2 | **[サブコマンド名]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 該当する `SubCommand` の Bean がある | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-3 | **[実行するサブコマンド]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ `hello`（テスト用。事例と同じ形。`name`・`times` を受け取る。ファイルを扱わない） | ◯ | ◯ |   |   | ◯ | ◯ |   |   |   | ◯ |   | ◯ |   |   |   |   | ◯ |   |
| IN | IN-3.2 | └ `count-lines`（テスト用。事例と同じ形。ファイルを扱う。`run-name` を任意で受け取る。`dry-run` を宣言する） |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ |   |   |
| IN | IN-3.3 | └ `warn`（テスト用。警告を返す。`run-name` を任意で受け取る） |   |   | ◯ |   |   |   | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.4 | └ `fail-hard`（テスト用。例外を投げる。引数の仕様は既定（引数なし）） |   |   |   | ◯ |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-3.5 | └ `throw-error`（テスト用。`Exception` でない `Error`（`AssertionError`）を投げる） |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-3.6 | └ `null-type`（テスト用。引数の型の変換の関数が `null` を返す） |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-3.7 | └ `secret`（テスト用。秘密の値 `token` を受け取る） |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-3.8 | └ `cancellation`（テスト用。実行中の `CommandContext#isCancelled()` を記録する） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| IN | IN-4 | **[サブコマンドの引数]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-4.1 | └ 仕様どおり | ◯ | ◯ |   |   |   | ◯ |   |   |   | ◯ |   |   | ◯ | ◯ | ◯ | ◯ |   |   |
| IN | IN-4.2 | └ 仕様にない名前（`nme=x`） |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-4.3 | └ 型は正しいが、サブコマンドが受け付けない値（`hello times=0`） |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-5 | **[実行識別名（`run-name`）]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-5.1 | └ 受け取るサブコマンドに、正しい値を指定 |   |   | ◯ |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-5.2 | └ 受け取るサブコマンドで省略 |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-6 | **[試しに動かす指定（`dry-run`）]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-6.1 | └ 宣言したサブコマンドに `dry-run=true` |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-6.2 | └ 宣言したサブコマンドで省略 |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-6.3 | └ 宣言していないサブコマンドに指定 |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-7 | **[ファイルの状態（`count-lines`）]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-7.1 | └ 機能ID 領域に、行のある入力ファイルがある |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ |   |   |
| IN | IN-7.2 | └ `output` を指定 |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ |   |   |
| IN | IN-8 | **[起動するアプリケーション（`CliLauncher.run` に渡す構成クラス）]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-8.1 | └ 構成クラスの配列（`TestApplication`・`ProbeCommands`。`run(Class<?>[], ...)`） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1 | **[終了コード]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 0（正常） | ◯ |   |   |   |   | ◯ |   |   |   | ◯ |   |   |   | ◯ | ◯ |   |   | ◯ |
| OU | OU-1.2 | └ 4（警告） |   |   |   |   |   |   | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.3 | └ 8（異常） |   |   |   |   |   |   |   |   | ◯ |   | ◯ | ◯ | ◯ |   |   |   | ◯ |   |
| OU | OU-2 | **[標準出力・ログ]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ サブコマンドの出力（`Hello, ...!`） | ◯ |   |   |   |   | ◯ |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-2.2 | └ `times` の回数だけ出力 |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-2.3 | └ 失敗の理由がログに出る（例外のメッセージ・クラス名） |   |   |   |   |   |   |   |   | ◯ |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-2.4 | └ サブコマンドは実行されない（出力がない） |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-2.5 | └ 開始のログ（サブコマンド名と、省略時の値を含む引数） |   | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.6 | └ 終了のログ（終了状態と終了コード。正常の列では経過時間の形 `1.234s` も確かめる） |   | ◯ | ◯ | ◯ |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-2.7 | └ 失敗のログ（サブコマンド名） |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.8 | └ 開始のログを出さない |   |   |   |   | ◯ |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-2.9 | └ プログラムの誤りとして異常終了を記録する（「解釈できません」と使い方を出さない） |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-2.10 | └ 開始のログで、秘密の値を `***` にする（値を出力・ログのどこにも出さない） |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-2.11 | └ 開始のログを「サブコマンドを開始します（dry-run）」にし、引数に `dry-run=true` を出す（省略時は `dry-run=false`） |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ |   |   |
| OU | OU-3 | **[標準エラー]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ 引数の誤りのメッセージ（未定義・解釈できない・必須） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-3.2 | └ サブコマンドが出した誤りのメッセージ（`times は 1 以上にしてください: 0`） |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-4 | **[実行中の束縛と文脈]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-4.1 | └ 機能ID（`ExecutionContext.FUNCTION_ID`）がサブコマンド名 |   |   |   |   |   |   | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |
| OU | OU-4.2 | └ 実行識別名（`ExecutionContext.RUN_NAME`）が指定した値 |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-4.3 | └ 実行識別名を束縛しない |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| OU | OU-4.4 | └ `CommandContext#runName()` が指定した値 |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-4.5 | └ `CommandContext#runName()` が空 |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| OU | OU-4.6 | └ `CommandContext#name()` がサブコマンド名 |   |   |   |   |   |   | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |
| OU | OU-4.7 | └ サブコマンドは、秘密の値を指定した値のまま受け取る |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-4.8 | └ 中断を受け取っていなければ、`CommandContext#isCancelled()` は `false` |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-5 | **[ファイル]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-5.1 | └ `output` に行数を書く（機能ID 領域） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-5.2 | └ `dry-run=true` なら `output` に書かない（サブコマンドが `context.dryRun()` を受け取る） |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |

## 2. 列（チェック項目）とJUnitテストの対応表

- C01: `runsSubcommandWithArguments` — `hello name=CLI` を実行し、出力して 0 で終わる
- C02: `logsStartWithArgumentsAndEndWithStatus`（`hello name=CLI`） — 開始のログに省略時の値 `times=1` を含む引数、終了のログに `NORMAL(0)`
- C03: `logsStartWithArgumentsAndEndWithStatus`（`warn run-name=run-1`） — 開始のログに `run-name`、終了のログに `WARNING(4)`
- C04: `logsStartWithArgumentsAndEndWithStatus`（`fail-hard`） — 開始のログ（引数なし）、失敗のログ、終了のログに `ERROR(8)`
- C05: `logsStartWithArgumentsAndEndWithStatus`（`hello nme=x`） — 引数の誤りでは開始のログを出さない
- C06: `separatesSpringParametersFromSubcommandArguments` — `--` で始まる引数を前と間に置いても、サブコマンドの引数と区別する
- C07: `returnsWarningAndBindsFunctionIdAndRunName`（`run-name=run-1`） — 警告の 4、サブコマンド名、機能ID と実行識別名の束縛、`runName()` の値
- C08: `returnsWarningAndBindsFunctionIdAndRunName`（`run-name` を省略） — 警告の 4、実行識別名を束縛せず、`runName()` は空
- C09: `returnsErrorOnException` — サブコマンドの例外を記録して 8
- C10: `runsSubcommandWithTypedArguments` — 整数の引数 `times=2` で 2 回出力する
- C11: `returnsErrorOnErrorThrown` — `Error` を投げても 8 で終わり、メッセージが出る
- C12: `helloReturnsErrorOnNonPositiveTimes`（`hello times=0`） — サブコマンドが `ERROR` を返して 8、挨拶は出さず、誤りを標準エラーに出し、終了のログに `ERROR(8)`
- C13: `returnsErrorWithoutUsageWhenConverterReturnsNull`（`null-type v=x`） — 変換の関数が `null` を返すと、使い方を出さず異常終了として記録し 8
- C14: `masksSensitiveArgumentsInLogs`（`secret user=u token=t0k3n`） — 開始のログは `token=***` で、値はどこにも出ない。サブコマンドは値をそのまま受け取る
- C15: `dryRunIsPassedToSubcommandAndLogged`（`dry-run=true`） — 開始のログに（dry-run）と `dry-run=true` を出し、`output` には書かない
- C16: `dryRunIsPassedToSubcommandAndLogged`（省略） — 開始のログは `dry-run=false` で、`output` に書く
- C17: `dryRunIsPassedToSubcommandAndLogged`（`hello dry-run=true`） — 宣言していないサブコマンドでは、未定義の引数として 8
- C18: `reportsNoCancellationDuringNormalRun`（`cancellation`） — 中断を受け取っていない普通の実行では、`isCancelled()` は `false` で、0 で終わる

## 3. 変換メモ・抜け漏れ/要確認事項

- 1 つの `@Test` で複数回実行するテストは、実行ごとに列を分けました。12 メソッドで 18 列です。
- 開始・終了のログは、INFO で出ます（このテストは `application.yml` を持たず、Spring Boot の既定のログのレベル INFO で動きます）。事例の `application.yml` の設定で出ることは、事例の `SampleApplicationTest` で確かめています。
- `Error` は、Runner の `catch (Exception e)` を抜けます。Spring Boot が「Application run failed」として記録し、`IllegalStateException` に包んで投げるので、起動の失敗と同じ経路（`CliLauncher.run` の `catch (RuntimeException e)`）で 8 になります。このとき、Runner の失敗のログと終了のログは出ません（その列では、終了のログ・失敗のログの行に ◯ を付けていません）。
- 中断のときの実行（割り込み・中断のログ）は、【他クラス】`ShutdownTest`・`ShutdownGuardTest` で確かめています。
- アサーションの弱い列：
  - C02〜C05：ログだけを確かめ、終了コードを確かめていません（同じ実行の終了コードは、ほかの列で確かめています）。
- このクラスでは ◯ が付かない行：ありません。
