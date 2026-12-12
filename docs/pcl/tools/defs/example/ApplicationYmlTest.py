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

"""ApplicationYmlTest のマトリクス型 PCL の定義（行・列・前置き・メモ）。generate.py から、tools のディレクトリと出力先を引数にして実行する。"""
import sys; sys.path.insert(0, sys.argv[1]); from pcl import *
rows = rows_of("""
IN-1 読み込む設定
IN-1.1 本体の `application.yml`（クラスパス）を `YamlPropertySourceLoader` で読む
IN-2 確かめる項目
IN-2.1 `cli.file-space.base-directory`
IN-2.2 `logging.level.cherry.cli`
IN-2.3 `logging.level.root`
IN-2.4 `spring.main.banner-mode`
IN-2.5 `spring.main.web-application-type`
IN-2.6 `spring.main.log-startup-info`
OU-1 値
OU-1.1 `clidata`
OU-1.2 `info`
OU-1.3 `warn`
OU-1.4 文字列の `off`（YAML の真偽値の `false` ではない）
OU-1.5 `none`
OU-1.6 `false`
""")
cols = cols_of("""
C01: IN-1.1 IN-2.1 OU-1.1
C02: IN-1.1 IN-2.2 OU-1.2
C03: IN-1.1 IN-2.3 OU-1.3
C04: IN-1.1 IN-2.4 OU-1.4
C05: IN-1.1 IN-2.5 OU-1.5
C06: IN-1.1 IN-2.6 OU-1.6
""")
head = """
# マトリクス型 PCL：`ApplicationYmlTest`（`application.yml` の既定値）

対象：`examples/cli-sample/src/test/java/cherry/cli/example/ApplicationYmlTest.java`
仕様：`examples/cli-sample/src/main/resources/application.yml`、事例の `README.md`

事例の `application.yml` を読み、CLI として動くための既定値が書かれていることを確かめます。設定ファイルを編集し損なったとき（キーの字下げのずれ、値の消失、YAML の型の読み違い）に気づくためのテストです。行は大項目（太字）と詳細項目（└）の階層に分け、◯ は詳細項目にだけ付けます。
"""
tail = """
## 2. 列（チェック項目）とJUnitテストの対応表

- C01: `defaultsBaseDirectoryToClidata` — 基底ディレクトリの既定値は作業ディレクトリの `clidata`
- C02: `logsCliAtInfoAndOthersAtWarn`（`cherry.cli`） — CLI の開始・終了のログを出す
- C03: `logsCliAtInfoAndOthersAtWarn`（`root`） — ほかのログは警告から
- C04: `runsQuietlyWithoutWeb`（`banner-mode`） — バナーを出さない（引用符で文字列にした `off`）
- C05: `runsQuietlyWithoutWeb`（`web-application-type`） — Web として起動しない
- C06: `runsQuietlyWithoutWeb`（`log-startup-info`） — 起動時の情報のログを出さない

## 3. 変換メモ・抜け漏れ/要確認事項

- 1 つの `@Test` で確かめている独立した項目を、列に分けました。3 メソッドで 6 列です。
- このクラスが確かめるのは、ファイルに書かれた値だけです。値が実際に効いていること（開始・終了のログが出ること）は、【他クラス】`SampleApplicationTest` の `helloGreetsWithDefaults` で確かめています。
- C04：引用符のない `off` は、YAML 1.1 の真偽値として `false` に読まれます。Spring Boot は `false` を `OFF` に読み替えるので動きは同じですが、値の型を意図どおりにするため、文字列で書くことを確かめています。
- このクラスでは ◯ が付かない行：ありません。
"""
emit(sys.argv[2], head, rows, cols, tail, expect_unmarked=[])
