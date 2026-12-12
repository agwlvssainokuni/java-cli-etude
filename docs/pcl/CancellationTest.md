# マトリクス型 PCL：`CancellationTest`（中断の要求と終わりの順序）

対象：`src/test/java/cherry/cli/core/runner/CancellationTest.java`
仕様：`Cancellation`・`SubCommandRunner` の Javadoc、[仕様書](../specification.md) の 7 章

中断のフック（シャットダウンフック）と、サブコマンドを実行するスレッドの間の取り決め（`Cancellation`）を、同じ JVM の中で確かめます。中断の要求とサブコマンドの終わりのどちらが先かを、1 つの鍵で決めます。行は大項目（太字）と詳細項目（└）の階層に分け、◯ は詳細項目にだけ付けます。

## 1. マトリクス型PCL

| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[順序]** |   |   |   |   |
| IN | IN-1.1 | └ サブコマンドが終わる前に、中断を要求する | ◯ | ◯ |   |   |
| IN | IN-1.2 | └ サブコマンドが終わったあとに、中断を要求する |   |   | ◯ |   |
| IN | IN-1.3 | └ まだ終わっておらず、要求もない |   |   |   | ◯ |
| IN | IN-2 | **[待ち方]** |   |   |   |   |
| IN | IN-2.1 | └ 終わるのを、上限の時間まで待つ |   | ◯ |   | ◯ |
| OU | OU-1 | **[中断の要求]** |   |   |   |   |
| OU | OU-1.1 | └ 要求する（`request()` が `true`、`isRequested()` が `true`） | ◯ |   |   |   |
| OU | OU-1.2 | └ 実行するスレッドに割り込む | ◯ |   |   |   |
| OU | OU-1.3 | └ 要求しない（`request()` が `false`、`isRequested()` が `false`）。割り込まない |   |   | ◯ |   |
| OU | OU-2 | **[終わりの知らせ]** |   |   |   |   |
| OU | OU-2.1 | └ 終わるのを待つ側が、時間内に知らせを受ける（`awaitFinish` が `true`） |   | ◯ |   |   |
| OU | OU-2.2 | └ 終了状態を取り出せる（`status()`） |   | ◯ | ◯ |   |
| OU | OU-2.3 | └ 終わっていなければ、上限の時間で待つのをやめる（`awaitFinish` が `false`）。終了状態はない |   |   |   | ◯ |

## 2. 列（チェック項目）とJUnitテストの対応表

- C01: `requestBeforeFinishInterruptsWorker`（要求） — 眠っているスレッドに要求すると、要求が記録され、そのスレッドに割り込む
- C02: `requestBeforeFinishInterruptsWorker`（終わり） — そのあと終わると、待つ側が知らせを受け、終了状態 `ERROR` を取り出せる
- C03: `finishBeforeRequestKeepsStatusAndDoesNotInterrupt` — 先に `WARNING` で終わっていたら要求せず、割り込まず、終了状態は `WARNING` のまま
- C04: `awaitFinishTimesOutWhileRunning` — 終わっていなければ 50 ミリ秒で待つのをやめ、要求も終了状態もない

## 3. 変換メモ・抜け漏れ/要確認事項

- 1 つの `@Test` に入っている独立した検証は、列を分けました。3 メソッドで 4 列です。
- 実際のシグナル（SIGTERM）を受けたときの動き（ログ・終了コード・打ち切り）は、【他クラス】`ShutdownTest` で確かめています。`ShutdownTest` は別の JVM で動くので、カバレッジには出ません。このクラスは、その中心の取り決めを、カバレッジの取れる形で確かめます。
- 作るときに、「先に終わっていたら要求しない」の判定を一時的に外し、C03 が失敗することを確かめました。
- このクラスでは ◯ が付かない行：ありません。
