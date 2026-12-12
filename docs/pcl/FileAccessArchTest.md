# マトリクス型 PCL：`FileAccessArchTest`（ファイル API の直接の使用の禁止）

対象：`src/test/java/cherry/cli/FileAccessArchTest.java`
仕様：`README.md` の「サブコマンドの作り方」（ファイルは `FileSpaceManager` を通して扱う）、`SubCommand` の Javadoc

基盤が配る ArchUnit のルール `FileSpaceArchRules.NO_DIRECT_FILE_ACCESS`（基盤の外でファイル API を直接使わない）を、CLI の仕組みのクラスに当てます。例外として外すクラスはありません。基底ディレクトリは作らず、存在することを求めるので、`Files` を直接使うクラスがないためです。行は大項目（太字）と詳細項目（└）の階層に分け、◯ は詳細項目にだけ付けます。

## 1. マトリクス型PCL

| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 |
| :--- | :--- | :--- | :---: |
| IN | IN-1 | **[取り込み（`ImportOption`）]** |   |
| IN | IN-1.1 | └ テストのクラスを外す（`DoNotIncludeTests`） | ◯ |
| IN | IN-1.2 | └ 本体のクラスを外す |   |
| IN | IN-2 | **[対象のクラス（仕組みのビルドの `cherry.cli` とサブパッケージ）]** |   |
| IN | IN-2.1 | └ 起動（`core` の `CliLauncher`） | ◯ |
| IN | IN-2.2 | └ 基盤の設定を組み立てる（`core.config` の `FileSpacesConfiguration`。`Path#of` を使う） | ◯ |
| IN | IN-2.3 | └ 窓口を開いて閉じる（`core.runner` の `SubCommandRunner`） | ◯ |
| IN | IN-2.4 | └ そのほか（`core` のサブコマンドを書くための型、`core.argument` の引数、`core.runner` の台帳・使い方の出力・文脈・名前の変換・自動構成） | ◯ |
| IN | IN-2.5 | └ 利用側に配るもの（testFixtures の `core.archunit.CliArchRules`・`core.testing.CliTester`） | ◯ |
| IN | IN-3 | **[ルール]** |   |
| IN | IN-3.1 | └ 基盤が配る `FileSpaceArchRules.NO_DIRECT_FILE_ACCESS` | ◯ |
| OU | OU-1 | **[検査の結果]** |   |
| OU | OU-1.1 | └ 違反がない（ファイル API を直接使うクラスがない） | ◯ |
| OU | OU-1.2 | └ 違反を検出する |   |

## 2. 列（チェック項目）とJUnitテストの対応表

- C01: `noDirectFileAccess`（`@ArchTest`） — 仕組みのビルドの `cherry.cli` とサブパッケージのクラスに、ファイル API を直接使うものがない

## 3. 変換メモ・抜け漏れ/要確認事項

- `@ArchTest` のルールは、取り込んだクラス全体に 1 回だけ当てる検証なので、1 列にしています。対象のクラスは、ルールが何を検査しているかを読めるように行に分けました。
- `DoNotIncludeTests` が外すのは test のクラスだけで、testFixtures のクラス（`CliArchRules`・`CliTester`・`CliResult`）は対象に入ります（IN-2.5）。
- ルールが禁じるのは、ファイル API の型（`Files`・`File`・`FileInputStream`・`FileChannel`・`FileSystems` など）への依存と、`Path#toFile`・`Path#toRealPath` の呼び出しです。`FileSpacesConfiguration` が基底ディレクトリのパスを `Path#of` で作ることは、違反になりません。
- 事例のサブコマンド（`examples/cli-sample`）には、事例のビルドの `ArchitectureTest` が同じルールを当てています。
- このクラスでは ◯ が付かない行：
  - IN-1.2（本体のクラスを外す）：【対象外】例外として外すクラスがありません。
  - OU-1.2（違反を検出する）：【他クラス】ルールがファイル API の直接の使用を検出することは、基盤の `FileSpaceArchRulesTest` で確かめています（`vendor/java-file-space-manager/docs/pcl/FileSpaceArchRulesTest.md`）。このクラスは、仕組みに違反がないことだけを確かめます。
