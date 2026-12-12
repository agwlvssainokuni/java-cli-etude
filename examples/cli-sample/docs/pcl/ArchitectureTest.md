# マトリクス型 PCL：`ArchitectureTest`（事例に当てる ArchUnit のルール）

対象：`examples/cli-sample/src/test/java/cherry/cli/example/ArchitectureTest.java`
仕様：基盤の `FileSpaceArchRules`・仕組みの `CliArchRules` の Javadoc、事例の `README.md`

基盤と仕組みが testFixtures で配る ArchUnit のルールを、事例のクラスに当てます。サブコマンドは、ファイル API を直接使わず基盤を通してファイルを扱い、仕組みの内部（実行の仕組み `core.runner` と設定 `core.config`）を使いません。行は大項目（太字）と詳細項目（└）の階層に分け、◯ は詳細項目にだけ付けます。

## 1. マトリクス型PCL

| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 |
| :--- | :--- | :--- | :---: | :---: |
| IN | IN-1 | **[取り込み（`ImportOption`）]** |   |   |
| IN | IN-1.1 | └ テストのクラスを外す（`DoNotIncludeTests`） | ◯ | ◯ |
| IN | IN-2 | **[対象のクラス（`cherry.cli.example` とサブパッケージ）]** |   |   |
| IN | IN-2.1 | └ 起動クラス（`SampleApplication`。`CliLauncher` を使う） | ◯ | ◯ |
| IN | IN-2.2 | └ ファイルを扱うサブコマンド（`CountLines`。`FileSpaceManager` を通す） | ◯ | ◯ |
| IN | IN-2.3 | └ ファイルを扱わないサブコマンド（`Hello`） | ◯ | ◯ |
| IN | IN-3 | **[ルール]** |   |   |
| IN | IN-3.1 | └ 基盤が配る `FileSpaceArchRules.NO_DIRECT_FILE_ACCESS` | ◯ |   |
| IN | IN-3.2 | └ 仕組みが配る `CliArchRules.NO_INTERNAL_ACCESS` |   | ◯ |
| OU | OU-1 | **[検査の結果]** |   |   |
| OU | OU-1.1 | └ 違反がない | ◯ | ◯ |
| OU | OU-1.2 | └ 違反を検出する |   |   |

## 2. 列（チェック項目）とJUnitテストの対応表

- C01: `noDirectFileAccess`（`@ArchTest`） — 事例のクラスに、ファイル API を直接使うものがない
- C02: `noInternalAccess`（`@ArchTest`） — 事例のクラスは、仕組みの `core.runner`・`core.config` に依存しない

## 3. 変換メモ・抜け漏れ/要確認事項

- `@ArchTest` のルールは、取り込んだクラス全体に 1 回だけ当てる検証なので、ルールごとに 1 列にしています。
- このクラスでは ◯ が付かない行：
  - OU-1.2（違反を検出する）：【他クラス】ルールが違反を検出することは、基盤の `FileSpaceArchRulesTest` と、仕組みの `CliArchRulesTest` で確かめています。作るときに、事例の `Hello` から `SubCommandNames` への参照を一時的に入れ、C02 が失敗することを確かめました。
