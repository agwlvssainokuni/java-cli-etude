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

"""SubCommandNamesTest のマトリクス型 PCL の定義（行・列・前置き・メモ）。generate.py から、tools のディレクトリと出力先を引数にして実行する。"""
import sys; sys.path.insert(0, sys.argv[1]); from pcl import *
rows = rows_of("""
IN-1 変換の向き
IN-1.1 サブコマンド名 → Bean 名（`toBeanName`）
IN-1.2 Bean 名 → サブコマンド名（`toSubcommand`）
IN-2 サブコマンド名（`toBeanName` の入力）
IN-2.1 kebab-case
IN-2.1.1 1 語（`hello`）
IN-2.1.2 2 語（`count-lines`）
IN-2.1.3 数字を含む語（`export-v2`・`x1`）
IN-2.1.4 1 文字の語が続く（`a-b-c`）
IN-2.2 kebab-case でない
IN-2.2.1 空文字
IN-2.2.2 大文字で始まる（`Hello`）
IN-2.2.3 2 語目が大文字で始まる（`count-Lines`）
IN-2.2.4 アンダースコアを含む（`count_lines`）
IN-2.2.5 ハイフンが続く（`count--lines`）
IN-2.2.6 ハイフンで始まる（`-count`）
IN-2.2.7 ハイフンで終わる（`count-`）
IN-2.2.8 数字で始まる（`1st`）
IN-3 Bean 名（`toSubcommand` の入力）
IN-3.1 PascalCase
IN-3.1.1 変換を往復できる（`Hello`・`CountLines`・`ExportV2`・`X1`）
IN-3.1.2 大文字 1 文字の語が続く（`ABC`）
IN-3.2 PascalCase でない
IN-3.2.1 すべて小文字（`hello`）
IN-3.2.2 小文字で始まる camelCase（`subCommandRunner`。Spring の既定の Bean 名）
IN-3.2.3 アンダースコアを含む（`Count_Lines`）
IN-3.2.4 空文字
OU-1 `toBeanName` の結果
OU-1.1 各語の先頭を大文字にしてつなげた Bean 名を返す
OU-1.2 空を返す（変換できない）
OU-2 `toSubcommand` の結果
OU-2.1 元のサブコマンド名を返す（往復で一致する）
OU-2.2 空を返す（変換できない）
""")
cols = cols_of("""
C01: IN-1.1 IN-1.2 IN-2.1.1 IN-2.1.2 IN-2.1.3 IN-2.1.4 IN-3.1.1 IN-3.1.2 OU-1.1 OU-2.1
C02: IN-1.1 IN-2.2.1 IN-2.2.2 IN-2.2.3 IN-2.2.4 IN-2.2.5 IN-2.2.6 IN-2.2.7 IN-2.2.8 OU-1.2
C03: IN-1.2 IN-3.2.1 IN-3.2.2 IN-3.2.3 IN-3.2.4 OU-2.2
""")

head = """
# マトリクス型 PCL：`SubCommandNamesTest`（サブコマンド名と Bean 名の変換）

対象：`src/test/java/cherry/cli/core/runner/SubCommandNamesTest.java`
仕様：`SubCommandNames` の Javadoc、`SubCommand` の Javadoc（Bean 名）、`README.md` の「サブコマンドの作り方」

サブコマンド名（kebab-case）を Bean 名（PascalCase）に変換する `toBeanName` と、使い方の一覧の表示のために Bean 名をサブコマンド名に戻す `toSubcommand` を確かめます。kebab-case は「英小文字で始まり、英小文字と数字の語をハイフン 1 つでつないだもの」、PascalCase は「英大文字で始まる語の連なり」です。`toSubcommand` は、戻したサブコマンド名を `toBeanName` で変換し直して元の Bean 名と一致するものだけを返します。行は大項目（太字）と詳細項目（└）の階層に分け、◯ は詳細項目にだけ付けます。
"""
tail = """
## 2. 列（チェック項目）とJUnitテストの対応表

- C01: `convertsBothWays`（`hello,Hello`・`count-lines,CountLines`・`export-v2,ExportV2`・`a-b-c,ABC`・`x1,X1`） — 1 語・2 語・数字を含む語・1 文字の語が続くサブコマンド名を変換し、往復で戻る（`a-b-c` は大文字が続く Bean 名 `ABC` から戻る）
- C02: `rejectsNonKebabCase`（`""`・`Hello`・`count_lines`・`count--lines`・`-count`・`count-`・`1st`・`count-Lines`） — 空、大文字で始まる・アンダースコアを含む・ハイフンが続く・ハイフンで始まる・終わる・数字で始まる・2 語目が大文字で始まる名前は変換できない
- C03: `rejectsNonPascalCase`（`hello`・`subCommandRunner`・`Count_Lines`・`""`） — すべて小文字、camelCase（Spring の既定の Bean 名）、アンダースコアを含む、空の Bean 名は戻せない

## 3. 変換メモ・抜け漏れ/要確認事項

- パラメータ化テストは、メソッドごとに 1 列にまとめ、確かめる値は対応表に書いています（すべての値で同じ条件と結果を確かめるため）。3 メソッドで 3 列です。`convertsBothWays` の 1 つの値で確かめる 2 方向（`toBeanName` と `toSubcommand`）は、同じ値の往復なので同じ列です。
- 階層ごとに見た偏り：
  - [サブコマンド名]：kebab-case でない形を 8 種類確かめています。英小文字・数字・ハイフン以外の文字（`.`・空白・全角文字など）を含む名前は、値がありません（正規表現の文字クラスで拒否されるので、アンダースコアの値で代表させています）。
  - [Bean 名]：PascalCase でない形を 4 種類確かめています。数字で始まる Bean 名（`1St` など）の値はありません。
- このクラスでは ◯ が付かない行：ありません。
- サブコマンドの解決（Bean 名で `SubCommand` の Bean を取る、`SubCommand` でない Bean を除く、使い方の一覧に出す、予約した `help` を除く）は、【他クラス】`SubCommandResolutionTest` の `returnsErrorWithUsage`・`helpIsReservedForBuiltIn` で確かめています。
"""
emit(sys.argv[2], head, rows, cols, tail, expect_unmarked=[])
