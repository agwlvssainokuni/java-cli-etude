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


"""ReservedArgumentTest のマトリクス型 PCL の定義（行・列・前置き・メモ）。generate.py から、tools のディレクトリと出力先を引数にして実行する。"""
import sys; sys.path.insert(0, sys.argv[1]); from pcl import *
rows = rows_of("""
IN-1 引数の仕様の組み立て方
IN-1.1 ビルダーの型名のメソッド（`string`・`integer` など）
IN-2 引数の定義
IN-2.1 必須
IN-2.2 定義の誤り
IN-2.2.1 同じ名前を 2 回（`add`・`runName`）
IN-2.2.2 予約した名前 `run-name` を `runName` 以外で定義
IN-2.2.3 予約した名前 `dry-run` を `dryRun` 以外で定義
IN-3 値の型（`ArgumentType`）
IN-3.1 実行識別名（`runName` の型）
IN-4 コマンドラインの引数（`parse` に渡す `name=value`）
IN-4.1 正しい値を指定
IN-4.2 値が空（`file=`・`run-name=`）
IN-4.3 大文字と小文字が違う（`force=TRUE`）
IN-4.4 省略
IN-4.5 型に変換できない値
IN-4.6 仕様にない名前
IN-5 値の取り出し方
IN-5.1 `runName()`
IN-6 実行識別名（`run-name`）の宣言
IN-6.1 必須で宣言（`runName(...)`）
IN-6.2 任意で宣言（`runName(...).optional()`）
IN-6.3 宣言しない
IN-7 試しに動かす指定（`dry-run`）の宣言
IN-7.1 宣言する（`dryRun(...)`）
IN-7.2 宣言しない
OU-1 解析した値
OU-1.1 指定した値を型に変換して返す
OU-1.2 空を返す
OU-1.3 `dryRun()` が指定（`true`・`false`）を返す。宣言していないか省略した場合は `false`
OU-2 解析の誤り
OU-2.1 `ArgumentException` になる
OU-2.2 メッセージ：未定義の引数（引数名）
OU-2.3 メッセージ：必須の引数がない（引数名）
OU-2.4 メッセージ：型として解釈できない（引数名・型の名前・値）
OU-3 定義の誤り
OU-3.1 `IllegalArgumentException` になる
OU-3.2 メッセージ：重複
OU-3.3 メッセージ：予約した名前
OU-4 仕様の内容
OU-4.1 `acceptsRunName()` が宣言の有無を返す
""")
cols = cols_of("""
C01: IN-1.1 IN-3.1 IN-4.1 IN-5.1 IN-6.1 OU-1.1 OU-4.1
C02: IN-1.1 IN-3.1 IN-4.4 IN-6.1 OU-2.3
C03: IN-1.1 IN-3.1 IN-4.5 IN-6.1 OU-2.4
C04: IN-1.1 IN-3.1 IN-4.2 IN-4.5 IN-6.1 OU-2.1
C05: IN-3.1 IN-4.4 IN-5.1 IN-6.2 OU-1.2
C06: IN-1.1 IN-5.1 IN-6.3 OU-1.2 OU-4.1
C07: IN-1.1 IN-4.6 IN-6.3 OU-2.2
C08: IN-1.1 IN-2.2.2 OU-3.1 OU-3.3
C09: IN-2.2.1 IN-6.1 OU-3.1 OU-3.2
C10: IN-1.1 IN-2.1 IN-4.4 IN-7.1 OU-1.3
C11: IN-1.1 IN-2.1 IN-4.1 IN-4.3 IN-7.1 OU-1.3
C12: IN-1.1 IN-2.1 IN-4.5 IN-7.1 OU-2.1 OU-2.4
C13: IN-1.1 IN-2.1 IN-7.2 OU-1.3
C14: IN-1.1 IN-2.1 IN-4.6 IN-7.2 OU-2.1 OU-2.2
C15: IN-1.1 IN-2.2.3 OU-3.1 OU-3.3
C16: IN-2.2.1 IN-7.1 OU-3.1 OU-3.2
""")
head = """
# マトリクス型 PCL：`ReservedArgumentTest`（予約した引数）

対象：`src/test/java/cherry/cli/core/argument/ReservedArgumentTest.java`
仕様：`cherry.cli.core.argument` の `ArgumentSpec`・`ArgumentSpecBuilder`・`Argument`・`ArgumentType`・`Arguments` の Javadoc、[仕様書](../specification.md) の 5 章

予約した引数（`run-name`・`dry-run`）を確かめます：宣言したサブコマンドだけが受け取ること、値の検査、予約した名前の扱い。行は大項目（太字）と詳細項目（└）の階層に分け、◯ は詳細項目にだけ付けます。テストの前提は次のとおりです。

- 各テストは、テストの中で仕様を組み立てます。
"""
tail = """
## 2. 列（チェック項目）とJUnitテストの対応表

- C01: `acceptsRunName`（必須・`run-name=run-1`） — 宣言を報告し、値を取り出せる
- C02: `acceptsRunName`（必須・省略） — 必須の引数がない
- C03: `acceptsRunName`（必須・`run-name=a/b`） — `/` を含む値は実行識別名として解釈できない
- C04: `acceptsRunName`（必須・`run-name=`） — 空の値は解析の誤り
- C05: `acceptsRunName`（任意・省略） — 実行識別名は空
- C06: `acceptsRunName`（宣言なし） — 宣言なしを報告し、実行識別名は空
- C07: `acceptsRunName`（宣言なし・`run-name=run-1`） — 未定義の引数
- C08: `reservesRunName`（`string("run-name", ...)`） — 予約した名前は定義できない
- C09: `reservesRunName`（`runName` を 2 回） — 重複
- C10: `acceptsDryRun`（省略） — `dryRun()` は `false` で、`asMap()` に `dry-run=false`
- C11: `acceptsDryRun`（`dry-run=true`・`dry-run=FALSE`） — 指定どおりの真偽値（大文字と小文字を区別しない）
- C12: `acceptsDryRun`（`dry-run=yes`） — 真偽値でない値は解析の誤り（メッセージ全体）
- C13: `acceptsDryRun`（宣言なし・省略） — `dryRun()` は `false`
- C14: `acceptsDryRun`（宣言なし・`dry-run=true`） — 未定義の引数（メッセージ全体）
- C15: `reservesDryRun`（`bool("dry-run", ...)`） — 予約した名前は `dryRun(...)` 以外では定義できない
- C16: `reservesDryRun`（`dryRun` を 2 回） — 重複（メッセージ全体）

## 3. 変換メモ・抜け漏れ/要確認事項

- 1 つの `@Test` に入っている独立した検証は、列を分けました。パラメータ化テストは、メソッドごとに 1 列にまとめ、確かめる値は対応表に書いています。4 メソッドで 16 列です。
- 実行識別名を基盤の `ExecutionContext.RUN_NAME` に束縛することは【他クラス】`SubCommandExecutionTest` の `returnsWarningAndBindsFunctionIdAndRunName` で、`dry-run` の開始のログとサブコマンドが受け取ることは【他クラス】`SubCommandExecutionTest` の `dryRunIsPassedToSubcommandAndLogged` で確かめています。
- アサーションの弱い列：
  - C02・C03・C07：メッセージだけで、例外の型（`ArgumentException`）を確かめていません（OU-2.1 に ◯ がありません）。メッセージの文言で `ArgumentSpec#parse` の誤りと判断できるので、組み合わせとしては足ります。
  - C04：例外の型だけを確かめ、メッセージを確かめていません。
  - C09：重複のメッセージは「重複」を含むことだけを確かめ、引数名を確かめていません。
- このクラスでは ◯ が付かない行：ありません。
"""
emit(sys.argv[2], head, rows, cols, tail, expect_unmarked=[])
