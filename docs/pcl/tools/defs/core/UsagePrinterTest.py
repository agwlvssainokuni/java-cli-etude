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

"""UsagePrinterTest のマトリクス型 PCL の定義（行・列・前置き・メモ）。generate.py から、tools のディレクトリと出力先を引数にして実行する。"""
import sys; sys.path.insert(0, sys.argv[1]); from pcl import *
rows = rows_of("""
IN-1 出力する使い方
IN-1.1 全体の使い方（`printAll`）
IN-1.2 サブコマンドの使い方（`print`）
IN-2 サブコマンドの説明
IN-2.1 あり
IN-2.2 空
IN-3 引数の定義
IN-3.1 なし（`ArgumentSpec.none()`）
IN-3.2 必須
IN-3.3 任意・省略時の値あり
IN-3.3.1 列挙型（`DRY_RUN`）
IN-3.3.2 10 進数（`1E+3`）
IN-3.3.3 文字コード（`UTF_8`）
IN-3.4 任意・省略時の値なし（`optional()`）
IN-3.5 秘密の値（`sensitive()`）で、省略時の値あり
IN-3.6 制約あり（`min`・`max`・`matches`）
IN-3.7 リスト（省略時の値あり、要素の数の制約あり）
IN-4 サブコマンドの並び
IN-4.1 渡した対応の順（`LinkedHashMap` で、名前の順と同じ）
OU-1 出力
OU-1.1 1 行目に使い方の書式（全体の書式、またはサブコマンド名を入れた書式）
OU-1.2 サブコマンドの一覧を、渡した順に、名前を 20 文字の幅にそろえて説明と出す
OU-1.3 説明が空なら、説明の行を出さない
OU-1.4 引数がなければ「引数: なし」
OU-1.5 引数を定義した順に、`name=<型の名前>` を 24 文字の幅にそろえて出す
OU-1.6 必須は（必須）、省略時の値のない任意は（任意）
OU-1.7 省略時の値を、コマンドラインでの書き方で出す（`dry-run`・`1000`・`UTF-8`）
OU-1.8 出力全体が期待どおり（ほかの行を出さない）
OU-1.9 一覧の最後に、組み込みの `help` の行を出す
OU-1.10 秘密の値の省略時の値は `***` にする（値を出さない）
OU-1.11 制約の説明を、必須・省略時の値のあとに「、」で続けて出す
OU-1.12 リストは、型の名前を `<要素の型の名前,...>`、省略時の値をカンマ区切りで出す
""")
cols = cols_of("""
C01: IN-1.1 IN-2.1 IN-2.2 IN-4.1 OU-1.1 OU-1.2 OU-1.8 OU-1.9
C02: IN-1.2 IN-2.1 IN-3.2 IN-3.3.1 IN-3.3.2 IN-3.3.3 IN-3.4 OU-1.1 OU-1.5 OU-1.6 OU-1.7 OU-1.8
C03: IN-1.2 IN-2.2 IN-3.1 OU-1.1 OU-1.3 OU-1.4 OU-1.8
C04: IN-1.2 IN-2.2 IN-3.5 OU-1.10
C05: IN-1.2 IN-2.2 IN-3.2 IN-3.6 OU-1.11
C06: IN-1.2 IN-2.2 IN-3.7 OU-1.11 OU-1.12
""")
head = """
# マトリクス型 PCL：`UsagePrinterTest`（使い方の出力）

対象：`src/test/java/cherry/cli/core/runner/UsagePrinterTest.java`
仕様：`UsagePrinter`・`ArgumentType#format`・`Argument#formattedDefaultValue` の Javadoc

使い方の出力（`UsagePrinter`）を、出力先に `ByteArrayOutputStream` を渡して単体で確かめます。Spring は起動しません。サブコマンドは、説明と引数の仕様だけを持つ無名クラスです。行は大項目（太字）と詳細項目（└）の階層に分け、◯ は詳細項目にだけ付けます。
"""
tail = """
## 2. 列（チェック項目）とJUnitテストの対応表

- C01: `printsAllSubcommandsInGivenOrder` — `alpha`（説明あり）・`beta`（説明が空）を、渡した順に一覧で出し、最後に組み込みの `help` の行を出す
- C02: `printsArgumentsWithFormattedDefaults` — 必須・省略時の値あり（列挙型・10 進数・文字コード）・省略時の値なしの 5 つの引数を、定義した順に出す。省略時の値は `dry-run`・`1000`・`UTF-8` と書く
- C03: `printsNoArgumentsAndOmitsEmptyDescription` — 説明が空で引数のないサブコマンド
- C04: `masksSensitiveDefaultValue` — 秘密の値の省略時の値は `***` と出し、値（`abc`）を出さない
- C05: `showsConstraints` — `（省略時: 1、1 以上、10 以下）`・`（必須、形 [A-Z]{3}）` のように、制約を続けて出す
- C06: `showsListArgument` — `files=<文字列,...>` を `（省略時: a.txt,b.txt、要素 1 個以上）` と出す

## 3. 変換メモ・抜け漏れ/要確認事項

- 各テストは、出力全体を 1 回の `isEqualTo`（C04〜C06 は該当する行の `contains`）で確かめているので、テストごとに 1 列にしています。行の内容は、期待する出力のどの行が何を確かめているかで分けました。
- 引数の行の期待値は、`%-24s` で幅をそろえて組み立てています（全角文字も 1 文字と数える `String#format` の幅）。
- このクラスでは ◯ が付かない行：ありません。
- 使い方をどの場面で標準エラーに出すか（サブコマンドがない・不明・引数の誤り）と、`SubCommand` でない Bean を一覧に出さず、サブコマンドとして引かないこと（`SubCommandRegistry`）は、【他クラス】`SubCommandResolutionTest` で確かめています。組み込みの `help` が使い方を標準出力に出すことも、【他クラス】`SubCommandResolutionTest` の `helpPrintsUsageToStandardOutput` で確かめています。
"""
emit(sys.argv[2], head, rows, cols, tail, expect_unmarked=[])
