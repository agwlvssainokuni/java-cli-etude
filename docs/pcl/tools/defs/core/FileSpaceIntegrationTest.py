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


"""FileSpaceIntegrationTest のマトリクス型 PCL の定義（行・列・前置き・メモ）。generate.py から、tools のディレクトリと出力先を引数にして実行する。"""
import sys; sys.path.insert(0, sys.argv[1]); from pcl import *
rows = rows_of("""
IN-1 起動の設定（Spring Boot のパラメータ）
IN-1.1 基底ディレクトリ：存在するディレクトリ（一時ディレクトリ）
IN-1.2 機能ID 領域 `count-lines` を設定
IN-1.3 機能ID 領域 `share`・`other` を設定
IN-1.4 実行領域 `count-lines` / `run-1` を設定
IN-1.5 共用領域 `exchange` を設定
IN-1.5.1 使ってよい機能ID に `share` を含む
IN-1.5.2 使ってよい機能ID に `share` を含まない（`other` だけ）
IN-1.5.3 使ってよい機能ID を書かない（`function-ids` なし）
IN-1.6 許可ルール（`share` → `other`）
IN-1.6.1 `copy` を許可
IN-1.6.2 `move` だけを許可
IN-1.6.3 なし
IN-1.7 一時領域のサブパスを設定（`temp-space=work/tmp`）
IN-2 サブコマンド名
IN-2.1 該当する `SubCommand` の Bean がある
IN-3 実行するサブコマンド
IN-3.1 `count-lines`（テスト用。事例と同じ形。ファイルを扱う。`run-name` を任意で受け取る。`dry-run` を宣言する）
IN-3.2 `share`（テスト用。共用領域 `exchange` に書き、`other` の領域へ copy する）
IN-3.3 `temp`（テスト用。一時領域にファイルを書く。`fail=true` なら書いたあとで例外を投げる）
IN-4 サブコマンドの引数
IN-4.1 仕様どおり
IN-5 実行識別名（`run-name`）
IN-5.1 受け取るサブコマンドに、正しい値を指定
IN-5.2 受け取るサブコマンドで省略
IN-6 ファイルの状態（`count-lines`）
IN-6.1 機能ID 領域に、行のある入力ファイルがある
IN-6.2 機能ID 領域に、空の入力ファイルがある
IN-6.3 見る領域に入力ファイルがない
IN-6.4 入力ファイルのパスが領域の外を指す（`../outside.txt`）
IN-6.5 実行領域に、行のある入力ファイルがある
IN-6.6 実行識別名の実行領域が設定にない（`run-2`）
IN-6.7 `output` を指定
IN-6.8 入力ファイルが UTF-16BE（`U+0A0A` と改行）
IN-6.9 `encoding=UTF-16BE` を指定
IN-7 起動するアプリケーション（`CliLauncher.run` に渡す構成クラス）
IN-7.1 構成クラスの配列（`TestApplication`・`ProbeCommands`。`run(Class<?>[], ...)`）
OU-1 終了コード
OU-1.1 0（正常）
OU-1.2 4（警告）
OU-1.3 8（異常）
OU-2 標準出力・ログ
OU-2.1 失敗の理由がログに出る（例外のメッセージ・クラス名）
OU-2.2 起動の失敗の理由が出る（ファイル領域が設定されていない・基底ディレクトリがない）
OU-2.3 `count-lines` が行数を出力する
OU-2.4 開始のログを出さない
OU-3 ファイル
OU-3.1 `output` に行数を書く（機能ID 領域）
OU-3.2 `output` に行数を書く（実行領域）
OU-3.3 共用領域にファイルを書く
OU-3.4 他の機能ID 領域へ copy する
OU-3.5 copy しない（送信先にファイルがない）
OU-3.6 共用領域に書かない
OU-3.7 実行中は一時領域に書ける
OU-3.8 終了後に一時領域が残らない（窓口が閉じられる）
OU-3.9 `output` を指定した文字コードで書く
OU-3.10 設定したサブパスの下に一時領域を作る（既定の `temp` には作らない）
""")
cols = cols_of("""
C01: IN-1.1 IN-1.2 IN-2.1 IN-3.3 IN-4.1 IN-7.1 OU-1.1 OU-3.7 OU-3.8
C02: IN-1.1 IN-1.2 IN-2.1 IN-3.3 IN-4.1 IN-7.1 OU-1.3 OU-2.1 OU-3.7 OU-3.8
C03: IN-1.1 IN-1.2 IN-1.7 IN-2.1 IN-3.3 IN-4.1 IN-7.1 OU-1.1 OU-3.7 OU-3.8 OU-3.10
C04: IN-1.1 IN-1.2 IN-1.4 IN-2.1 IN-3.1 IN-4.1 IN-5.1 IN-6.5 IN-6.7 IN-7.1 OU-1.1 OU-3.2
C05: IN-1.1 IN-1.2 IN-1.4 IN-2.1 IN-3.1 IN-4.1 IN-5.2 IN-6.3 IN-7.1 OU-1.3 OU-2.1
C06: IN-1.1 IN-1.2 IN-1.4 IN-2.1 IN-3.1 IN-4.1 IN-5.1 IN-6.6 IN-7.1 OU-1.3 OU-2.1
C07: IN-1.1 IN-1.2 IN-2.1 IN-3.1 IN-4.1 IN-5.2 IN-6.1 IN-6.7 IN-7.1 OU-1.1 OU-2.3 OU-3.1
C08: IN-1.1 IN-1.2 IN-2.1 IN-3.1 IN-4.1 IN-5.2 IN-6.2 IN-7.1 OU-1.2
C09: IN-1.1 IN-1.2 IN-2.1 IN-3.1 IN-4.1 IN-5.2 IN-6.3 IN-7.1 OU-1.3 OU-2.1
C10: IN-1.1 IN-1.2 IN-2.1 IN-3.1 IN-4.1 IN-5.2 IN-6.4 IN-7.1 OU-1.3 OU-2.1
C11: IN-1.1 IN-1.2 IN-2.1 IN-3.1 IN-4.1 IN-5.2 IN-6.7 IN-6.8 IN-6.9 IN-7.1 OU-1.1 OU-2.3 OU-3.9
C12: IN-1.1 IN-1.2 IN-2.1 IN-3.1 IN-4.1 IN-5.2 IN-6.8 IN-7.1 OU-1.1 OU-2.3
C13: IN-1.1 IN-1.2 IN-1.3 IN-1.5.1 IN-1.6.1 IN-2.1 IN-3.2 IN-7.1 OU-1.1 OU-3.3 OU-3.4
C14: IN-1.1 IN-1.2 IN-1.3 IN-1.5.1 IN-1.6.3 IN-2.1 IN-3.2 IN-7.1 OU-1.3 OU-2.1 OU-3.3 OU-3.5
C15: IN-1.1 IN-1.2 IN-1.3 IN-1.5.1 IN-1.6.2 IN-2.1 IN-3.2 IN-7.1 OU-1.3 OU-2.1 OU-3.5
C16: IN-1.1 IN-1.2 IN-1.3 IN-1.5.3 IN-2.1 IN-3.2 IN-7.1 OU-1.3 OU-2.2 OU-2.4 OU-3.6
C17: IN-1.1 IN-1.2 IN-1.3 IN-1.5.2 IN-1.6.3 IN-2.1 IN-3.2 IN-7.1 OU-1.3 OU-2.1 OU-3.6
""")
head = """
# マトリクス型 PCL：`FileSpaceIntegrationTest`（ファイル領域）

対象：`src/test/java/cherry/cli/FileSpaceIntegrationTest.java`
仕様：`README.md` の「使い方」「サブコマンドの作り方」「設定（`cli.*`）」、[仕様書](../specification.md) の 4・6〜8 章

ファイル領域の設定と、ファイル操作の窓口を確かめます：窓口の開閉と一時領域、機能ID 領域・実行領域・共用領域と許可ルールの設定が基盤に渡ること。行は大項目（太字）と詳細項目（└）の階層に分け、◯ は詳細項目にだけ付けます。テストの前提は次のとおりです。

- 実行には、`CliTestSupport` の道具（仕組みが配る `CliTester`）を使います。`cli()` は、一時ディレクトリ（`@TempDir`）を基底ディレクトリにし、機能ID 領域 `count-lines` を `functions/count-lines` に置いた道具です。`cliWithoutFileSpace()` は設定を付けません。`capture(...)` は、その実行の終了コードと標準出力・標準エラーを返します（ログは標準出力）。
- アプリケーションの代わりに、自動構成だけを有効にした `TestApplication` と、テスト用のサブコマンドの構成クラス `ProbeCommands` を使います。`hello`・`count-lines` は、事例のサブコマンドと同じ形のテスト用の実装です（仕組みのテストが事例に依存しないため）。
- `temp` は、一時領域にファイルを書き、書けたことを記録します（`fail=true` なら、そのあとで例外を投げます。`observedTempRoot` を設定すると、実行中にそのディレクトリの中身の数も記録します）。`share` は、共用領域 `exchange` に `a.txt` を書き、それを機能ID `other` の領域へ copy します。
- 共用領域と許可ルールのテストは、`sharedSpaceConfig(...)` で機能ID 領域 `share`・`other` と共用領域 `exchange` を置き、使ってよい機能ID と許可ルールを変えて実行します。
"""
tail = """
## 2. 列（チェック項目）とJUnitテストの対応表

- C01: `closesFileSpaceManagerAfterSubcommand`（`temp`） — 一時領域に書けて、正常に終わったあと一時領域が残らない
- C02: `closesFileSpaceManagerAfterSubcommand`（`temp fail=true`） — 例外で終わっても一時領域が残らない
- C03: `usesTempSpaceSubPathFromConfiguration`（`temp`） — 実行中は `work/tmp` の下に一時領域が 1 つあり、終了後は残らない。`temp` は作らない
- C04: `countsLinesInRunSpace`（`run-name=run-1`） — 実行領域のファイルを数え、実行領域に書く
- C05: `countsLinesInRunSpace`（`run-name` を省略） — 機能ID 領域を見るので、入力ファイルを開けず 8
- C06: `countsLinesInRunSpace`（`run-name=run-2`） — 設定にない実行領域として 8
- C07: `countsLinesInFileSpace`（`file=in.txt output=out/result.txt`） — 行数を出力し、機能ID 領域に書く
- C08: `countsLinesInFileSpace`（`file=empty.txt`） — 0 行は警告の 4
- C09: `countsLinesInFileSpace`（`file=missing.txt`） — 入力ファイルを開けず 8
- C10: `countsLinesInFileSpace`（`file=../outside.txt`） — 領域の外を指すパスは 8
- C11: `countsLinesWithEncoding`（`encoding=UTF-16BE`） — UTF-16BE で読んで 1 行と数え、`output` も UTF-16BE で書く
- C12: `countsLinesWithEncoding`（`encoding` を省略） — 既定の UTF-8 で読むと、`0x0A` のバイトを改行と見て 3 行と数える
- C13: `usesSharedSpaceAndTransferRuleFromConfiguration` — 設定から読んだ共用領域に書き、許可ルールで他の機能ID 領域へ copy する
- C14: `rejectsCopyWithoutMatchingTransferRule`（許可ルールなし） — 共用領域には書けるが、copy は許可ルールがなく 8
- C15: `rejectsCopyWithoutMatchingTransferRule`（`move` だけを許可） — `copy` は許可されておらず 8
- C16: `failsToStartWhenSharedSpaceFunctionIdsOmitted` — 使ってよい機能ID を書かないと、基盤の設定の検査（使ってよい機能ID が空）で起動に失敗して 8。サブコマンドは開始しない
- C17: `rejectsSharedSpaceNotAllowedForFunctionId` — 使ってよい機能ID にない共用領域は使えず 8

## 3. 変換メモ・抜け漏れ/要確認事項

- 1 つの `@Test` で複数回実行するテストは、実行ごとに列を分けました。9 メソッドで 17 列です。
- 窓口を閉じることは、一時領域のルートの中に、払い出された一時領域が残っていないことで確かめています。実行中に一時領域へ書けたことも確かめているので、「一時領域を作らなかったので残っていない」という見落としはありません。
- 文字コード（`countsLinesWithEncoding`）は、`U+0A0A`（UTF-16BE で `0x0A 0x0A`）を使い、読む文字コードで行数が変わることで、`encoding` が入力に効くことを確かめています。
- 階層ごとに見た偏り：共用領域・許可ルールの設定は、`share` から `other` への `copy` と、使ってよい機能ID の有無だけを確かめています。許可ルールで `copy`・`move` の両方を許可する列、`move` を実行する列、共用領域を複数置く列はありません。
- 共用領域・許可ルールの判定そのもの（どの組み合わせを許すか）と、一時領域の払い出しと削除の仕組みは、基盤のテスト（`vendor/java-file-space-manager/docs/pcl/` の `SharedSpaceTransferTest`・`TransferPolicyTest`・`TempSpaceLifecycleTest` など）で確かめています。この CLI では、設定が基盤に正しく渡ることと、Runner が窓口を閉じることを確かめます。
- アサーションの弱い列：
  - C05・C09：失敗の理由は「ファイルを開けません」で確かめています。入力ファイルがないこと（`NoSuchFileException`）までは確かめていません。
  - C08：終了コードだけで、標準出力の行数（0）は確かめていません。
- このクラスでは ◯ が付かない行：ありません。
"""
emit(sys.argv[2], head, rows, cols, tail, expect_unmarked=[])
