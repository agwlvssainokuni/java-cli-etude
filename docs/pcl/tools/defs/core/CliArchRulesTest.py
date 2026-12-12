# Copyright 2026 agwlvssainokuni
#
# Licensed under the Apache License, Version 2.0 (the "License");
# you may not use this file except in compliance with the License.
# You may obtain a copy of the License at
#
#     http://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software
# distributed under the License is distributed on an "AS IS" BASIS,
# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
# See the License for the specific language governing permissions and
# limitations under the License.

"""CliArchRulesTest のマトリクス型 PCL の定義（行・列・前置き・メモ）。generate.py から、tools のディレクトリと出力先を引数にして実行する。"""
import sys; sys.path.insert(0, sys.argv[1]); from pcl import *
rows = rows_of("""
IN-1 検査するクラス（`ClassFileImporter` で取り込むパッケージ）
IN-1.1 サブコマンドを書くための型（`core`・`core.argument`）だけを使う（`cherry.cli.archprobe.good`）
IN-1.2 実行の仕組みの型を使う（`cherry.cli.archprobe.bad` の `UsesRunner` → `SubCommandNames`）
IN-1.3 設定の型を使う（`cherry.cli.archprobe.bad` の `UsesConfig` → `CliProperties`）
IN-1.4 クラスがない（`cherry.cli.archprobe.none`）
IN-1.5 仕組み自身（`cherry.cli.core` とサブパッケージ）
OU-1 検査の結果（`CliArchRules.NO_INTERNAL_ACCESS`）
OU-1.1 違反がない
OU-1.2 違反がある
OU-1.3 報告の詳細に、違反したクラスと、使った型の名前が出る
OU-1.4 報告に、ルールの説明文が出る
""")
cols = cols_of("""
C01: IN-1.1 OU-1.1
C02: IN-1.2 IN-1.3 OU-1.2 OU-1.3 OU-1.4
C03: IN-1.4 OU-1.1
C04: IN-1.5 OU-1.1
""")
head = """
# マトリクス型 PCL：`CliArchRulesTest`（利用側に配る ArchUnit のルール）

対象：`src/test/java/cherry/cli/core/archunit/CliArchRulesTest.java`
仕様：testFixtures の `CliArchRules` の Javadoc、`README.md` の「アプリケーションの作り方」

仕組みが testFixtures で利用側に配るルール `CliArchRules.NO_INTERNAL_ACCESS`（仕組みの外のクラスは、実行の仕組み `core.runner` と設定 `core.config` に依存しない）を、確認用のクラスに当てて確かめます。確認用のクラスは test のソースセットの `cherry.cli.archprobe` にあり、`ClassFileImporter` でパッケージごとに取り込みます。行は大項目（太字）と詳細項目（└）の階層に分け、◯ は詳細項目にだけ付けます。
"""
tail = """
## 2. 列（チェック項目）とJUnitテストの対応表

- C01: `allowsApiOnly` — サブコマンドを書くための型だけを使うクラスは違反にならない
- C02: `reportsRunnerAndConfigAccess` — 実行の仕組みと設定を使うクラスは違反になり、報告にクラス名・型の名前・ルールの説明文が出る
- C03: `allowsEmptyTarget` — 検査するクラスがなくても失敗しない（`allowEmptyShould(true)`）
- C04: `ignoresCoreItself` — 仕組み自身（`cherry.cli.core` 以下）は検査の対象外で、違反にならない

## 3. 変換メモ・抜け漏れ/要確認事項

- 各テストは、1 回の評価の結果を確かめているので、テストごとに 1 列にしています。C02 は、1 回の評価の結果について、違反の有無・詳細・説明文を確かめています。
- 事例（`examples/cli-sample`）のクラスにこのルールを当てることは、事例のビルドの `ArchitectureTest` で確かめています。作るときに、事例の `Hello` から `SubCommandNames` への参照を一時的に入れ、そのテストが失敗することを確かめました。
- このクラスでは ◯ が付かない行：ありません。
"""
emit(sys.argv[2], head, rows, cols, tail, expect_unmarked=[])
