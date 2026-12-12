# マトリクス型 PCL：`ShutdownTest`（中断の扱い）

対象：`src/test/java/cherry/cli/ShutdownTest.java`
仕様：`SubCommandRunner`・`CommandContext#isCancelled()`・`CliLauncher` の Javadoc、`README.md` の「使い方」「設定（`cli.*`）」

実行中に中断（Ctrl+C・SIGTERM）を受け取ったときの動きを、別の JVM で CLI（`ShutdownProbeApplication`）を起動し、実際にシグナルを送って確かめます。シャットダウンフックと終了コード（`Runtime#halt`）は、同じ JVM の中では確かめられないためです。行は大項目（太字）と詳細項目（└）の階層に分け、◯ は詳細項目にだけ付けます。テストの前提は次のとおりです。

- 別の JVM は、テストと同じ Java とクラスパスで起動し、標準出力と標準エラーをまとめて読みます。「待機を始めます」が出たら、`ProcessHandle#destroy()` で SIGTERM を送ります（`Process#destroy()` は、送ったあとに出力の流れを閉じてしまうので使いません）。
- Windows では `ProcessHandle#destroy()` がシャットダウンフックを動かさない（強制終了になる）ので、このクラスは動かしません（`@DisabledOnOs`）。

## 1. マトリクス型PCL

| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[起動（別の JVM。`ShutdownProbeApplication`）]** |   |   |   |   |
| IN | IN-1.1 | └ 基底ディレクトリ（一時ディレクトリ） | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ 待つ時間の上限 `cli.shutdown.grace-period` を指定しない（既定の 10 秒） | ◯ | ◯ |   |   |
| IN | IN-1.3 | └ 待つ時間の上限を短くする（`1s`） |   |   |   | ◯ |
| IN | IN-1.4 | └ 待つ時間の上限を長くする（`60s`） |   |   | ◯ |   |
| IN | IN-2 | **[サブコマンド]** |   |   |   |   |
| IN | IN-2.1 | └ `wait-cancel`（中断を要求されるまで待ち、要求されたら後始末をして正常の終了状態で戻る） | ◯ |   |   |   |
| IN | IN-2.2 | └ `ignore-cancel`（中断を無視して待ち続ける） |   |   |   | ◯ |
| IN | IN-2.3 | └ `throw-error`（`Error` を投げる） |   |   | ◯ |   |
| IN | IN-2.4 | └ `throw-on-cancel`（割り込まれたら `InterruptedException` をそのまま投げる） |   | ◯ |   |   |
| IN | IN-3 | **[シグナル]** |   |   |   |   |
| IN | IN-3.1 | └ サブコマンドの実行中に SIGTERM を送る | ◯ | ◯ |   | ◯ |
| IN | IN-3.2 | └ 送らない |   |   | ◯ |   |
| OU | OU-1 | **[終了]** |   |   |   |   |
| OU | OU-1.1 | └ 終了コード 8 | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1.2 | └ 上限の時間より早く終わる（中断の扱いが残らない） |   |   | ◯ |   |
| OU | OU-2 | **[出力・ログ]** |   |   |   |   |
| OU | OU-2.1 | └ 中断を受け取ったことと、待つ時間の上限を記録する | ◯ | ◯ |   |   |
| OU | OU-2.2 | └ サブコマンドに割り込み（`InterruptedException`）と中断の要求（`isCancelled()`）が届く | ◯ |   |   |   |
| OU | OU-2.3 | └ 「サブコマンドが中断されました」と記録し、終了のログは `ERROR(8)`（戻した終了状態にかかわらない） | ◯ | ◯ |   |   |
| OU | OU-2.4 | └ 上限の時間を過ぎたら、打ち切ったことを記録し、終了のログは出さない |   |   |   | ◯ |
| OU | OU-2.5 | └ 中断を受け取ったことを記録しない |   |   | ◯ |   |
| OU | OU-2.6 | └ 中断のあとの例外を、中断の例外（WARN。スタックトレース付き）として記録し、失敗のログ（ERROR）は出さない |   | ◯ |   |   |

## 2. 列（チェック項目）とJUnitテストの対応表

- C01: `waitsForSubcommandAndExitsWithError`（`wait-cancel`） — 中断を受け取ったと記録し、サブコマンドに割り込みと中断の要求が届き、サブコマンドが戻ったら「中断されました」と記録して `ERROR(8)` で終わる
- C02: `logsExceptionThrownByInterruptedSubcommand`（`throw-on-cancel`） — 割り込みで `InterruptedException` を投げて終わっても、中断の例外として WARN で記録し、「中断されました」と `ERROR(8)` の終了のログを出す。失敗のログは出さない
- C03: `leavesNoShutdownHookAfterError`（`throw-error`、上限 `60s`） — `Error` で抜けても中断の扱いを外すので、上限の時間を待たずに 8 で終わる（20 秒以内）
- C04: `abandonsSubcommandAfterGracePeriod`（`ignore-cancel`、上限 `1s`） — 上限の時間を過ぎたら、打ち切ったと記録して 8 で終わる。終了のログは出ない

## 3. 変換メモ・抜け漏れ/要確認事項

- 各テストは 1 回の起動を確かめているので、テストごとに 1 列にしています。4 メソッドで 4 列です。
- C03 は、`Error` で起動に失敗すると Spring Boot がログを片付けるので、残った中断の扱いのログでは確かめられません。そのため、上限の時間（60 秒）より十分早く（20 秒以内）終わることで確かめています。作るときに、中断の扱いを外す処理を `Error` のときに飛ばすように一時的に変え、C03 が失敗することを確かめました。
- 中断の要求より先にサブコマンドが終わっていた場合（その終了状態で終わる）の列はありません。【対象外】シグナルを送る時刻を、サブコマンドの終わりの直後に合わせられないためです。
- このクラスでは ◯ が付かない行：ありません。
