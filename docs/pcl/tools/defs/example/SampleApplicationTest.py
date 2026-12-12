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

"""SampleApplicationTest のマトリクス型 PCL の定義（行・列・前置き・メモ）。generate.py から、tools のディレクトリと出力先を引数にして実行する。"""
import sys; sys.path.insert(0, sys.argv[1]); from pcl import *
rows = rows_of("""
IN-1 起動の設定
IN-1.1 基底ディレクトリ（一時ディレクトリ）と、機能ID 領域 `count-lines`（`functions/count-lines`）
IN-1.2 実行領域 `count-lines` / `run-1`（`runs/count-lines/run-1`）
IN-1.3 事例の `application.yml`（ログのレベルなど）
IN-2 サブコマンド
IN-2.1 指定しない
IN-2.2 `hello`
IN-2.3 `count-lines`
IN-3 `hello` の引数
IN-3.1 省略（`name=world`・`times=1`）
IN-3.2 `name=CLI`・`times=3`
IN-3.3 `times=0`（制約 `min(1)` に合わない値）
IN-4 `count-lines` の入力ファイル
IN-4.1 機能ID 領域に、3 行のファイル
IN-4.2 機能ID 領域に、空のファイル
IN-4.3 機能ID 領域にファイルがない
IN-4.4 機能ID 領域に、UTF-16BE のファイル（`U+0A0A` と改行）
IN-4.5 実行領域に、2 行のファイル
IN-5 `count-lines` の引数
IN-5.1 `output` を指定
IN-5.2 `encoding=UTF-16BE`
IN-5.3 `encoding` を省略（UTF-8）
IN-5.4 `run-name=run-1`
IN-5.5 `dry-run=true`
OU-1 終了コード
OU-1.1 0（正常）
OU-1.2 4（警告）
OU-1.3 8（異常）
OU-2 標準出力・ログ
OU-2.1 挨拶（`Hello, world!`）を 1 回出す
OU-2.2 挨拶（`Hello, CLI!`）を `times` の回数だけ出す
OU-2.3 挨拶を出さない
OU-2.4 行数を出す
OU-2.5 開始・終了のログ（`application.yml` の `logging.level.cherry.cli: info` による）
OU-2.6 失敗のログ（サブコマンド名）
OU-2.7 `dry-run` のため書かないと出し、開始のログを「サブコマンドを開始します（dry-run）」にする
OU-3 標準エラー
OU-3.1 サブコマンドの一覧（名前と説明）
OU-3.2 `times` の制約の誤りのメッセージと、制約つきの使い方（`（省略時: 1、1 以上）`）
OU-4 ファイル
OU-4.1 `output` に行数を書く（機能ID 領域）
OU-4.2 `output` を UTF-16BE で書く
OU-4.3 `output` に行数を書く（実行領域）
OU-4.4 `output` を書かない
""")
B = "IN-1.1 IN-1.3"
entries = [
    (f"{B} IN-2.1 OU-1.3 OU-3.1", "`listsSampleSubcommands` — サブコマンドを求め、`count-lines`・`hello` を説明つきで一覧に出す"),
    (f"{B} IN-2.2 IN-3.1 OU-1.1 OU-2.1", "`helloGreetsWithDefaults`（出力） — 省略時の値で `Hello, world!` を 1 回出して 0"),
    (f"{B} IN-2.2 IN-3.1 OU-2.5", "`helloGreetsWithDefaults`（ログ） — 開始のログに省略時の値を含む引数、終了のログに `NORMAL(0)`"),
    (f"{B} IN-2.2 IN-3.2 OU-1.1 OU-2.2", "`helloRepeatsGivenTimes` — `Hello, CLI!` を 3 回出して 0"),
    (f"{B} IN-2.2 IN-3.3 OU-1.3 OU-2.3 OU-3.2", "`helloRejectsNonPositiveTimes` — `times=0` は制約に合わない引数の誤りとして、使い方とともに標準エラーに出して 8、挨拶は出さない"),
    (f"{B} IN-2.3 IN-4.1 IN-5.1 IN-5.3 OU-1.1 OU-2.4 OU-4.1", "`countLinesInFunctionSpace`（`file=in.txt`） — 3 と出し、`output` に `3` を書いて 0"),
    (f"{B} IN-2.3 IN-4.2 IN-5.3 OU-1.2 OU-2.4", "`countLinesInFunctionSpace`（`file=empty.txt`） — 0 と出し、警告の 4"),
    (f"{B} IN-2.3 IN-4.3 IN-5.3 OU-1.3 OU-2.6", "`countLinesInFunctionSpace`（`file=missing.txt`） — 失敗のログを出して 8"),
    (f"{B} IN-2.3 IN-4.4 IN-5.1 IN-5.2 OU-1.1 OU-2.4 OU-4.2", "`countLinesWithEncoding`（`encoding=UTF-16BE`） — UTF-16BE で読んで 1 行と数え、`output` も UTF-16BE で書く"),
    (f"{B} IN-2.3 IN-4.4 IN-5.3 OU-1.1 OU-2.4", "`countLinesWithEncoding`（`encoding` を省略） — UTF-8 で読むと `0x0A` のバイトを改行と見て 3 行と数える"),
    (f"{B} IN-1.2 IN-2.3 IN-4.5 IN-5.1 IN-5.4 OU-1.1 OU-4.3", "`countLinesInRunSpace` — 実行領域のファイルを数え、実行領域の `output` に `2` を書いて 0"),
    (f"{B} IN-2.3 IN-4.1 IN-5.1 IN-5.5 OU-1.1 OU-2.4 OU-2.7 OU-4.4", "`countLinesDryRunDoesNotWrite`（`dry-run=true`） — 行数を出し、`output` には書かずに 0"),
]
cols = {f"C{n:02d}": set(m.split()) for n, (m, _) in enumerate(entries, start=1)}
mapping = "\n".join(f"- C{n:02d}: {t}" for n, (_, t) in enumerate(entries, start=1))
head = """
# マトリクス型 PCL：`SampleApplicationTest`（事例のサブコマンドの動き）

対象：`examples/cli-sample/src/test/java/cherry/cli/example/SampleApplicationTest.java`
仕様：事例の `README.md`、`Hello`・`CountLines` の Javadoc

事例のアプリケーション（`SampleApplication`）を、仕組みが配るテストの道具 `CliTester` で実際に起動し、事例のサブコマンド `hello`・`count-lines` の振る舞いと、事例の `application.yml` の設定で動くことを確かめます。仕組みそのもの（引数の検証・終了コード・ファイル領域の設定など）は、仕組みのビルドのテストで確かめています。行は大項目（太字）と詳細項目（└）の階層に分け、◯ は詳細項目にだけ付けます。テストの前提は次のとおりです。

- `cli()` は、一時ディレクトリ（`@TempDir`）を基底ディレクトリにし、機能ID 領域 `count-lines` を `functions/count-lines` に置く設定（IN-1.1）を付けた `CliTester` を返します。
- `CliTester#run` は、その実行の終了コードと標準出力・標準エラーを返します。ログは標準出力に出ます。
"""
tail = """
## 2. 列（チェック項目）とJUnitテストの対応表

@@MAPPING@@

## 3. 変換メモ・抜け漏れ/要確認事項

- 1 つの `@Test` で複数回実行するテストは、実行ごとに列を分けました。`helloGreetsWithDefaults` は、出力とログを別の列にしています。8 メソッドで 12 列です。
- 文字コード（C09・C10）は、`U+0A0A`（UTF-16BE で `0x0A 0x0A`）を使い、読む文字コードで行数が変わることで、`encoding` が入力に効くことを確かめています。
- アサーションの弱い列：
  - C08：失敗のログと終了コードだけで、失敗の理由（ファイルを開けないこと）は確かめていません。
  - C11：終了コードと書いたファイルだけで、標準出力の行数は確かめていません。
- このクラスでは ◯ が付かない行：ありません。
- 引数の誤り（未定義・型・必須）、実行識別名の誤り、領域の外を指すパス、共用領域と許可ルールは、仕組みの振る舞いなので、【他クラス】仕組みのビルドのテスト（`SubCommandResolutionTest`・`FileSpaceIntegrationTest` など。`docs/pcl/README.md`）で確かめています。
"""
tail = tail.replace("@@MAPPING@@", mapping)
emit(sys.argv[2], head, rows, cols, tail, expect_unmarked=[])
