# マトリクス型 PCL：`FileAccessArchTest`（ファイル API の直接の使用の禁止）

対象：`src/test/java/cherry/cli/FileAccessArchTest.java`
仕様：`README.md` の「サブコマンドの作り方」（ファイルは `FileSpaceManager` を通して扱う）、`SubCommand` の Javadoc

基盤が配る ArchUnit のルール `FileSpaceArchRules.NO_DIRECT_FILE_ACCESS`（基盤の外でファイル API を直接使わない）を、この CLI の本体のクラスに当てます。例外として外すクラスはありません。基底ディレクトリは作らず、存在することを求めるので、`Files` を直接使うクラスがないためです。行は大項目（太字）と詳細項目（└）の階層に分け、◯ は詳細項目にだけ付けます。

## 1. マトリクス型PCL

| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 |
| :--- | :--- | :--- | :---: |
| IN | IN-1 | **[取り込み（`ImportOption`）]** |   |
| IN | IN-1.1 | └ テストのクラスを外す（`DoNotIncludeTests`） | ◯ |
| IN | IN-1.2 | └ 本体のクラスを外す |   |
| IN | IN-2 | **[対象のクラス（`cherry.cli` とサブパッケージ）]** |   |
| IN | IN-2.1 | └ 起動クラス（`CliApplication`） | ◯ |
| IN | IN-2.2 | └ 仕組み（`cherry.cli.core` とサブパッケージ） |   |
| IN | IN-2.2.1 | 　└ 基盤の設定を組み立てる（`core.config` の `FileSpacesConfiguration`。`Path#of` を使う） | ◯ |
| IN | IN-2.2.2 | 　└ 窓口を開いて閉じる（`core.runner` の `SubCommandRunner`） | ◯ |
| IN | IN-2.2.3 | 　└ そのほか（`core` のサブコマンドを書くための型、`core.argument` の引数、`core.runner` の台帳・使い方の出力・文脈・名前の変換） | ◯ |
| IN | IN-2.3 | └ サブコマンド（`cherry.cli.command`） |   |
| IN | IN-2.3.1 | 　└ ファイルを扱う（`CountLines`。`FileSpaceManager` を通す） | ◯ |
| IN | IN-2.3.2 | 　└ ファイルを扱わない（`Hello`） | ◯ |
| IN | IN-3 | **[ルール]** |   |
| IN | IN-3.1 | └ 基盤が配る `FileSpaceArchRules.NO_DIRECT_FILE_ACCESS` | ◯ |
| OU | OU-1 | **[検査の結果]** |   |
| OU | OU-1.1 | └ 違反がない（ファイル API を直接使うクラスがない） | ◯ |
| OU | OU-1.2 | └ 違反を検出する |   |

## 2. 列（チェック項目）とJUnitテストの対応表

- C01: `noDirectFileAccess`（`@ArchTest`） — `cherry.cli` とサブパッケージの本体のクラスに、ファイル API を直接使うものがない

## 3. 変換メモ・抜け漏れ/要確認事項

- `@ArchTest` のルールは、取り込んだクラス全体に 1 回だけ当てる検証なので、1 列にしています。対象のクラスは、ルールが何を検査しているかを読めるように行に分けました。
- ルールが禁じるのは、ファイル API の型（`Files`・`File`・`FileInputStream`・`FileChannel`・`FileSystems` など）への依存と、`Path#toFile`・`Path#toRealPath` の呼び出しです。`FileSpacesConfiguration` が基底ディレクトリのパスを `Path#of` で作ることと、`CountLines` が `FileSpaceManager#newInputStream` の結果を `InputStreamReader`・`BufferedReader` で読むことは、違反になりません。
- このクラスでは ◯ が付かない行：
  - IN-1.2（本体のクラスを外す）：【対象外】例外として外すクラスがありません。基盤の Spring Boot サンプルの `BaseDirectoryInitializer` のように、起動時に基底ディレクトリを作るクラスを足すときは、そのクラスだけを外す `ImportOption` が要ります。
  - OU-1.2（違反を検出する）：【他クラス】ルールがファイル API の直接の使用を検出することは、基盤の `FileSpaceArchRulesTest` で確かめています（`vendor/java-file-space-manager/docs/pcl/FileSpaceArchRulesTest.md`）。このクラスは、この CLI に違反がないことだけを確かめます。
