# マトリクス型 PCL：`CliTesterTest`（利用側に配るテストの道具）

対象：`src/test/java/cherry/cli/core/testing/CliTesterTest.java`
仕様：testFixtures の `CliTester`・`CliResult` の Javadoc、`README.md` の「アプリケーションの作り方」

仕組みが testFixtures で利用側に配るテストの道具 `CliTester`（アプリケーションを `CliLauncher` で起動し、終了コードと、その実行の標準出力・標準エラーを取る）を確かめます。テスト用のアプリケーション `EchoApplication` は、自動構成だけを有効にし、サブコマンド `echo` を持ちます。行は大項目（太字）と詳細項目（└）の階層に分け、◯ は詳細項目にだけ付けます。

## 1. マトリクス型PCL

| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[道具の設定]** |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 構成クラス（`EchoApplication`。`echo` は標準出力と標準エラーに書いて警告を返す） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |
| IN | IN-1.2 | └ 基底ディレクトリ（`baseDirectory`。一時ディレクトリ） | ◯ | ◯ |   | ◯ | ◯ |   | ◯ |   |
| IN | IN-1.3 | └ 任意のパラメータ（`property`。ログのレベルを `warn` にする） |   |   |   | ◯ |   |   |   |   |
| IN | IN-1.4 | └ 構成クラスを指定しない |   |   |   |   |   |   |   | ◯ |
| IN | IN-2 | **[実行]** |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 1 回 | ◯ |   | ◯ | ◯ | ◯ |   | ◯ |   |
| IN | IN-2.2 | └ 同じ道具で 2 回続けて |   | ◯ |   |   |   |   |   |   |
| IN | IN-2.3 | └ 基底ディレクトリを足す前の、元のインスタンスで実行 |   |   |   |   |   | ◯ |   |   |
| OU | OU-1 | **[結果]** |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 終了コードを返す | ◯ |   | ◯ | ◯ | ◯ |   |   |   |
| OU | OU-1.2 | └ 標準出力と標準エラーを分けて取る（`all()` はつなげたもの。日本語も文字化けしない） | ◯ |   |   |   |   |   |   |   |
| OU | OU-1.3 | └ ログも標準出力に入る | ◯ |   |   |   |   |   |   |   |
| OU | OU-1.4 | └ その実行の出力だけを取る（前の実行の出力を含まない） |   | ◯ |   |   |   |   |   |   |
| OU | OU-1.5 | └ パラメータを、サブコマンドの前に Spring Boot のパラメータとして渡す（ログのレベルが効く） |   |   |   | ◯ |   |   |   |   |
| OU | OU-1.6 | └ 設定を加えても、元のインスタンスは変わらない |   |   |   |   |   | ◯ |   |   |
| OU | OU-1.7 | └ 実行のあと、`System.out`・`System.err` を元に戻す |   |   |   |   |   |   | ◯ |   |
| OU | OU-1.8 | └ 構成クラスがなければ `IllegalArgumentException` |   |   |   |   |   |   |   | ◯ |
| OU | OU-1.9 | └ 基底ディレクトリを指定しなければ、起動に失敗して 8 |   |   | ◯ |   |   |   |   |   |

## 2. 列（チェック項目）とJUnitテストの対応表

- C01: `capturesExitCodeAndEachStream`（`echo text=日本語`） — 警告の 4 を返し、標準出力と標準エラーを分けて取る。開始のログも標準出力に入る
- C02: `capturesOnlyThatRun` — 同じ道具で続けて実行しても、2 回目の結果に 1 回目の出力を含まない
- C03: `passesPropertiesBeforeArguments`（基底ディレクトリなし） — 起動に失敗して 8
- C04: `passesPropertiesBeforeArguments`（`property("logging.level.cherry.cli", "warn")`） — パラメータが効き、開始のログが出ない
- C05: `keepsEachInstanceUnchanged`（基底ディレクトリを足した道具） — 実行できる
- C06: `keepsEachInstanceUnchanged`（元の道具） — 基底ディレクトリを持たないままなので、起動に失敗して 8
- C07: `restoresStandardStreams` — 実行の前後で、`System.out`・`System.err` が同じインスタンス
- C08: `requiresApplicationClass` — 構成クラスを指定しないと `IllegalArgumentException`（メッセージ全体）

## 3. 変換メモ・抜け漏れ/要確認事項

- 1 つの `@Test` に入っている独立した検証は、列を分けました。6 メソッドで 8 列です。
- 事例のテスト（事例のビルドの `SampleApplicationTest`）は、この道具を使って書いています。
- このクラスでは ◯ が付かない行：ありません。
- 並行に呼んだときに順に実行すること（`synchronized`）は、確かめていません。【対象外】JUnit の既定では、テストを並行に実行しないためです。
