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

"""CliLauncherTest のマトリクス型 PCL の定義（行・列・前置き・メモ）。generate.py から、tools のディレクトリと出力先を引数にして実行する。"""
import sys; sys.path.insert(0, sys.argv[1]); from pcl import *
rows = rows_of("""
IN-1 起動の設定（Spring Boot のパラメータ）
IN-1.1 基底ディレクトリ：存在するディレクトリ（一時ディレクトリ）
IN-1.2 基底ディレクトリ：空文字
IN-1.3 基底ディレクトリ：空白
IN-1.4 基底ディレクトリ：存在しない
IN-1.5 機能ID 領域 `count-lines` を設定
IN-1.6 機能ID 領域 `share`・`other` を設定
IN-1.7 実行領域 `count-lines` / `run-1` を設定
IN-1.8 共用領域 `exchange` を設定
IN-1.8.1 使ってよい機能ID に `share` を含む
IN-1.8.2 使ってよい機能ID に `share` を含まない（`other` だけ）
IN-1.8.3 使ってよい機能ID を書かない（`function-ids` なし）
IN-1.9 許可ルール（`share` → `other`）
IN-1.9.1 `copy` を許可
IN-1.9.2 `move` だけを許可
IN-1.9.3 なし
IN-1.10 ほかのパラメータ（`--logging...`・`--spring.main...`）をサブコマンドの前と引数の間に置く
IN-1.11 一時領域のサブパスを設定（`temp-space=work/tmp`）
IN-1.12 ファイル領域の設定がない（`cli.file-space.*` を指定しない）
IN-1.13 基底ディレクトリだけを指定しない（機能ID 領域の設定はある）
IN-1.14 許可ルールの操作名の誤り（`actions[0]=copyy`）
IN-1.15 実行領域のサブパスの書き忘れ（`function-id`・`run-name` だけ）
IN-2 サブコマンド名
IN-2.1 指定しない
IN-2.2 該当する `SubCommand` の Bean がある
IN-2.3 該当する Bean がない（`no-such`）
IN-2.4 kebab-case でない（`Hello`）
IN-2.5 Bean はあるが `SubCommand` でない（`not-command`）
IN-2.6 Bean 名が PascalCase でない `SubCommand`（`badName`）に当たりそうな名前（`bad-name`・`badName`・`badname`）
IN-2.7 組み込みの `help`
IN-3 実行するサブコマンド
IN-3.1 `hello`（テスト用。事例と同じ形。`name`・`times` を受け取る。ファイルを扱わない）
IN-3.2 `count-lines`（テスト用。事例と同じ形。ファイルを扱う。`run-name` を任意で受け取る。`dry-run` を宣言する）
IN-3.3 `warn`（テスト用。警告を返す。`run-name` を任意で受け取る）
IN-3.4 `fail-hard`（テスト用。例外を投げる。引数の仕様は既定（引数なし））
IN-3.5 `share`（テスト用。共用領域 `exchange` に書き、`other` の領域へ copy する）
IN-3.6 `temp`（テスト用。一時領域にファイルを書く。`fail=true` なら書いたあとで例外を投げる）
IN-3.7 `throw-error`（テスト用。`Exception` でない `Error`（`AssertionError`）を投げる）
IN-3.8 `null-type`（テスト用。引数の型の変換の関数が `null` を返す）
IN-3.9 `secret`（テスト用。秘密の値 `token` を受け取る）
IN-3.10 Bean 名 `Help` の `SubCommand`（テスト用。予約した名前に当たる。呼ばれたら `利用者の help` と出す）
IN-4 サブコマンドの引数
IN-4.1 仕様どおり
IN-4.2 仕様にない名前（`nme=x`）
IN-4.3 型に変換できない値（`times=two`）
IN-4.4 必須の引数がない
IN-4.5 引数を取らないサブコマンドに引数（`x=1`）
IN-4.6 型は正しいが、サブコマンドが受け付けない値（`hello times=0`）
IN-5 実行識別名（`run-name`）
IN-5.1 受け取るサブコマンドに、正しい値を指定
IN-5.2 受け取るサブコマンドで省略
IN-5.3 受け取るサブコマンドに、不正な値（`a/b`・空）
IN-5.4 受け取らないサブコマンドに指定
IN-9 試しに動かす指定（`dry-run`）
IN-9.1 宣言したサブコマンドに `dry-run=true`
IN-9.2 宣言したサブコマンドで省略
IN-9.3 宣言していないサブコマンドに指定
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
IN-7.2 構成クラス 1 つ（`ProbeApplication`。`run(Class<?>, ...)`）
IN-7.3 仕組みのパッケージ（`cherry.cli.core`）までコンポーネントスキャンする（`ScanningApplication`）
IN-8 `help` の引数
IN-8.1 なし
IN-8.2 サブコマンド名 1 つ（`hello`）
IN-8.3 不明な名前（`no-such`）
IN-8.4 2 つ以上（`hello count-lines`）
IN-8.5 予約した名前（`help help`）
OU-1 終了コード
OU-1.1 0（正常）
OU-1.2 4（警告）
OU-1.3 8（異常）
OU-2 標準出力・ログ
OU-2.1 サブコマンドの出力（`Hello, ...!`）
OU-2.2 `times` の回数だけ出力
OU-2.3 失敗の理由がログに出る（例外のメッセージ・クラス名）
OU-2.4 起動の失敗の理由が出る（ファイル領域が設定されていない・基底ディレクトリがない）
OU-2.5 サブコマンドは実行されない（出力がない）
OU-2.6 `count-lines` が行数を出力する
OU-2.7 開始のログ（サブコマンド名と、省略時の値を含む引数）
OU-2.8 終了のログ（終了状態と終了コード。正常の列では経過時間の形 `1.234s` も確かめる）
OU-2.9 失敗のログ（サブコマンド名）
OU-2.10 開始のログを出さない
OU-2.11 サブコマンドを 1 回だけ実行する（挨拶と開始のログが 1 つずつ。Runner が二重に登録されない）
OU-2.12 プログラムの誤りとして異常終了を記録する（「解釈できません」と使い方を出さない）
OU-2.13 開始のログで、秘密の値を `***` にする（値を出力・ログのどこにも出さない）
OU-2.14 予約した名前の Bean（`Help`）を実行しない
OU-2.15 開始のログを「サブコマンドを開始します（dry-run）」にし、引数に `dry-run=true` を出す（省略時は `dry-run=false`）
OU-3 標準エラー
OU-3.1 サブコマンドを指定するよう求める
OU-3.2 サブコマンドの一覧（`SubCommand` の Bean で、Bean 名が PascalCase のものだけ）
OU-3.3 不明なサブコマンド（名前）
OU-3.4 引数の誤りのメッセージ（未定義・解釈できない・必須）
OU-3.5 サブコマンドの使い方（`引数名=<型の名前>`・「引数: なし」）
OU-3.6 サブコマンドが出した誤りのメッセージ（`times は 1 以上にしてください: 0`）
OU-3.7 `help`：全体の使い方とサブコマンドの一覧を、標準出力に出す（`help` の行は 1 つ。標準エラーには出さない）
OU-3.8 `help <subcommand>`：そのサブコマンドの使い方（引数と省略時の値）を、標準出力に出す
OU-3.9 `help` の誤りのメッセージ（不明なサブコマンド・数が多い）
OU-4 実行中の束縛と文脈
OU-4.1 機能ID（`ExecutionContext.FUNCTION_ID`）がサブコマンド名
OU-4.2 実行識別名（`ExecutionContext.RUN_NAME`）が指定した値
OU-4.3 実行識別名を束縛しない
OU-4.4 `CommandContext#runName()` が指定した値
OU-4.5 `CommandContext#runName()` が空
OU-4.6 `CommandContext#name()` がサブコマンド名
OU-4.7 サブコマンドは、秘密の値を指定した値のまま受け取る
OU-5 ファイル
OU-5.1 `output` に行数を書く（機能ID 領域）
OU-5.2 `output` に行数を書く（実行領域）
OU-5.3 共用領域にファイルを書く
OU-5.4 他の機能ID 領域へ copy する
OU-5.5 copy しない（送信先にファイルがない）
OU-5.6 共用領域に書かない
OU-5.7 実行中は一時領域に書ける
OU-5.8 終了後に一時領域が残らない（窓口が閉じられる）
OU-5.9 `output` を指定した文字コードで書く
OU-5.10 設定したサブパスの下に一時領域を作る（既定の `temp` には作らない）
OU-5.11 `dry-run=true` なら `output` に書かない（サブコマンドが `context.dryRun()` を受け取る）
""")
base = "IN-1.1 IN-1.5 IN-2.2"
B = "IN-1.1 IN-1.5 IN-2.2"
entries = [
    (f"{B} IN-3.1 IN-4.1 OU-1.1 OU-2.1", "`runsSubcommandWithArguments` — `hello name=CLI` を実行し、出力して 0 で終わる"),
    (f"{B} IN-3.1 IN-4.1 OU-2.7 OU-2.8", "`logsStartWithArgumentsAndEndWithStatus`（`hello name=CLI`） — 開始のログに省略時の値 `times=1` を含む引数、終了のログに `NORMAL(0)`"),
    (f"{B} IN-3.3 IN-5.1 OU-2.7 OU-2.8", "`logsStartWithArgumentsAndEndWithStatus`（`warn run-name=run-1`） — 開始のログに `run-name`、終了のログに `WARNING(4)`"),
    (f"{B} IN-3.4 OU-2.7 OU-2.8 OU-2.9", "`logsStartWithArgumentsAndEndWithStatus`（`fail-hard`） — 開始のログ（引数なし）、失敗のログ、終了のログに `ERROR(8)`"),
    (f"{B} IN-3.1 IN-4.2 OU-2.10", "`logsStartWithArgumentsAndEndWithStatus`（`hello nme=x`） — 引数の誤りでは開始のログを出さない"),
    (f"{B} IN-3.6 IN-4.1 OU-1.1 OU-5.7 OU-5.8", "`closesFileSpaceManagerAfterSubcommand`（`temp`） — 一時領域に書けて、正常に終わったあと一時領域が残らない"),
    (f"{B} IN-3.6 IN-4.1 OU-1.3 OU-2.3 OU-5.7 OU-5.8", "`closesFileSpaceManagerAfterSubcommand`（`temp fail=true`） — 例外で終わっても一時領域が残らない"),
    (f"{B} IN-1.11 IN-3.6 IN-4.1 OU-1.1 OU-5.7 OU-5.8 OU-5.10", "`usesTempSpaceSubPathFromConfiguration`（`temp`） — 実行中は `work/tmp` の下に一時領域が 1 つあり、終了後は残らない。`temp` は作らない"),
    (f"{B} IN-1.10 IN-3.1 IN-4.1 OU-1.1 OU-2.1", "`separatesSpringParametersFromSubcommandArguments` — `--` で始まる引数を前と間に置いても、サブコマンドの引数と区別する"),
    (f"{B} IN-3.3 IN-5.1 OU-1.2 OU-4.1 OU-4.2 OU-4.4 OU-4.6", "`returnsWarningAndBindsFunctionIdAndRunName`（`run-name=run-1`） — 警告の 4、サブコマンド名、機能ID と実行識別名の束縛、`runName()` の値"),
    (f"{B} IN-3.3 IN-5.2 OU-1.2 OU-4.1 OU-4.3 OU-4.5 OU-4.6", "`returnsWarningAndBindsFunctionIdAndRunName`（`run-name` を省略） — 警告の 4、実行識別名を束縛せず、`runName()` は空"),
    (f"{B} IN-3.1 IN-5.4 OU-1.3 OU-3.4", "`rejectsRunNameNotAcceptedOrInvalid`（`hello run-name=run-1`） — 受け取らないサブコマンドでは未定義の引数"),
    (f"{B} IN-3.3 IN-5.3 OU-1.3 OU-3.4 OU-3.5", "`rejectsRunNameNotAcceptedOrInvalid`（`warn run-name=a/b`） — `/` を含む値は解析の誤り"),
    (f"{B} IN-3.3 IN-5.3 OU-1.3 OU-3.4 OU-3.5", "`rejectsRunNameNotAcceptedOrInvalid`（`warn run-name=`） — 空の値は解析の誤り"),
    (f"{B} IN-1.7 IN-3.2 IN-4.1 IN-5.1 IN-6.5 IN-6.7 OU-1.1 OU-5.2", "`countsLinesInRunSpace`（`run-name=run-1`） — 実行領域のファイルを数え、実行領域に書く"),
    (f"{B} IN-1.7 IN-3.2 IN-4.1 IN-5.2 IN-6.3 OU-1.3 OU-2.3", "`countsLinesInRunSpace`（`run-name` を省略） — 機能ID 領域を見るので、入力ファイルを開けず 8"),
    (f"{B} IN-1.7 IN-3.2 IN-4.1 IN-5.1 IN-6.6 OU-1.3 OU-2.3", "`countsLinesInRunSpace`（`run-name=run-2`） — 設定にない実行領域として 8"),
    (f"{B} IN-3.4 OU-1.3 OU-2.3", "`returnsErrorOnException` — サブコマンドの例外を記録して 8"),
    (f"{B} IN-3.4 IN-4.5 OU-1.3 OU-3.4 OU-3.5", "`rejectsArgumentsByDefault` — 既定の仕様（引数なし）のサブコマンドに引数を渡すと 8"),
    ("IN-1.1 IN-1.5 IN-2.1 OU-1.3 OU-3.1 OU-3.2", "`returnsErrorWithUsage`（引数なし） — サブコマンドを求め、`SubCommand` の Bean だけを一覧に出す"),
    ("IN-1.1 IN-1.5 IN-2.3 OU-1.3 OU-2.5 OU-3.2 OU-3.3", "`returnsErrorWithUsage`（`no-such`） — 不明なサブコマンドとして一覧を出す"),
    ("IN-1.1 IN-1.5 IN-2.4 OU-1.3 OU-2.5 OU-3.2 OU-3.3", "`returnsErrorWithUsage`（`Hello`） — kebab-case でない名前は解決せず、不明なサブコマンドとして一覧を出す（`hello` は実行されない）"),
    ("IN-1.1 IN-1.5 IN-2.5 OU-1.3 OU-2.5 OU-3.2 OU-3.3", "`returnsErrorWithUsage`（`not-command`） — `SubCommand` でない Bean は解決せず、不明なサブコマンドとして一覧を出す"),
    (f"{B} IN-3.1 IN-4.1 OU-1.1 OU-2.1 OU-2.2", "`runsSubcommandWithTypedArguments` — 整数の引数 `times=2` で 2 回出力する"),
    (f"{B} IN-3.1 IN-4.2 OU-1.3 OU-3.4 OU-3.5", "`returnsErrorOnInvalidArguments`（`hello nme=x`） — 未定義の引数と、型の名前つきの使い方"),
    (f"{B} IN-3.1 IN-4.3 OU-1.3 OU-3.4", "`returnsErrorOnInvalidArguments`（`hello times=two`） — 型に変換できない値"),
    (f"{B} IN-3.2 IN-4.4 OU-1.3 OU-3.4", "`returnsErrorOnInvalidArguments`（`count-lines` で `file` なし） — 必須の引数がない"),
    (f"{B} IN-3.2 IN-4.1 IN-5.2 IN-6.1 IN-6.7 OU-1.1 OU-2.6 OU-5.1", "`countsLinesInFileSpace`（`file=in.txt output=out/result.txt`） — 行数を出力し、機能ID 領域に書く"),
    (f"{B} IN-3.2 IN-4.1 IN-5.2 IN-6.2 OU-1.2", "`countsLinesInFileSpace`（`file=empty.txt`） — 0 行は警告の 4"),
    (f"{B} IN-3.2 IN-4.1 IN-5.2 IN-6.3 OU-1.3 OU-2.3", "`countsLinesInFileSpace`（`file=missing.txt`） — 入力ファイルを開けず 8"),
    (f"{B} IN-3.2 IN-4.1 IN-5.2 IN-6.4 OU-1.3 OU-2.3", "`countsLinesInFileSpace`（`file=../outside.txt`） — 領域の外を指すパスは 8"),
    (f"{B} IN-3.2 IN-4.1 IN-5.2 IN-6.7 IN-6.8 IN-6.9 OU-1.1 OU-2.6 OU-5.9", "`countsLinesWithEncoding`（`encoding=UTF-16BE`） — UTF-16BE で読んで 1 行と数え、`output` も UTF-16BE で書く"),
    (f"{B} IN-3.2 IN-4.1 IN-5.2 IN-6.8 OU-1.1 OU-2.6", "`countsLinesWithEncoding`（`encoding` を省略） — 既定の UTF-8 で読むと、`0x0A` のバイトを改行と見て 3 行と数える"),
    ("IN-1.2 IN-2.2 IN-3.1 OU-1.3 OU-2.4 OU-2.5", "`failsToStartWhenBaseDirectoryIsBlank`（空文字） — 起動に失敗して 8、サブコマンドは実行されない"),
    ("IN-1.3 IN-2.2 IN-3.1 OU-1.3 OU-2.4 OU-2.5", "`failsToStartWhenBaseDirectoryIsBlank`（空白） — 起動に失敗して 8、サブコマンドは実行されない"),
    ("IN-1.12 IN-2.2 IN-3.1 OU-1.3 OU-2.4 OU-2.5", "`failsToStartWithoutFileSpaceConfiguration` — ファイル領域の設定がなければ起動に失敗して 8、サブコマンドは実行されない（仕組みには基底ディレクトリの既定値がない）"),
    ("IN-1.4 IN-2.2 IN-3.1 OU-1.3 OU-2.4 OU-2.5", "`failsToStartWhenBaseDirectoryIsMissing` — 存在しない基底ディレクトリでは起動に失敗して 8、サブコマンドは実行されない"),
    (f"{B} IN-1.6 IN-1.8.1 IN-1.9.1 IN-3.5 OU-1.1 OU-5.3 OU-5.4", "`usesSharedSpaceAndTransferRuleFromConfiguration` — 設定から読んだ共用領域に書き、許可ルールで他の機能ID 領域へ copy する"),
    (f"{B} IN-1.6 IN-1.8.1 IN-1.9.3 IN-3.5 OU-1.3 OU-2.3 OU-5.3 OU-5.5", "`rejectsCopyWithoutMatchingTransferRule`（許可ルールなし） — 共用領域には書けるが、copy は許可ルールがなく 8"),
    (f"{B} IN-1.6 IN-1.8.1 IN-1.9.2 IN-3.5 OU-1.3 OU-2.3 OU-5.5", "`rejectsCopyWithoutMatchingTransferRule`（`move` だけを許可） — `copy` は許可されておらず 8"),
    (f"{B} IN-1.6 IN-1.8.3 IN-3.5 OU-1.3 OU-2.4 OU-2.10 OU-5.6", "`failsToStartWhenSharedSpaceFunctionIdsOmitted` — 使ってよい機能ID を書かないと、基盤の設定の検査（使ってよい機能ID が空）で起動に失敗して 8。サブコマンドは開始しない"),
    (f"{B} IN-1.6 IN-1.8.2 IN-1.9.3 IN-3.5 OU-1.3 OU-2.3 OU-5.6", "`rejectsSharedSpaceNotAllowedForFunctionId` — 使ってよい機能ID にない共用領域は使えず 8"),
    (f"{B} IN-3.7 OU-1.3 OU-2.3", "`returnsErrorOnErrorThrown` — `Error` を投げても 8 で終わり、メッセージが出る"),
    ("IN-1.1 IN-1.5 IN-2.1 OU-1.3 OU-3.2", "`excludesSubCommandBeanWithNonPascalCaseName`（引数なし） — Bean 名 `badName` の `SubCommand` を一覧に出さない"),
    ("IN-1.1 IN-1.5 IN-2.6 OU-1.3 OU-3.3", "`excludesSubCommandBeanWithNonPascalCaseName`（`bad-name`） — Bean 名 `BadName` を探すので `badName` に届かず、不明なサブコマンド"),
    ("IN-1.1 IN-1.5 IN-2.4 IN-2.6 OU-1.3 OU-3.3", "`excludesSubCommandBeanWithNonPascalCaseName`（`badName`） — kebab-case でないので解決せず、不明なサブコマンド"),
    ("IN-1.1 IN-1.5 IN-2.6 OU-1.3 OU-3.3", "`excludesSubCommandBeanWithNonPascalCaseName`（`badname`） — Bean 名 `Badname` を探すので `badName` に届かず、不明なサブコマンド"),
    (f"{B} IN-3.1 IN-4.6 OU-1.3 OU-2.5 OU-2.8 OU-3.6", "`helloReturnsErrorOnNonPositiveTimes`（`hello times=0`） — サブコマンドが `ERROR` を返して 8、挨拶は出さず、誤りを標準エラーに出し、終了のログに `ERROR(8)`"),
    ("IN-1.1 IN-2.2 IN-3.3 IN-7.2 OU-1.2 OU-4.1", "`runsWithSingleApplicationClass`（`warn`） — 構成クラス 1 つを渡す `CliLauncher.run(Class<?>, ...)` で起動して 4。`CliTester` は構成クラスの配列の形で起動するので、`CliLauncher` を直接呼び、出力の代わりに記録（機能ID）で確かめる。0"),
    ("IN-1.5 IN-1.13 IN-2.2 IN-3.1 OU-1.3 OU-2.4 OU-2.5", "`failsToStartWhenOnlyBaseDirectoryIsOmitted` — 機能ID 領域はあるが基底ディレクトリがない設定では、起動に失敗して 8、サブコマンドは実行されない"),
    ("IN-1.1 IN-2.2 IN-3.1 IN-4.1 IN-7.3 OU-1.1 OU-2.1 OU-2.11", "`runsOnceEvenWhenCorePackagesAreScanned`（`hello name=scan`） — 仕組みのパッケージまでスキャンしても、挨拶と開始のログは 1 回だけで 0"),
    (f"{B} IN-3.8 IN-4.1 OU-1.3 OU-2.10 OU-2.12", "`returnsErrorWithoutUsageWhenConverterReturnsNull`（`null-type v=x`） — 変換の関数が `null` を返すと、使い方を出さず異常終了として記録し 8"),
    (f"{B} IN-1.14 IN-3.1 OU-1.3 OU-2.4 OU-2.5", "`failsToStartOnInvalidFileSpaceConfiguration`（操作名の誤り） — 設定を読み込めず起動に失敗して 8（Spring Boot の起動失敗の報告に、誤ったプロパティ名）"),
    (f"{B} IN-1.15 IN-3.1 OU-1.3 OU-2.4 OU-2.5", "`failsToStartOnInvalidFileSpaceConfiguration`（サブパスの書き忘れ） — 基盤の設定の検査で起動に失敗して 8"),
    ("IN-1.1 IN-1.5 IN-2.7 IN-8.1 OU-1.1 OU-2.10 OU-3.7", "`helpPrintsUsageToStandardOutput`（`help`） — 全体の使い方とサブコマンドの一覧（`help` の行を含む）を標準出力に出して 0。開始のログは出さない"),
    ("IN-1.1 IN-1.5 IN-2.7 IN-8.2 OU-1.1 OU-2.5 OU-3.8", "`helpPrintsUsageToStandardOutput`（`help hello`） — `hello` の使い方（`name=<文字列>`・省略時の値 `world`）を標準出力に出して 0。`hello` は実行しない"),
    ("IN-1.1 IN-1.5 IN-2.7 IN-8.3 OU-1.3 OU-3.2 OU-3.9", "`helpRejectsUnknownOrTooManySubcommands`（`help no-such`） — 不明なサブコマンドとして、一覧とともに標準エラーに出して 8"),
    ("IN-1.1 IN-1.5 IN-2.7 IN-8.4 OU-1.3 OU-3.9", "`helpRejectsUnknownOrTooManySubcommands`（`help hello count-lines`） — サブコマンドは 1 つだけと出して 8"),
    ("IN-1.1 IN-1.5 IN-2.7 IN-3.10 IN-8.1 OU-1.1 OU-2.14 OU-3.7", "`helpIsReservedForBuiltIn`（`help`） — Bean 名 `Help` のサブコマンドがあっても組み込みの `help` が動き、一覧の `help` の行は 1 つ"),
    ("IN-1.1 IN-1.5 IN-2.7 IN-3.10 IN-8.5 OU-1.1 OU-2.14 OU-3.7", "`helpIsReservedForBuiltIn`（`help help`） — 予約した名前を指定すると、全体の使い方を出して 0"),
    (f"{B} IN-3.9 IN-4.1 OU-1.1 OU-2.13 OU-4.7", "`masksSensitiveArgumentsInLogs`（`secret user=u token=t0k3n`） — 開始のログは `token=***` で、値はどこにも出ない。サブコマンドは値をそのまま受け取る"),
    (f"{B} IN-3.2 IN-4.1 IN-6.1 IN-6.7 IN-9.1 OU-1.1 OU-2.15 OU-5.11", "`dryRunIsPassedToSubcommandAndLogged`（`dry-run=true`） — 開始のログに（dry-run）と `dry-run=true` を出し、`output` には書かない"),
    (f"{B} IN-3.2 IN-4.1 IN-6.1 IN-6.7 IN-9.2 OU-2.15 OU-5.1", "`dryRunIsPassedToSubcommandAndLogged`（省略） — 開始のログは `dry-run=false` で、`output` に書く"),
    (f"{B} IN-3.1 IN-9.3 OU-1.3 OU-3.4", "`dryRunIsPassedToSubcommandAndLogged`（`hello dry-run=true`） — 宣言していないサブコマンドでは、未定義の引数として 8"),
]
# IN-7 の行がない列は、構成クラスの配列で起動する（run(...)・runWithoutFileSpace(...)）
cols = {f"C{n:02d}": set(m.split()) | ({"IN-7.1"} if "IN-7." not in m else set()) for n, (m, _) in enumerate(entries, start=1)}
mapping = "\n".join(f"- C{n:02d}: {t}" for n, (_, t) in enumerate(entries, start=1))

