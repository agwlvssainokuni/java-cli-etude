# マトリクス型 PCL：`SubCommandResolutionTest`（サブコマンドの解決と使い方）

対象：`src/test/java/cherry/cli/SubCommandResolutionTest.java`
仕様：`README.md` の「使い方」「サブコマンドの作り方」「設定（`cli.*`）」、[仕様書](../specification.md) の 4・6〜8 章

サブコマンドの解決と使い方を確かめます：サブコマンドがない・不明、Bean 名の規則、組み込みの `help`、引数の誤りで使い方を出すこと。行は大項目（太字）と詳細項目（└）の階層に分け、◯ は詳細項目にだけ付けます。テストの前提は次のとおりです。

- 実行には、`CliTestSupport` の道具（仕組みが配る `CliTester`）を使います。`cli()` は、一時ディレクトリ（`@TempDir`）を基底ディレクトリにし、機能ID 領域 `count-lines` を `functions/count-lines` に置いた道具です。`cliWithoutFileSpace()` は設定を付けません。`capture(...)` は、その実行の終了コードと標準出力・標準エラーを返します（ログは標準出力）。
- アプリケーションの代わりに、自動構成だけを有効にした `TestApplication` と、テスト用のサブコマンドの構成クラス `ProbeCommands` を使います。`hello`・`count-lines` は、事例のサブコマンドと同じ形のテスト用の実装です（仕組みのテストが事例に依存しないため）。
- `Help` は予約した名前に当たる Bean で、呼ばれないことを確かめるために置いています。`NotCommand` は `SubCommand` でない Bean、`badName` は Bean 名が PascalCase でない `SubCommand` です。

## 1. マトリクス型PCL

| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[起動の設定（Spring Boot のパラメータ）]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 基底ディレクトリ：存在するディレクトリ（一時ディレクトリ） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ 機能ID 領域 `count-lines` を設定 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[サブコマンド名]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 指定しない |   |   |   |   | ◯ |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-2.2 | └ 該当する `SubCommand` の Bean がある | ◯ | ◯ | ◯ | ◯ |   |   |   |   | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.3 | └ 該当する Bean がない（`no-such`） |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.4 | └ kebab-case でない（`Hello`） |   |   |   |   |   |   | ◯ |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-2.5 | └ Bean はあるが `SubCommand` でない（`not-command`） |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.6 | └ Bean 名が PascalCase でない `SubCommand`（`badName`）に当たりそうな名前（`bad-name`・`badName`・`badname`） |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ |   |   |   |   |   |   |
| IN | IN-2.7 | └ 組み込みの `help` |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-3 | **[実行するサブコマンド]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ `hello`（テスト用。事例と同じ形。`name`・`times` を受け取る。ファイルを扱わない） | ◯ |   |   |   |   |   |   |   | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.2 | └ `count-lines`（テスト用。事例と同じ形。ファイルを扱う。`run-name` を任意で受け取る。`dry-run` を宣言する） |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.3 | └ `warn`（テスト用。警告を返す。`run-name` を任意で受け取る） |   | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.4 | └ `fail-hard`（テスト用。例外を投げる。引数の仕様は既定（引数なし）） |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.5 | └ Bean 名 `Help` の `SubCommand`（テスト用。予約した名前に当たる。呼ばれたら `利用者の help` と出す） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ |
| IN | IN-4 | **[サブコマンドの引数]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-4.1 | └ 仕様にない名前（`nme=x`） |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-4.2 | └ 型に変換できない値（`times=two`） |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-4.3 | └ 必須の引数がない |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-4.4 | └ 引数を取らないサブコマンドに引数（`x=1`） |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-5 | **[実行識別名（`run-name`）]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-5.1 | └ 受け取るサブコマンドに、不正な値（`a/b`・空） |   | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-5.2 | └ 受け取らないサブコマンドに指定 | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-6 | **[起動するアプリケーション（`CliLauncher.run` に渡す構成クラス）]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-6.1 | └ 構成クラスの配列（`TestApplication`・`ProbeCommands`。`run(Class<?>[], ...)`） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-7 | **[`help` の引数]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-7.1 | └ なし |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   | ◯ |   |
| IN | IN-7.2 | └ サブコマンド名 1 つ（`hello`） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-7.3 | └ 不明な名前（`no-such`） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-7.4 | └ 2 つ以上（`hello count-lines`） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-7.5 | └ 予約した名前（`help help`） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[終了コード]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 0（正常） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ |   |   | ◯ | ◯ |
| OU | OU-1.2 | └ 8（異常） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   | ◯ | ◯ |   |   |
| OU | OU-2 | **[標準出力・ログ]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ サブコマンドは実行されない（出力がない） |   |   |   |   |   | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-2.2 | └ 開始のログを出さない |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-2.3 | └ 予約した名前の Bean（`Help`）を実行しない |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ |
| OU | OU-3 | **[標準エラー]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ サブコマンドを指定するよう求める |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.2 | └ サブコマンドの一覧（`SubCommand` の Bean で、Bean 名が PascalCase のものだけ） |   |   |   |   | ◯ | ◯ | ◯ | ◯ |   |   |   | ◯ |   |   |   |   |   | ◯ |   |   |   |
| OU | OU-3.3 | └ 不明なサブコマンド（名前） |   |   |   |   |   | ◯ | ◯ | ◯ |   |   |   |   | ◯ | ◯ | ◯ |   |   |   |   |   |   |
| OU | OU-3.4 | └ 引数の誤りのメッセージ（未定義・解釈できない・必須） | ◯ | ◯ | ◯ | ◯ |   |   |   |   | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.5 | └ サブコマンドの使い方（`引数名=<型の名前>`・「引数: なし」） |   | ◯ | ◯ | ◯ |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.6 | └ `help`：全体の使い方とサブコマンドの一覧を、標準出力に出す（`help` の行は 1 つ。標準エラーには出さない） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   | ◯ | ◯ |
| OU | OU-3.7 | └ `help <subcommand>`：そのサブコマンドの使い方（引数と省略時の値）を、標準出力に出す |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-3.8 | └ `help` の誤りのメッセージ（不明なサブコマンド・数が多い） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ |   |   |

