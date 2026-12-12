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


"""SensitiveArgumentTest のマトリクス型 PCL の定義（行・列・前置き・メモ）。generate.py から、tools のディレクトリと出力先を引数にして実行する。"""
import sys; sys.path.insert(0, sys.argv[1]); from pcl import *
rows = rows_of("""
IN-1 引数の仕様の組み立て方
IN-1.1 ビルダーの型名のメソッド（`string`・`integer` など）
IN-2 引数の定義
IN-2.1 必須
IN-2.2 任意・省略時の値あり
IN-2.3 任意・省略時の値なし（`Argument.optional` または `optional()`）
IN-2.4 定義の誤り
IN-2.4.1 引数を加える前に `sensitive()`
IN-2.5 秘密の値（`sensitive()`）
IN-3 値の型（`ArgumentType`）
IN-3.1 `STRING`
IN-3.2 `INTEGER`
IN-4 コマンドラインの引数（`parse` に渡す `name=value`）
IN-4.1 正しい値を指定
IN-4.2 省略
IN-4.3 型に変換できない値
IN-5 値の取り出し方
IN-5.1 型名のゲッター（`getString`・`findString` など）
IN-5.2 `asMap()`
OU-1 解析した値
OU-1.1 指定した値を型に変換して返す
OU-1.2 省略時の値を返す
OU-1.3 `asMap()` は秘密の値を `***` にする（取り出す値は、指定した値・省略時の値のまま）
OU-2 解析の誤り
OU-2.1 `ArgumentException` になる
OU-2.2 メッセージ：秘密の値は、値を出さない
OU-3 定義の誤り
OU-3.1 `IllegalStateException` になる（`optional()` の誤り）
OU-3.2 メッセージ：`sensitive()` の前に引数がない
OU-4 仕様の内容
OU-4.1 必須・任意が定義どおり（`optional()` で任意になる）
OU-4.2 `sensitive()` と `optional()` は、どちらの順で付けても両方が効く
""")
cols = cols_of("""
C01: IN-1.1 IN-2.1 IN-2.2 IN-2.5 IN-3.1 IN-4.1 IN-4.2 IN-5.1 IN-5.2 OU-1.1 OU-1.2 OU-1.3
C02: IN-1.1 IN-2.1 IN-2.5 IN-3.2 IN-4.3 OU-2.1 OU-2.2
C03: IN-1.1 IN-2.3 IN-2.5 OU-4.1 OU-4.2
C04: IN-2.4.1 OU-3.1 OU-3.2
""")
head = """
# マトリクス型 PCL：`SensitiveArgumentTest`（秘密の値）

対象：`src/test/java/cherry/cli/core/argument/SensitiveArgumentTest.java`
仕様：`cherry.cli.core.argument` の `ArgumentSpec`・`ArgumentSpecBuilder`・`Argument`・`ArgumentType`・`Arguments` の Javadoc、[仕様書](../specification.md) の 5 章

秘密の値（`sensitive()`）を確かめます：記録（`asMap()`）と解析の誤りのメッセージに値を出さず、取り出す値はそのままであること。行は大項目（太字）と詳細項目（└）の階層に分け、◯ は詳細項目にだけ付けます。テストの前提は次のとおりです。

- 各テストは、テストの中で仕様を組み立てます。
"""
tail = """
## 2. 列（チェック項目）とJUnitテストの対応表

- C01: `masksSensitiveValuesInAsMap` — 秘密の `token`（指定）と `pin`（省略時の値）は `asMap()` で `***` になり、`getString` は元の値を返す
- C02: `hidesSensitiveValueInParseError`（`pin=secret-1`） — 解析の誤りのメッセージに、秘密の値を出さない（メッセージ全体）
- C03: `combinesSensitiveWithOptionalInEitherOrder` — `sensitive().optional()` と `optional().sensitive()` のどちらでも、秘密で任意になる
- C04: `rejectsSensitiveBeforeAnyArgument` — 引数を加える前に `sensitive()` は呼べない（メッセージ全体）

## 3. 変換メモ・抜け漏れ/要確認事項

- 1 つの `@Test` に入っている独立した検証は、列を分けました。パラメータ化テストは、メソッドごとに 1 列にまとめ、確かめる値は対応表に書いています。4 メソッドで 4 列です。
- 使い方の省略時の値に出さないことは【他クラス】`UsagePrinterTest` の `masksSensitiveDefaultValue` で、開始のログに出さないことは【他クラス】`SubCommandExecutionTest` の `masksSensitiveArgumentsInLogs` で確かめています。
- このクラスでは ◯ が付かない行：ありません。
"""
emit(sys.argv[2], head, rows, cols, tail, expect_unmarked=[])
