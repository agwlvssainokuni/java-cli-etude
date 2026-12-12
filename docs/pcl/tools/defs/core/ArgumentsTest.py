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


"""ArgumentsTest のマトリクス型 PCL の定義（行・列・前置き・メモ）。generate.py から、tools のディレクトリと出力先を引数にして実行する。"""
import sys; sys.path.insert(0, sys.argv[1]); import pcl; from pcl import *
pcl.ALLOW_NO_IN.update({'C07'})
rows = rows_of("""
IN-1 引数の仕様の組み立て方
IN-1.1 `builder().add(Argument)`（`Argument` の定数を加える）
IN-1.2 ビルダーの型名のメソッド（`string`・`integer` など）
IN-2 引数の定義
IN-2.1 任意・省略時の値なし（`Argument.optional` または `optional()`）
IN-3 値の型（`ArgumentType`）
IN-3.1 `STRING`
IN-3.2 `enumOf`（列挙型）
IN-4 コマンドラインの引数（`parse` に渡す `name=value`）
IN-4.1 省略
IN-5 値の取り出し方
IN-5.1 型名のゲッター（`getString`・`findString` など）
IN-5.2 取り出しの誤り
IN-5.2.1 仕様にない `Argument`
IN-5.2.2 名前が同じで型の違う `Argument`
IN-5.2.3 定義と違う型で取り出す
IN-5.2.4 仕様にない名前
IN-5.2.5 値のない引数を `get`
OU-1 取り出しの誤り
OU-1.1 `IllegalArgumentException` になる
OU-1.2 `IllegalStateException` になる（値がない）
OU-1.3 メッセージ：定義の型の名前
OU-1.4 メッセージ：仕様にない名前
OU-1.5 メッセージ：値がない（引数名）
OU-2 仕様の内容
OU-2.1 `enumOf` は同じ列挙型に同じインスタンスを返す
""")
cols = cols_of("""
C01: IN-1.1 IN-5.2.1 OU-1.1
C02: IN-1.1 IN-5.2.2 OU-1.1
C03: IN-1.1 IN-2.1 IN-4.1 IN-5.2.5 OU-1.2
C04: IN-1.2 IN-5.2.3 OU-1.1 OU-1.3
C05: IN-1.2 IN-5.2.4 OU-1.1 OU-1.4
C06: IN-1.2 IN-3.2 IN-5.2.3 OU-1.1
C07: IN-3.2 OU-2.1
C08: IN-1.2 IN-2.1 IN-3.1 IN-4.1 IN-5.1 IN-5.2.5 OU-1.2 OU-1.5
""")
head = """
# マトリクス型 PCL：`ArgumentsTest`（解析した値の取り出し）

対象：`src/test/java/cherry/cli/core/argument/ArgumentsTest.java`
仕様：`cherry.cli.core.argument` の `ArgumentSpec`・`ArgumentSpecBuilder`・`Argument`・`ArgumentType`・`Arguments` の Javadoc、[仕様書](../specification.md) の 5 章

解析した値の取り出し（`Arguments`）の誤りを確かめます：仕様にない定義・名前、定義と違う型、値のない引数の `get`。行は大項目（太字）と詳細項目（└）の階層に分け、◯ は詳細項目にだけ付けます。テストの前提は次のとおりです。

- 多くのテストは、標準の仕様（`TestArguments.standardSpec()`）を使います：`file`（`STRING`・必須）、`output`（`STRING`・任意・値なし）、`encoding`（`CHARSET`・任意・`UTF-8`）、`limit`（`INTEGER`・任意・値なし）、`date`（`DATE`・任意・値なし）、`force`（`BOOLEAN`・任意・`false`）、`mode`（`enumOf(Mode)`・任意・`FULL`。`Mode` は `FULL`・`DRY_RUN`）
- 型名のゲッターのテストは、テストの中で仕様を組み立てます。
"""
tail = """
## 2. 列（チェック項目）とJUnitテストの対応表

- C01: `rejectsUndeclaredLookup`（`find(other)`） — 仕様にない定義で取り出す
- C02: `rejectsUndeclaredLookup`（`find(sameNameOtherType)`） — 名前が同じで型の違う定義で取り出す
- C03: `rejectsUndeclaredLookup`（`get(OUTPUT)`） — 値のない引数を `get` で取り出す
- C04: `rejectsTypeMismatchAndUnknownNameInGetters`（`getInteger("file")`） — 文字列の引数を整数として取り出せない
- C05: `rejectsTypeMismatchAndUnknownNameInGetters`（`getString("nothing")`） — 仕様にない名前
- C06: `rejectsTypeMismatchAndUnknownNameInGetters`（`getEnum("limit", Mode.class)`） — 整数の引数を列挙型として取り出せない
- C07: `rejectsTypeMismatchAndUnknownNameInGetters`（`enumOf` の同一性） — 同じ列挙型に同じインスタンスを返す
- C08: `typeNamedGetterWithoutValueFails`（`getString("output")`） — 値のない引数を型名のゲッターの `get` で取り出すと、引数名つきの `IllegalStateException`

## 3. 変換メモ・抜け漏れ/要確認事項

- 1 つの `@Test` に入っている独立した検証は、列を分けました。パラメータ化テストは、メソッドごとに 1 列にまとめ、確かめる値は対応表に書いています。3 メソッドで 8 列です。
- 正しい取り出し（定数・名前と型・型名のゲッター）は、【他クラス】`ArgumentParserTest`・`ArgumentSpecBuilderTest`・`ArgumentTypeTest` で、値を確かめるときに通っています。
- アサーションの弱い列：
  - C06：例外の型だけを確かめ、メッセージを確かめていません。
- このクラスでは ◯ が付かない行：ありません。
"""
emit(sys.argv[2], head, rows, cols, tail, expect_unmarked=[])