## 2. 列（チェック項目）とJUnitテストの対応表

- C01: `rejectsRunNameNotAcceptedOrInvalid`（`hello run-name=run-1`） — 受け取らないサブコマンドでは未定義の引数
- C02: `rejectsRunNameNotAcceptedOrInvalid`（`warn run-name=a/b`） — `/` を含む値は解析の誤り
- C03: `rejectsRunNameNotAcceptedOrInvalid`（`warn run-name=`） — 空の値は解析の誤り
- C04: `rejectsArgumentsByDefault` — 既定の仕様（引数なし）のサブコマンドに引数を渡すと 8
- C05: `returnsErrorWithUsage`（引数なし） — サブコマンドを求め、`SubCommand` の Bean だけを一覧に出す
- C06: `returnsErrorWithUsage`（`no-such`） — 不明なサブコマンドとして一覧を出す
- C07: `returnsErrorWithUsage`（`Hello`） — kebab-case でない名前は解決せず、不明なサブコマンドとして一覧を出す（`hello` は実行されない）
- C08: `returnsErrorWithUsage`（`not-command`） — `SubCommand` でない Bean は解決せず、不明なサブコマンドとして一覧を出す
- C09: `returnsErrorOnInvalidArguments`（`hello nme=x`） — 未定義の引数と、型の名前つきの使い方
- C10: `returnsErrorOnInvalidArguments`（`hello times=two`） — 型に変換できない値
- C11: `returnsErrorOnInvalidArguments`（`count-lines` で `file` なし） — 必須の引数がない
- C12: `excludesSubCommandBeanWithNonPascalCaseName`（引数なし） — Bean 名 `badName` の `SubCommand` を一覧に出さない
- C13: `excludesSubCommandBeanWithNonPascalCaseName`（`bad-name`） — Bean 名 `BadName` を探すので `badName` に届かず、不明なサブコマンド
- C14: `excludesSubCommandBeanWithNonPascalCaseName`（`badName`） — kebab-case でないので解決せず、不明なサブコマンド
- C15: `excludesSubCommandBeanWithNonPascalCaseName`（`badname`） — Bean 名 `Badname` を探すので `badName` に届かず、不明なサブコマンド
- C16: `helpPrintsUsageToStandardOutput`（`help`） — 全体の使い方とサブコマンドの一覧（`help` の行を含む）を標準出力に出して 0。開始のログは出さない
- C17: `helpPrintsUsageToStandardOutput`（`help hello`） — `hello` の使い方（`name=<文字列>`・省略時の値 `world`）を標準出力に出して 0。`hello` は実行しない
- C18: `helpRejectsUnknownOrTooManySubcommands`（`help no-such`） — 不明なサブコマンドとして、一覧とともに標準エラーに出して 8
- C19: `helpRejectsUnknownOrTooManySubcommands`（`help hello count-lines`） — サブコマンドは 1 つだけと出して 8
- C20: `helpIsReservedForBuiltIn`（`help`） — Bean 名 `Help` のサブコマンドがあっても組み込みの `help` が動き、一覧の `help` の行は 1 つ
- C21: `helpIsReservedForBuiltIn`（`help help`） — 予約した名前を指定すると、全体の使い方を出して 0

## 3. 変換メモ・抜け漏れ/要確認事項

- 1 つの `@Test` で複数回実行するテストは、実行ごとに列を分けました。8 メソッドで 21 列です。
- 引数の解析そのもの（形・型の変換・重複・予約した名前）は、【他クラス】`cherry.cli.core.argument` のテスト（`ArgumentParserTest`・`ReservedArgumentTest` など）で、サブコマンド名と Bean 名の変換規則は、【他クラス】`SubCommandNamesTest` で、使い方の書式は、【他クラス】`UsagePrinterTest` で確かめています。
- このクラスでは ◯ が付かない行：ありません。
