# マトリクス型 PCL：`PackageDependencyArchTest`（パッケージの依存の向き）

対象：`src/test/java/cherry/cli/PackageDependencyArchTest.java`
仕様：`PackageDependencyArchTest`・`cherry.cli.core` とサブパッケージの `package-info` の Javadoc、`README.md` の「パッケージ」

ArchUnit で、仕組みのクラスのパッケージの依存の向きを検査します。サブコマンドを書くための型（`core`・`core.argument`）は、実行の仕組み（`core.runner`）と設定（`core.config`）に依存しません。設定は、仕組みのほかのパッケージに依存しません。パッケージの間に循環を作りません。行は大項目（太字）と詳細項目（└）の階層に分け、◯ は詳細項目にだけ付けます。

## 1. マトリクス型PCL

| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 |
| :--- | :--- | :--- | :---: | :---: | :---: |
| IN | IN-1 | **[取り込み（`ImportOption`）]** |   |   |   |
| IN | IN-1.1 | └ テストのクラスを外す（`DoNotIncludeTests`） | ◯ | ◯ | ◯ |
| IN | IN-2 | **[依存元のパッケージ]** |   |   |   |
| IN | IN-2.1 | └ サブコマンドを書くための型（`cherry.cli.core`。サブパッケージを含まない） | ◯ |   |   |
| IN | IN-2.2 | └ 引数（`cherry.cli.core.argument`） | ◯ |   |   |
| IN | IN-2.3 | └ 設定（`cherry.cli.core.config`） |   | ◯ |   |
| IN | IN-2.4 | └ `cherry.cli` のすべてのサブパッケージ（`cherry.cli.(**)` で切り分ける） |   |   | ◯ |
| IN | IN-3 | **[禁じる依存先]** |   |   |   |
| IN | IN-3.1 | └ 実行の仕組み（`cherry.cli.core.runner`） | ◯ | ◯ |   |
| IN | IN-3.2 | └ 設定（`cherry.cli.core.config`） | ◯ |   |   |
| IN | IN-3.3 | └ サブコマンドを書くための型・引数（`cherry.cli.core`・`cherry.cli.core.argument`） |   | ◯ |   |
| IN | IN-3.4 | └ 循環（パッケージの間で互いに依存する） |   |   | ◯ |
| OU | OU-1 | **[検査の結果]** |   |   |   |
| OU | OU-1.1 | └ 違反がない | ◯ | ◯ | ◯ |
| OU | OU-1.2 | └ 違反を検出する |   |   |   |

## 2. 列（チェック項目）とJUnitテストの対応表

- C01: `apiDoesNotDependOnRunnerOrConfig`（`@ArchTest`） — `core`・`core.argument` は、`core.runner`・`core.config` に依存しない
- C02: `configDoesNotDependOnOtherCliPackages`（`@ArchTest`） — `core.config` は、`core`・`core.argument`・`core.runner` に依存しない
- C03: `noCycles`（`@ArchTest`） — `cherry.cli` のサブパッケージの間に循環がない

## 3. 変換メモ・抜け漏れ/要確認事項

- `@ArchTest` のルールは、取り込んだクラス全体に 1 回だけ当てる検証なので、ルールごとに 1 列にしています。
- ArchUnit はバイトコードの依存を見るので、Javadoc の `{@link}` だけの参照は依存になりません。`core` の Javadoc は、`core.runner` の型を完全修飾名でリンクしています。
- アプリケーション（サブコマンド）が `core.runner`・`core.config` に依存しないことは、利用側に配るルール `CliArchRules.NO_INTERNAL_ACCESS` で検査します。ルールそのものは【他クラス】`CliArchRulesTest` で、事例への適用は事例のビルドの `ArchitectureTest` で確かめています。
- このクラスでは ◯ が付かない行：
  - OU-1.2（違反を検出する）：【対象外】ルールが違反を検出することは ArchUnit の機能で、このクラスでは確かめません。作るときに、`core` から `core.config` への参照と、`core` と `core.config` の相互の参照を一時的に入れ、C01〜C03 が失敗することを確かめました。
