# マトリクス型 PCL：`CliLauncherTest`（起動の形と起動の失敗）

対象：`src/test/java/cherry/cli/CliLauncherTest.java`
仕様：`README.md` の「使い方」「サブコマンドの作り方」「設定（`cli.*`）」、[仕様書](../specification.md) の 4・6〜8 章

`CliLauncher` の入口と起動の形（構成クラス 1 つ・配列、仕組みのパッケージまでのコンポーネントスキャン）と、ファイル領域の設定の誤りによる起動の失敗を確かめます。行は大項目（太字）と詳細項目（└）の階層に分け、◯ は詳細項目にだけ付けます。テストの前提は次のとおりです。

- 実行には、`CliTestSupport` の道具（仕組みが配る `CliTester`）を使います。`cli()` は、一時ディレクトリ（`@TempDir`）を基底ディレクトリにし、機能ID 領域 `count-lines` を `functions/count-lines` に置いた道具です。`cliWithoutFileSpace()` は設定を付けません。`capture(...)` は、その実行の終了コードと標準出力・標準エラーを返します（ログは標準出力）。
- アプリケーションの代わりに、自動構成だけを有効にした `TestApplication` と、テスト用のサブコマンドの構成クラス `ProbeCommands` を使います。`hello`・`count-lines` は、事例のサブコマンドと同じ形のテスト用の実装です（仕組みのテストが事例に依存しないため）。
- 起動の形を確かめるテストは、テスト用のサブコマンドを `@Import` した `ProbeApplication`・`ScanningApplication`（`@SpringBootApplication(scanBasePackages = "cherry.cli.core")`）を使います。

## 1. マトリクス型PCL

| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[起動の設定（Spring Boot のパラメータ）]** |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 基底ディレクトリ：存在するディレクトリ（一時ディレクトリ） |   |   |   |   | ◯ |   | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ 基底ディレクトリ：空文字 | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-1.3 | └ 基底ディレクトリ：空白 |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-1.4 | └ 基底ディレクトリ：存在しない |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-1.5 | └ 機能ID 領域 `count-lines` を設定 |   |   |   |   |   | ◯ |   | ◯ | ◯ |
| IN | IN-1.6 | └ ファイル領域の設定がない（`cli.file-space.*` を指定しない） |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-1.7 | └ 基底ディレクトリだけを指定しない（機能ID 領域の設定はある） |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-1.8 | └ 許可ルールの操作名の誤り（`actions[0]=copyy`） |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-1.9 | └ 実行領域のサブパスの書き忘れ（`function-id`・`run-name` だけ） |   |   |   |   |   |   |   |   | ◯ |
| IN | IN-2 | **[サブコマンド名]** |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 該当する `SubCommand` の Bean がある | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-3 | **[実行するサブコマンド]** |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ `hello`（テスト用。事例と同じ形。`name`・`times` を受け取る。ファイルを扱わない） | ◯ | ◯ | ◯ | ◯ |   | ◯ | ◯ | ◯ | ◯ |
| IN | IN-3.2 | └ `warn`（テスト用。警告を返す。`run-name` を任意で受け取る） |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-4 | **[サブコマンドの引数]** |   |   |   |   |   |   |   |   |   |
| IN | IN-4.1 | └ 仕様どおり |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-5 | **[起動するアプリケーション（`CliLauncher.run` に渡す構成クラス）]** |   |   |   |   |   |   |   |   |   |
| IN | IN-5.1 | └ 構成クラスの配列（`TestApplication`・`ProbeCommands`。`run(Class<?>[], ...)`） | ◯ | ◯ | ◯ | ◯ |   | ◯ |   | ◯ | ◯ |
| IN | IN-5.2 | └ 構成クラス 1 つ（`ProbeApplication`。`run(Class<?>, ...)`） |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-5.3 | └ 仕組みのパッケージ（`cherry.cli.core`）までコンポーネントスキャンする（`ScanningApplication`） |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-1 | **[終了コード]** |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 0（正常） |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-1.2 | └ 4（警告） |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-1.3 | └ 8（異常） | ◯ | ◯ | ◯ | ◯ |   | ◯ |   | ◯ | ◯ |
| OU | OU-2 | **[標準出力・ログ]** |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ サブコマンドの出力（`Hello, ...!`） |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-2.2 | └ 起動の失敗の理由が出る（ファイル領域が設定されていない・基底ディレクトリがない） | ◯ | ◯ | ◯ | ◯ |   | ◯ |   | ◯ | ◯ |
| OU | OU-2.3 | └ サブコマンドは実行されない（出力がない） | ◯ | ◯ | ◯ | ◯ |   | ◯ |   | ◯ | ◯ |
| OU | OU-2.4 | └ サブコマンドを 1 回だけ実行する（挨拶と開始のログが 1 つずつ。Runner が二重に登録されない） |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-3 | **[実行中の束縛と文脈]** |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ 機能ID（`ExecutionContext.FUNCTION_ID`）がサブコマンド名 |   |   |   |   | ◯ |   |   |   |   |

## 2. 列（チェック項目）とJUnitテストの対応表

- C01: `failsToStartWhenBaseDirectoryIsBlank`（空文字） — 起動に失敗して 8、サブコマンドは実行されない
- C02: `failsToStartWhenBaseDirectoryIsBlank`（空白） — 起動に失敗して 8、サブコマンドは実行されない
- C03: `failsToStartWithoutFileSpaceConfiguration` — ファイル領域の設定がなければ起動に失敗して 8、サブコマンドは実行されない（仕組みには基底ディレクトリの既定値がない）
- C04: `failsToStartWhenBaseDirectoryIsMissing` — 存在しない基底ディレクトリでは起動に失敗して 8、サブコマンドは実行されない
- C05: `runsWithSingleApplicationClass`（`warn`） — 構成クラス 1 つを渡す `CliLauncher.run(Class<?>, ...)` で起動して 4。`CliTester` は構成クラスの配列の形で起動するので、`CliLauncher` を直接呼び、出力の代わりに記録（機能ID）で確かめる。0
- C06: `failsToStartWhenOnlyBaseDirectoryIsOmitted` — 機能ID 領域はあるが基底ディレクトリがない設定では、起動に失敗して 8、サブコマンドは実行されない
- C07: `runsOnceEvenWhenCorePackagesAreScanned`（`hello name=scan`） — 仕組みのパッケージまでスキャンしても、挨拶と開始のログは 1 回だけで 0
- C08: `failsToStartOnInvalidFileSpaceConfiguration`（操作名の誤り） — 設定を読み込めず起動に失敗して 8（Spring Boot の起動失敗の報告に、誤ったプロパティ名）
- C09: `failsToStartOnInvalidFileSpaceConfiguration`（サブパスの書き忘れ） — 基盤の設定の検査で起動に失敗して 8

## 3. 変換メモ・抜け漏れ/要確認事項

- 1 つの `@Test` で複数回実行するテストは、実行ごとに列を分けました。7 メソッドで 9 列です。
- 仕組みのパッケージまでスキャンしたときにサブコマンドが 1 回だけ動くことは、`@SpringBootApplication` が自動構成のクラスをコンポーネントスキャンから外すことに頼っています。作るときに、`SubCommandRunner` に `@Component` を一時的に付けて Runner を 2 つにし、この列が失敗することを確かめました。
- 共用領域の `function-ids` の書き漏れによる起動の失敗は、【他クラス】`FileSpaceIntegrationTest` の `failsToStartWhenSharedSpaceFunctionIdsOmitted` で確かめています。
- このクラスでは ◯ が付かない行：ありません。
