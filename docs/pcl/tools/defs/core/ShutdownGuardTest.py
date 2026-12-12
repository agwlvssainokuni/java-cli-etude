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

"""ShutdownGuardTest のマトリクス型 PCL の定義（行・列・前置き・メモ）。generate.py から、tools のディレクトリと出力先を引数にして実行する。"""
import sys; sys.path.insert(0, sys.argv[1]); from pcl import *
rows = rows_of("""
IN-1 中断を受け取ったときの状態
IN-1.1 サブコマンドが先に終わっていた（`WARNING`）
IN-1.2 サブコマンドが実行中で、中断の要求で割り込まれたら終わる
IN-1.3 サブコマンドが実行中で、終わらない
IN-1.4 サブコマンドが実行中で終わらず、待っている途中でフックのスレッドが割り込まれる
IN-2 待つ時間の上限
IN-2.1 10 秒
IN-2.2 200 ミリ秒
IN-2.3 60 秒
IN-3 フックの登録
IN-3.1 登録して、中断の要求なしに外す
IN-3.2 登録して、中断の要求のあとに外す
OU-1 JVM を止める（差し替えた処理に渡る終了コード）
OU-1.1 先に終わっていた終了状態の終了コード（4）
OU-1.2 8
OU-2 中断の要求
OU-2.1 要求しない
OU-2.2 要求する
OU-3 ログ
OU-3.1 中断を受け取ったことと、待つ時間の上限（`PT10S`）を記録する
OU-3.2 中断を受け取ったことを記録しない
OU-3.3 打ち切ったことを記録しない
OU-3.4 上限の時間を過ぎたら、打ち切ったことを記録する（上限の時間は待つ）
OU-4 フックの登録
OU-4.1 外れる（もう一度外そうとすると `false`）
OU-4.2 外れない（登録されたまま）
OU-5 フックのスレッド
OU-5.1 割り込まれて待つのをやめたら、割り込みの印を立て直す
""")
cols = cols_of("""
C01: IN-1.1 IN-2.1 OU-1.1 OU-2.1 OU-3.2
C02: IN-1.2 IN-2.1 OU-1.2 OU-2.2 OU-3.1 OU-3.3
C03: IN-1.3 IN-2.2 OU-1.2 OU-3.4
C04: IN-3.1 OU-4.1
C05: IN-3.2 OU-4.2
C06: IN-1.4 IN-2.3 OU-1.2 OU-2.2 OU-5.1
""")
head = """
# マトリクス型 PCL：`ShutdownGuardTest`（中断のフックの判断）

対象：`src/test/java/cherry/cli/core/runner/ShutdownGuardTest.java`
仕様：`ShutdownGuard` の Javadoc、[仕様書](../specification.md) の 7 章

中断（Ctrl+C・SIGTERM）を受け取ったときのフック（`ShutdownGuard`）の判断を、同じ JVM の中で確かめます。JVM を止める処理（本番は `Runtime#halt`）を、渡された終了コードを記録する処理に差し替えて、フックの本体（`onShutdown`）を直接呼びます。ログは `OutputCaptureExtension` で取ります。行は大項目（太字）と詳細項目（└）の階層に分け、◯ は詳細項目にだけ付けます。
"""
tail = """
## 2. 列（チェック項目）とJUnitテストの対応表

- C01: `haltsWithStatusWhenFinishedBeforeShutdown` — 先に `WARNING` で終わっていたら、待たずに 4 で止め、中断を要求せず、中断を受け取ったとも記録しない
- C02: `waitsForSubcommandAndHaltsWithError` — 実行中なら中断を要求して割り込み、サブコマンドが終わるのを待ってから 8 で止める（サブコマンドが `NORMAL` で終わっても 8）
- C03: `abandonsAfterGracePeriod` — 終わらなければ上限の 200 ミリ秒を待ってから、打ち切ったと記録して 8 で止める
- C04: `installsAndUninstallsHook` — 登録したフックは、中断の要求がなければ外れる
- C05: `keepsHookWhenCancellationRequested` — 中断を要求されていれば外さない（シャットダウンの最中なので、フックが JVM を止める）
- C06: `haltsWithErrorWhenInterruptedWhileWaiting` — 上限の 60 秒を待つ途中でフックのスレッドが割り込まれても、待つのをやめて 8 で止め、割り込みの印を立て直す

## 3. 変換メモ・抜け漏れ/要確認事項

- 各テストは 1 回の判断を確かめているので、テストごとに 1 列にしています。6 メソッドで 6 列です。
- 実際のシグナル（SIGTERM）を受けたときの動き（サブコマンドへの割り込みと、ログ・終了コード）は、【他クラス】`ShutdownTest`（別の JVM）で確かめています。中断の要求とサブコマンドの終わりの順序そのものは、【他クラス】`CancellationTest` で確かめています。
- 外す直前にシャットダウンが始まった場合（`removeShutdownHook` が `IllegalStateException`）の列はありません。【対象外】起こる時刻を作れないためです。
- このクラスでは ◯ が付かない行：ありません。
"""
emit(sys.argv[2], head, rows, cols, tail, expect_unmarked=[])