head = """
# マトリクス型 PCL：`CliLauncherTest`（起動から終了コードまでの通しの動き）

対象：`src/test/java/cherry/cli/CliLauncherTest.java`
仕様：`README.md` の「使い方」「サブコマンドの作り方」「実行識別名（`run-name`）」「設定（`cli.*`）」、`CliLauncher`・`SubCommandRunner`・`SubCommandRegistry`・`SubCommandRunnerConfiguration`・`FileSpacesConfiguration` の Javadoc

コマンドラインの引数から `CliLauncher` で Spring Boot を実際に起動し、サブコマンドの解決・引数の検証・実行・終了コード（正常 0、警告 4、異常 8）までを通しで確かめます。行は大項目（太字）と詳細項目（└）の階層に分け、◯ は詳細項目にだけ付けます。テストの前提は次のとおりです。

- 実行には、仕組みが配るテストの道具 `CliTester` を使います。`cli()` は、一時ディレクトリ（`@TempDir`）を基底ディレクトリにし、機能ID 領域 `count-lines` を `functions/count-lines` に置く設定（IN-1.1・IN-1.5）を付けた道具です。`cliWithoutFileSpace()` は設定を付けません（仕組みには基底ディレクトリの既定値がありません）。`capture(...)` は、その実行の終了コードと標準出力・標準エラーを返します。
- アプリケーションの代わりに、自動構成だけを有効にした `TestApplication`（`@SpringBootConfiguration`・`@EnableAutoConfiguration`）を使います。仕組みの Bean は、利用側と同じく自動構成で登録されます。起動の形を確かめる列（IN-7.2・IN-7.3）は、テスト用のサブコマンドを `@Import` した `ProbeApplication`・`ScanningApplication`（`@SpringBootApplication(scanBasePackages = "cherry.cli.core")`）を使います。
- テスト用のサブコマンドを、コンポーネントスキャンの対象にならない構成クラス `ProbeCommands` で足しています。`hello`・`count-lines` は、事例（`examples/cli-sample`）のサブコマンドと同じ形のテスト用の実装です（仕組みのテストが事例に依存しないため）。`warn` は、実行中の `CommandContext#name()`・機能ID・実行識別名・`CommandContext#runName()` を記録して警告を返します。`fail-hard` は例外を投げます。`temp` は、一時領域にファイルを書き、書けたことを記録します（`fail=true` なら、そのあとで例外を投げます。`observedTempRoot` を設定すると、実行中にそのディレクトリの中身の数も記録します）。`share` は、共用領域 `exchange` に `a.txt` を書き、それを機能ID `other` の領域へ copy します。`throw-error` は `Error`（`AssertionError`）を投げます。`null-type` は、引数の型の変換の関数が `null` を返します。`secret` は、秘密の値 `token` を受け取って記録します。`Help` は、予約した名前に当たる Bean で、呼ばれないことを確かめるために置いています。`NotCommand` は `SubCommand` でない Bean で、`badName` は Bean 名が PascalCase でない `SubCommand` です。
- ログは標準出力に出ます。`CliTester` は実行ごとに出力を取るので、1 つのメソッドで複数回実行しても、その実行の出力だけを確かめられます。
- 共用領域と許可ルールのテストは、`sharedSpaceConfig(...)` で機能ID 領域 `share`・`other` と共用領域 `exchange` を置き、使ってよい機能ID と許可ルールを変えて実行します。
"""
tail = """
## 2. 列（チェック項目）とJUnitテストの対応表

@@MAPPING@@

## 3. 変換メモ・抜け漏れ/要確認事項

- 1 つの `@Test` で複数回実行するテストは、実行ごとに列を分けました。35 メソッドで 64 列です。
- 窓口を閉じること（OU-5.8）は、一時領域のルート（基底ディレクトリの `temp`）の中に、払い出された一時領域が残っていないことで確かめています。実行中に一時領域へ書けたこと（OU-5.7）も確かめているので、「一時領域を作らなかったので残っていない」という見落としはありません。
- 文字コード（C32・C33）は、`U+0A0A`（UTF-16BE で `0x0A 0x0A`）を使い、読む文字コードで行数が変わることで、`encoding` が入力に効くことを確かめています。
- 開始・終了のログ（OU-2.7・OU-2.8）は、INFO で出ます（このテストは `application.yml` を持たず、Spring Boot の既定のログのレベル INFO で動きます）。事例の `application.yml` の設定で出ることは、事例の `SampleApplicationTest` で確かめています。
- 階層ごとに見た偏り：
  - [起動の設定]：共用領域・許可ルールの設定は、`share` から `other` への `copy` と、使ってよい機能ID の有無だけを確かめています。許可ルールで `copy`・`move` の両方を許可する列、`move` を実行する列、共用領域を複数置く列はありません。
- アサーションの弱い列：
  - C02〜C05：ログだけを確かめ、終了コードを確かめていません（同じ実行の終了コードは、ほかの列で確かめています）。
  - C16・C30：失敗の理由は「ファイルを開けません」で確かめています。入力ファイルがないこと（`NoSuchFileException`）までは確かめていません。
  - C29：終了コードだけで、標準出力の行数（0）は確かめていません。
- `Error`（C43）は、Runner の `catch (Exception e)` を抜けます。Spring Boot が「Application run failed」として記録し、`IllegalStateException` に包んで投げるので、起動の失敗と同じ経路（`CliLauncher.run` の `catch (RuntimeException e)`）で 8 になります。このとき、Runner の失敗のログと終了のログは出ません（C43 では OU-2.8・OU-2.9 に ◯ を付けていません）。窓口は try-with-resources で閉じます。
- OU-2.11 は、`@SpringBootApplication` が自動構成のクラスをコンポーネントスキャンから外すことに頼っています。作るときに、`SubCommandRunner` に `@Component` を一時的に付けて Runner を 2 つにし、この列が失敗することを確かめました。
- このクラスでは ◯ が付かない行：ありません。
- 引数の解析そのもの（形・型の変換・重複・予約した名前）は、【他クラス】`cherry.cli.core.argument` のテスト（`ArgumentParserTest`・`ReservedArgumentTest` など）で確かめています。サブコマンド名と Bean 名の変換規則は、【他クラス】`SubCommandNamesTest` で確かめています。共用領域・許可ルールの判定そのもの（どの組み合わせを許すか）と、一時領域の払い出しと削除の仕組みは、基盤のテスト（`vendor/java-file-space-manager/docs/pcl/` の `SharedSpaceTransferTest`・`TransferPolicyTest`・`TempSpaceLifecycleTest` など）で確かめています。この CLI では、設定が基盤に正しく渡ることと、Runner が窓口を閉じることを確かめます。
"""
tail = tail.replace("@@MAPPING@@", mapping)
emit(sys.argv[2], head, rows, cols, tail, expect_unmarked=[])
