# マトリクス型 PCL：`CliArchRulesTest`（利用側に配る ArchUnit のルール）

対象：`src/test/java/cherry/cli/core/archunit/CliArchRulesTest.java`
仕様：testFixtures の `CliArchRules` の Javadoc、`README.md` の「アプリケーションの作り方」

仕組みが testFixtures で利用側に配るルール `CliArchRules.NO_INTERNAL_ACCESS`（仕組みの外のクラスは、実行の仕組み `core.runner` と設定 `core.config` に依存しない）を、確認用のクラスに当てて確かめます。確認用のクラスは test のソースセットの `cherry.cli.archprobe` にあり、`ClassFileImporter` でパッケージごとに取り込みます。行は大項目（太字）と詳細項目（└）の階層に分け、◯ は詳細項目にだけ付けます。

## 1. マトリクス型PCL

| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[検査するクラス（`ClassFileImporter` で取り込むパッケージ）]** |   |   |   |   |
| IN | IN-1.1 | └ サブコマンドを書くための型（`core`・`core.argument`）だけを使う（`cherry.cli.archprobe.good`） | ◯ |   |   |   |
| IN | IN-1.2 | └ 実行の仕組みの型を使う（`cherry.cli.archprobe.bad` の `UsesRunner` → `SubCommandNames`） |   | ◯ |   |   |
| IN | IN-1.3 | └ 設定の型を使う（`cherry.cli.archprobe.bad` の `UsesConfig` → `CliProperties`） |   | ◯ |   |   |
| IN | IN-1.4 | └ クラスがない（`cherry.cli.archprobe.none`） |   |   | ◯ |   |
| IN | IN-1.5 | └ 仕組み自身（`cherry.cli.core` とサブパッケージ） |   |   |   | ◯ |
| OU | OU-1 | **[検査の結果（`CliArchRules.NO_INTERNAL_ACCESS`）]** |   |   |   |   |
| OU | OU-1.1 | └ 違反がない | ◯ |   | ◯ | ◯ |
| OU | OU-1.2 | └ 違反がある |   | ◯ |   |   |
| OU | OU-1.3 | └ 報告の詳細に、違反したクラスと、使った型の名前が出る |   | ◯ |   |   |
| OU | OU-1.4 | └ 報告に、ルールの説明文が出る |   | ◯ |   |   |

## 2. 列（チェック項目）とJUnitテストの対応表

- C01: `allowsApiOnly` — サブコマンドを書くための型だけを使うクラスは違反にならない
- C02: `reportsRunnerAndConfigAccess` — 実行の仕組みと設定を使うクラスは違反になり、報告にクラス名・型の名前・ルールの説明文が出る
- C03: `allowsEmptyTarget` — 検査するクラスがなくても失敗しない（`allowEmptyShould(true)`）
- C04: `ignoresCoreItself` — 仕組み自身（`cherry.cli.core` 以下）は検査の対象外で、違反にならない

## 3. 変換メモ・抜け漏れ/要確認事項

- 各テストは、1 回の評価の結果を確かめているので、テストごとに 1 列にしています。C02 は、1 回の評価の結果について、違反の有無・詳細・説明文を確かめています。
- 事例（`examples/cli-sample`）のクラスにこのルールを当てることは、事例のビルドの `ArchitectureTest` で確かめています。作るときに、事例の `Hello` から `SubCommandNames` への参照を一時的に入れ、そのテストが失敗することを確かめました。
- このクラスでは ◯ が付かない行：ありません。
