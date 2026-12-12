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

"""ArgumentSpecTest のマトリクス型 PCL の定義（行・列・前置き・メモ）。generate.py から、tools のディレクトリと出力先を引数にして実行する。"""
import sys; sys.path.insert(0, sys.argv[1]); import pcl; from pcl import *
pcl.ALLOW_NO_IN.update({"C27", "C28", "C48"})
rows = rows_of("""
IN-1 引数の仕様の組み立て方
IN-1.1 `builder().add(Argument)`（`Argument` の定数を加える）
IN-1.2 ビルダーの型名のメソッド（`string`・`integer` など）
IN-1.3 ビルダーの `argument(name, type, ...)`（独自の型）
IN-1.4 引数を加えずに `build()`
IN-2 引数の定義
IN-2.1 必須
IN-2.2 任意・省略時の値あり
IN-2.3 任意・省略時の値なし（`Argument.optional` または `optional()`）
IN-2.4 定義の誤り
IN-2.4.1 同じ名前を 2 回（`add`・`runName`）
IN-2.4.2 必須の引数に省略時の値
IN-2.4.3 名前が規則に合わない（`--a`・空・数字や記号で始まる・空白・`=`・英字以外の文字）
IN-2.4.4 予約した名前 `run-name` を `runName` 以外で定義
IN-2.4.5 引数を加える前に `optional()`
IN-2.4.6 必須でない引数の直後に `optional()`（省略時の値あり・`optional()` の重ね掛け）
IN-2.4.7 引数を加える前に `sensitive()`
IN-2.4.8 省略時の値が制約に合わない
IN-2.4.9 制約を付けられない（引数を加える前、型が違う）
IN-2.4.10 予約した名前 `dry-run` を `dryRun` 以外で定義
IN-2.4.11 リストの型を要素にする（`listOf(listOf(...))`）
IN-2.4.12 `null` を渡す（定義の名前・型・説明、省略時の値、型の表示名・関数、制約の説明・条件）
IN-2.4.13 誤った正規表現を `matches()` に渡す
IN-2.5 規則に合う名前（英字で始まり、英数字・`.`・`_`・`-` からなる）
IN-2.6 秘密の値（`sensitive()`）
IN-2.7 値の制約
IN-2.7.1 下限・上限（`min`・`max`）
IN-2.7.2 形（`matches`）
IN-2.7.3 独自の制約（`Argument#withConstraint`）
IN-2.7.4 要素の数（`minSize`・`maxSize`）
IN-3 値の型（`ArgumentType`）
IN-3.1 `STRING`
IN-3.2 `INTEGER`
IN-3.3 `LONG`
IN-3.4 `DECIMAL`
IN-3.5 `BOOLEAN`
IN-3.6 `DATE`
IN-3.7 `DATE_TIME`
IN-3.8 `CHARSET`
IN-3.9 `enumOf`（列挙型）
IN-3.10 `ArgumentType.of`（独自の型）
IN-3.11 実行識別名（`runName` の型）
IN-3.12 `ArgumentType.of` に書き方の関数を渡す（独自の型）
IN-3.13 `ArgumentType.of` の変換の関数が `null` を返す（プログラムの誤り）
IN-3.14 リストの型（`listOf`・`list`。要素は文字列・整数・列挙型）
IN-4 コマンドラインの引数（`parse` に渡す `name=value`）
IN-4.1 正しい値を指定
IN-4.2 値に `=` を含む（`file=a=b.txt`）
IN-4.3 値が空（`file=`・`run-name=`）
IN-4.4 大文字と小文字が違う（`force=TRUE`）
IN-4.5 列挙値をハイフン区切りで指定（`mode=dry-run`）
IN-4.6 省略
IN-4.7 型に変換できない値
IN-4.8 `=` を含まない（`file`）
IN-4.9 名前が空（`=x`）
IN-4.10 仕様にない名前
IN-4.11 同じ名前を 2 回
IN-4.12 列挙値を定数名の形で指定（アンダースコア区切り。`DRY_RUN`・`dry_run`）
IN-4.13 制約に合う値（境界の値を含む）
IN-4.14 制約に合わない値
IN-4.15 カンマ区切りの複数の値（空の要素を含む）
IN-4.16 空の値（`files=`）
IN-5 値の取り出し方
IN-5.1 `get(Argument)`
IN-5.2 `find(Argument)`
IN-5.3 型名のゲッター（`getString`・`findString` など）
IN-5.4 `get(name, type)`
IN-5.5 `asMap()`
IN-5.6 `runName()`
IN-5.7 取り出しの誤り
IN-5.7.1 仕様にない `Argument`
IN-5.7.2 名前が同じで型の違う `Argument`
IN-5.7.3 定義と違う型で取り出す
IN-5.7.4 仕様にない名前
IN-5.7.5 値のない引数を `get`
IN-5.8 `getList`・`findList`（リスト）
IN-6 ビルダーの状態
IN-6.1 `build()` のあとに `add`
IN-7 実行識別名（`run-name`）の宣言
IN-7.1 必須で宣言（`runName(...)`）
IN-7.2 任意で宣言（`runName(...).optional()`）
IN-7.3 宣言しない
IN-8 誤りが複数あるとき
IN-8.1 未定義の引数のあとに、型に変換できない値
IN-8.2 型に変換できない値のあとに、未定義の引数
IN-8.3 型に変換できない値と、必須の引数の欠落
IN-8.4 未定義の引数と、必須の引数の欠落
IN-8.5 必須の引数が複数ない
IN-9 試しに動かす指定（`dry-run`）の宣言
IN-9.1 宣言する（`dryRun(...)`）
IN-9.2 宣言しない
OU-1 解析した値
OU-1.1 指定した値を型に変換して返す
OU-1.2 省略時の値を返す
OU-1.3 空を返す
OU-1.4 `asMap()` は値のある引数だけを返す
OU-1.5 省略時の値を、コマンドラインでの書き方の文字列にする（`asMap()`・`formattedDefaultValue()`。省略時の値がなければ空）
OU-1.6 書き方の文字列を、もう一度解析できる
OU-1.7 `asMap()` は、指定した引数を指定した順に、続けて省略時の値を補った引数を定義した順に並べる
OU-1.8 `asMap()` は変更できない
OU-1.9 `asMap()` は秘密の値を `***` にする（取り出す値は、指定した値・省略時の値のまま）
OU-1.10 リストは、要素ごとに変換した変更できないリスト（空の値は空のリスト、空の要素は空文字）
OU-1.11 `dryRun()` が指定（`true`・`false`）を返す。宣言していないか省略した場合は `false`
OU-2 解析の誤り
OU-2.1 `ArgumentException` になる
OU-2.2 メッセージ：`name=value` の形で指定する
OU-2.3 メッセージ：未定義の引数（引数名）
OU-2.4 メッセージ：重複
OU-2.5 メッセージ：必須の引数がない（引数名）
OU-2.6 メッセージ：型として解釈できない（引数名・型の名前・値）
OU-2.7 メッセージ：欠けた必須の引数を、すべて定義した順に並べる
OU-2.8 メッセージ：秘密の値は、値を出さない
OU-2.9 メッセージ：条件（制約の説明）に合わない（引数名・値）
OU-3 定義の誤り
OU-3.1 `IllegalArgumentException` になる
OU-3.2 `IllegalStateException` になる（`optional()` の誤り）
OU-3.3 メッセージ：重複
OU-3.4 メッセージ：予約した名前
OU-3.5 メッセージ：引数名（`optional()` の誤り）
OU-3.6 メッセージ：名前が規則に合わない（引数名）
OU-3.7 メッセージ：`sensitive()` の前に引数がない
OU-3.8 メッセージ：省略時の値が条件に合わない（引数名・制約の説明）
OU-3.9 メッセージ：制約を付けられない（メソッド名・引数名）
OU-3.10 メッセージ：リストの型を要素にできない（型の名前）
OU-3.11 `NullPointerException` になる（メッセージは引数名）
OU-3.12 `PatternSyntaxException` になる（直前の引数がない・型が違うより先）
OU-4 取り出しの誤り
OU-4.1 `IllegalArgumentException` になる
OU-4.2 `IllegalStateException` になる（値がない）
OU-4.3 メッセージ：定義の型の名前
OU-4.4 メッセージ：仕様にない名前
OU-4.5 メッセージ：値がない（引数名）
OU-5 仕様の内容
OU-5.1 引数を加えた順に並ぶ
OU-5.2 必須・任意が定義どおり（`optional()` で任意になる）
OU-5.3 `build()` で作った仕様は、あとの `add` の影響を受けない
OU-5.4 `ArgumentSpec.none()` と同じインスタンス
OU-5.5 `acceptsRunName()` が宣言の有無を返す
OU-5.6 `enumOf` は同じ列挙型に同じインスタンスを返す
OU-5.7 `sensitive()` と `optional()` は、どちらの順で付けても両方が効く
OU-5.8 制約は、`optional()`・`sensitive()` のあとも残る
OU-5.9 `listOf` は同じ要素の型に同じインスタンスを返し、型の名前は `<要素の型の名前>,...`
OU-6 報告する誤り
OU-6.1 先に指定された引数の誤りだけを報告する
OU-6.2 必須の引数の欠落より、指定された引数の誤りを報告する
OU-7 プログラムの誤り
OU-7.1 `IllegalStateException` になる（利用者の誤りの `ArgumentException` にしない）
OU-7.2 メッセージ：引数名と、型の名前（`null` を返したこと）
""")
cols = cols_of("""
C01: IN-1.1 IN-2.1 IN-3.1 IN-4.2 IN-5.1 OU-1.1
C02: IN-1.1 IN-2.3 IN-3.1 IN-4.6 IN-5.2 OU-1.3
C03: IN-1.1 IN-2.3 IN-3.2 IN-4.1 IN-5.1 OU-1.1
C04: IN-1.1 IN-2.3 IN-3.6 IN-4.1 IN-5.1 OU-1.1
C05: IN-1.1 IN-2.2 IN-3.5 IN-4.4 IN-5.1 OU-1.1
C06: IN-1.1 IN-2.2 IN-3.9 IN-4.5 IN-5.1 OU-1.1
C07: IN-1.1 IN-2.2 IN-3.8 IN-4.1 IN-5.1 OU-1.1
C08: IN-1.1 IN-2.1 IN-3.1 IN-4.3 IN-5.1 OU-1.1
C09: IN-1.1 IN-2.2 IN-3.8 IN-4.6 IN-5.1 OU-1.2
C10: IN-1.1 IN-2.2 IN-3.5 IN-4.6 IN-5.1 OU-1.2
C11: IN-1.1 IN-2.2 IN-3.9 IN-4.6 IN-5.1 OU-1.2
C12: IN-1.1 IN-2.3 IN-3.2 IN-4.6 IN-5.2 OU-1.3
C13: IN-1.1 IN-2.1 IN-2.2 IN-2.3 IN-3.8 IN-3.9 IN-4.3 IN-4.6 IN-5.5 OU-1.4 OU-1.5
C14: IN-1.1 IN-2.3 IN-3.2 IN-4.7 OU-2.1 OU-2.6
C15: IN-1.1 IN-2.3 IN-3.6 IN-4.7 OU-2.6
C16: IN-1.1 IN-2.2 IN-3.5 IN-4.7 OU-2.6
C17: IN-1.1 IN-2.2 IN-3.9 IN-4.7 OU-2.6
C18: IN-1.1 IN-2.2 IN-3.8 IN-4.7 OU-2.6
C19: IN-1.1 IN-4.8 OU-2.1 OU-2.2
C20: IN-1.1 IN-4.9 OU-2.1
C21: IN-1.1 IN-4.10 OU-2.3
C22: IN-1.1 IN-4.11 OU-2.4
C23: IN-1.1 IN-2.1 IN-4.6 OU-2.5
C24: IN-1.1 IN-5.7.1 OU-4.1
C25: IN-1.1 IN-5.7.2 OU-4.1
C26: IN-1.1 IN-2.3 IN-4.6 IN-5.7.5 OU-4.2
C27: IN-2.4.2 OU-3.1
C28: IN-2.4.3 OU-3.1
C29: IN-1.1 IN-6.1 OU-5.1 OU-5.3
C30: IN-1.1 IN-2.3 IN-3.2 IN-4.1 IN-5.1 OU-1.1
C31: IN-1.4 OU-5.4
C32: IN-1.1 IN-2.4.1 OU-3.1 OU-3.3
C33: IN-1.1 IN-1.2 IN-2.1 IN-2.2 IN-2.3 OU-5.1 OU-5.2
C34: IN-1.2 IN-2.1 IN-3.1 IN-4.1 IN-5.3 OU-1.1
C35: IN-1.2 IN-2.3 IN-3.1 IN-4.6 IN-5.3 OU-1.3
C36: IN-1.2 IN-2.2 IN-3.8 IN-4.6 IN-5.3 OU-1.2
C37: IN-1.2 IN-2.2 IN-3.2 IN-4.6 IN-5.3 OU-1.2
C38: IN-1.2 IN-2.3 IN-3.3 IN-4.1 IN-5.3 OU-1.1
C39: IN-1.2 IN-2.2 IN-3.4 IN-4.6 IN-5.3 OU-1.2
C40: IN-1.2 IN-2.2 IN-3.5 IN-4.1 IN-5.3 OU-1.1
C41: IN-1.2 IN-2.3 IN-3.6 IN-4.1 IN-5.3 OU-1.1
C42: IN-1.2 IN-2.3 IN-3.7 IN-4.1 IN-5.3 OU-1.1
C43: IN-1.2 IN-2.2 IN-3.9 IN-4.5 IN-5.3 OU-1.1
C44: IN-1.2 IN-2.1 IN-4.6 OU-2.5
C45: IN-1.2 IN-5.7.3 OU-4.1 OU-4.3
C46: IN-1.2 IN-5.7.4 OU-4.1 OU-4.4
C47: IN-1.2 IN-3.9 IN-5.7.3 OU-4.1
C48: IN-3.9 OU-5.6
C49: IN-2.4.5 OU-3.2
C50: IN-1.2 IN-2.4.6 OU-3.2 OU-3.5
C51: IN-1.2 IN-2.4.6 OU-3.2
C52: IN-1.3 IN-2.2 IN-3.10 IN-4.6 IN-5.4 OU-1.2
C53: IN-1.3 IN-3.10 IN-5.7.3 OU-4.1
C54: IN-1.2 IN-7.1 IN-3.11 IN-4.1 IN-5.6 OU-1.1 OU-5.5
C55: IN-1.2 IN-7.1 IN-3.11 IN-4.6 OU-2.5
C56: IN-1.2 IN-7.1 IN-3.11 IN-4.7 OU-2.6
C57: IN-1.2 IN-7.1 IN-3.11 IN-4.3 IN-4.7 OU-2.1
C58: IN-7.2 IN-3.11 IN-4.6 IN-5.6 OU-1.3
C59: IN-1.2 IN-7.3 IN-5.6 OU-1.3 OU-5.5
C60: IN-1.2 IN-7.3 IN-4.10 OU-2.3
C61: IN-1.2 IN-2.4.4 OU-3.1 OU-3.4
C62: IN-7.1 IN-2.4.1 OU-3.1 OU-3.3
""")
types = [("string", "IN-3.1", "`abc`"), ("integer", "IN-3.2", "`-12`"), ("longValue", "IN-3.3", "`10000000000`"),
         ("decimal", "IN-3.4", "`1.50`"), ("bool", "IN-3.5", "`false`"), ("date", "IN-3.6", "`2026-12-12`"),
         ("dateTime", "IN-3.7", "`2026-12-12T09:30:00`"), ("charset", "IN-3.8", "`Shift_JIS`"),
         ("enumeration", "IN-3.9", "`full`")]
invalid = {"integer": "`1.5`", "longValue": "`1e3`", "decimal": "`abc`", "bool": "`0`", "date": "`2026-13-01`",
           "dateTime": "`2026-12-12`（時刻なし）", "charset": "`no-such-charset`", "enumeration": "`partial`"}
extra = [
    ("IN-1.2 IN-2.1 IN-3.1 IN-3.2 IN-3.3 IN-3.4 IN-3.5 IN-3.6 IN-3.7 IN-3.8 IN-3.9 IN-4.1 IN-5.3 OU-1.1 OU-5.2",
     "`typeNamedRequiredForm`（`typeCases()` の 9 つの型） — 必須の形 `xxx(name, desc)` で定義し、正しい値を `get`・`find` の両方で取り出す"
     "（`abc`・`-12`・`10000000000`・`1.50`・`false`・`2026-12-12`・`2026-12-12T09:30:00`・`Shift_JIS`・`full`）"),
    ("IN-1.2 IN-2.2 IN-3.1 IN-3.2 IN-3.3 IN-3.4 IN-3.5 IN-3.6 IN-3.7 IN-3.8 IN-3.9 IN-4.6 IN-5.3 IN-5.5 OU-1.2 OU-1.5 OU-1.6 OU-5.2",
     "`typeNamedDefaultForm`（9 つの型） — 省略時の値ありの形で定義し、省略時の値を `get`・`find` の両方で取り出す。"
     "`asMap()` と `formattedDefaultValue()` は書き方を返し、その文字列をもう一度解析できる"
     "（`d`・`7`・`7`・`1E+3` を `1000`・`true`・`2000-01-01`・`2000-01-01T00:00`・`UTF-8`・`DRY_RUN` を `dry-run`）"),
    ("IN-1.2 IN-2.3 IN-3.1 IN-3.2 IN-3.3 IN-3.4 IN-3.5 IN-3.6 IN-3.7 IN-3.8 IN-3.9 IN-4.6 IN-5.3 OU-1.3 OU-5.2",
     "`typeNamedOptionalForm`（9 つの型） — 必須の形に `optional()` を付け、省略すると `find` が空"),
    ("IN-1.2 IN-2.1 IN-3.2 IN-3.3 IN-3.4 IN-3.5 IN-3.6 IN-3.7 IN-3.8 IN-3.9 IN-4.7 OU-2.1 OU-2.6",
     "`typeNamedRejectsInvalidValue`（`string` を除く 8 つの型） — 変換できない値は、型の名前つきの解析の誤り（メッセージ全体）"
     "（`1.5`・`1e3`・`abc`・`0`・`2026-13-01`・`2026-12-12`（時刻なし）・`no-such-charset`・`partial`）"),
    ("IN-1.1 IN-8.1 OU-2.3 OU-6.1", "`reportsFirstErrorInArgumentOrderThenMissing`（`foo=1`・`limit=ten`） — 先にある未定義の引数を報告する"),
    ("IN-1.1 IN-8.2 OU-2.6 OU-6.1", "`reportsFirstErrorInArgumentOrderThenMissing`（`limit=ten`・`foo=1`） — 先にある型の誤りを報告する"),
    ("IN-1.1 IN-8.3 OU-2.6 OU-6.2", "`reportsFirstErrorInArgumentOrderThenMissing`（`limit=ten`、`file` なし） — 必須の欠落より型の誤りを報告する"),
    ("IN-1.1 IN-8.4 OU-2.3 OU-6.2", "`reportsFirstErrorInArgumentOrderThenMissing`（`foo=1`、`file` なし） — 必須の欠落より未定義の引数を報告する"),
    ("IN-1.1 IN-2.1 IN-3.10 IN-4.1 IN-5.1 OU-1.1", "`customType`（`port=8080`） — 独自の型で変換する"),
    ("IN-1.1 IN-2.1 IN-3.10 IN-4.7 OU-2.6", "`customType`（`port=0`） — 独自の型の変換の関数が投げた例外を、型の名前つきの解析の誤りにする"),
    ("IN-1.3 IN-2.2 IN-3.10 IN-4.6 IN-5.5 OU-1.5", "`customTypeFormatsDefaultValue`（`a`：書き方の関数なし） — 省略時の値 `50` を `String.valueOf` で `50` と書く"),
    ("IN-1.3 IN-2.2 IN-3.12 IN-4.6 IN-5.5 OU-1.5", "`customTypeFormatsDefaultValue`（`b`：書き方の関数あり） — 省略時の値 `50` を、渡した関数で `50%` と書く"),
    ("IN-1.3 IN-3.12 IN-4.1 IN-5.4 OU-1.1", "`customTypeFormatsDefaultValue`（`b=50%`） — 書き方の文字列を、独自の型の変換の関数で読む"),
    ("IN-1.3 IN-2.3 IN-3.12 IN-4.6 IN-5.5 OU-1.4 OU-1.5", "`customTypeFormatsDefaultValue`（`c`：省略時の値なし） — `asMap()` に入らず、`formattedDefaultValue()` は空"),
    ("IN-1.2 IN-2.3 IN-3.1 IN-4.6 IN-5.3 IN-5.7.5 OU-4.2 OU-4.5", "`typeNamedGetterWithoutValueFails`（`getString(\"output\")`） — 値のない引数を型名のゲッターの `get` で取り出すと、引数名つきの `IllegalStateException`"),
    ("IN-1.2 IN-2.1 IN-2.3 IN-4.1 IN-4.6 IN-8.5 OU-2.1 OU-2.5 OU-2.7", "`reportsAllMissingRequiredInDefinitionOrder`（`c=x`） — 欠けた `a`・`b`・`d` を、定義した順に `a, b, d` と報告する（メッセージ全体）"),
    ("IN-1.2 IN-2.1 IN-4.1 IN-4.6 OU-2.1 OU-2.5", "`reportsAllMissingRequiredInDefinitionOrder`（`d=x`・`a=y`） — 指定した順に関わらず、欠けた `b` だけを報告する（メッセージ全体）"),
    ("IN-1.2 IN-2.1 IN-2.2 IN-3.1 IN-4.1 IN-4.6 IN-5.5 OU-1.4 OU-1.7", "`asMapListsSpecifiedInGivenOrderThenDefaults`（並び） — `d=4`・`b=2` を指定した順に、続けて省略時の値の `a`・`c` を定義した順に並べる"),
    ("IN-1.2 IN-2.1 IN-2.2 IN-3.1 IN-4.1 IN-4.6 IN-5.5 OU-1.8", "`asMapListsSpecifiedInGivenOrderThenDefaults`（`put`） — 変更しようとすると `UnsupportedOperationException`"),
    ("IN-1.2 IN-2.3 IN-3.9 IN-4.4 IN-4.5 IN-4.12 IN-5.3 OU-1.1", "`enumIgnoresCaseAndSeparator`（`DRY_RUN`・`Dry-Run`・`dry_run`・`DRY-RUN`） — 大文字と小文字、ハイフンとアンダースコアの違う値を、どれも `DRY_RUN` に変換する"),
    ("IN-1.2 IN-2.1 IN-2.5 IN-3.1 IN-4.1 IN-5.3 OU-1.1", "`acceptsArgumentNames`（`a`・`A1`・`a.b_c-1`・`x-`） — 規則に合う名前で定義し、`<名前>=v` を取り出せる"),
    ("IN-1.2 IN-2.4.3 OU-3.1 OU-3.6", "`rejectsArgumentNames`（空文字・`1st`・`-a`・`.a`・`_a`・`a b`・`a=b`・`引数`） — 空、数字や記号で始まる、空白・`=`・英字以外の文字を含む名前は定義できない（メッセージ全体）"),
    ("IN-1.3 IN-2.1 IN-3.13 IN-4.1 OU-7.1 OU-7.2", "`converterReturningNullIsProgrammingError`（`parse`） — 解析は、引数名つきの `IllegalStateException` にし、原因に型の名前を出す"),
    ("IN-3.13 OU-7.1 OU-7.2", "`converterReturningNullIsProgrammingError`（`ArgumentType#parse`） — 型の変換そのものも `IllegalStateException` にする"),
    ("IN-1.2 IN-2.1 IN-2.2 IN-2.6 IN-3.1 IN-4.1 IN-4.6 IN-5.3 IN-5.5 OU-1.1 OU-1.2 OU-1.9", "`masksSensitiveValuesInAsMap` — 秘密の `token`（指定）と `pin`（省略時の値）は `asMap()` で `***` になり、`getString` は元の値を返す"),
    ("IN-1.2 IN-2.1 IN-2.6 IN-3.2 IN-4.7 OU-2.1 OU-2.8", "`hidesSensitiveValueInParseError`（`pin=secret-1`） — 解析の誤りのメッセージに、秘密の値を出さない（メッセージ全体）"),
    ("IN-1.2 IN-2.3 IN-2.6 OU-5.2 OU-5.7", "`combinesSensitiveWithOptionalInEitherOrder` — `sensitive().optional()` と `optional().sensitive()` のどちらでも、秘密で任意になる"),
    ("IN-2.4.7 OU-3.2 OU-3.7", "`rejectsSensitiveBeforeAnyArgument` — 引数を加える前に `sensitive()` は呼べない（メッセージ全体）"),
    ("IN-1.2 IN-2.2 IN-2.3 IN-2.7.1 IN-3.2 IN-3.3 IN-3.4 IN-4.13 IN-5.3 OU-1.1", "`constrainsNumbersWithMinAndMax`（`times=10`・`size=0`・`rate=1`） — 境界の値は制約に合い、取り出せる"),
    ("IN-1.2 IN-2.2 IN-2.7.1 IN-3.2 IN-4.14 OU-2.1 OU-2.9", "`constrainsNumbersWithMinAndMax`（`times=0`） — 下限 `1 以上` に合わない（メッセージ全体）"),
    ("IN-1.2 IN-2.2 IN-2.7.1 IN-3.2 IN-4.14 OU-2.1 OU-2.9", "`constrainsNumbersWithMinAndMax`（`times=11`） — 上限 `10 以下` に合わない（メッセージ全体）"),
    ("IN-1.2 IN-2.3 IN-2.7.1 IN-3.3 IN-4.14 OU-2.1 OU-2.9", "`constrainsNumbersWithMinAndMax`（`size=-1`） — 整数（`long`）の下限 `0 以上` に合わない（メッセージ全体）"),
    ("IN-1.2 IN-2.2 IN-2.7.1 IN-3.4 IN-4.14 OU-2.1 OU-2.9", "`constrainsNumbersWithMinAndMax`（`rate=1.5`） — 10 進数の上限 `1 以下` に合わない（メッセージ全体）"),
    ("IN-1.2 IN-2.1 IN-2.7.2 IN-3.1 IN-4.13 IN-5.3 OU-1.1", "`constrainsStringWithPattern`（`code=ABC`） — 形 `[A-Z]{3}` に一致し、取り出せる"),
    ("IN-1.2 IN-2.1 IN-2.7.2 IN-3.1 IN-4.14 OU-2.1 OU-2.9", "`constrainsStringWithPattern`（`code=ABCD`） — 値の全体が一致しないので誤り（メッセージ全体）"),
    ("IN-1.1 IN-2.1 IN-2.7.3 IN-3.2 IN-4.13 IN-5.1 OU-1.1", "`constrainsWithCustomPredicate`（`port=8080`） — 独自の制約に合い、定数で取り出せる"),
    ("IN-1.1 IN-2.1 IN-2.7.3 IN-3.2 IN-4.14 OU-2.1 OU-2.9", "`constrainsWithCustomPredicate`（`port=0`） — 独自の制約 `1〜65535` に合わない（メッセージ全体）"),
    ("IN-1.2 IN-2.2 IN-2.4.8 IN-2.7.1 OU-3.1 OU-3.8", "`rejectsDefaultValueViolatingConstraint`（`integer(\"times\", 0, ...).min(1)`） — 省略時の値が下限に合わないので、定義できない（メッセージ全体）"),
    ("IN-2.2 IN-2.4.8 IN-2.7.3 OU-3.1 OU-3.8", "`rejectsDefaultValueViolatingConstraint`（`withConstraint`） — 省略時の値が独自の制約に合わないので、定義できない（メッセージ全体）"),
    ("IN-2.4.9 OU-3.2 OU-3.9", "`rejectsMisplacedConstraints`（先頭で `min()`） — 引数を加える前には付けられない（メッセージ全体）"),
    ("IN-1.2 IN-2.4.9 IN-3.1 OU-3.2 OU-3.9", "`rejectsMisplacedConstraints`（文字列に `max()`） — 整数・10 進数の引数だけに付けられる（メッセージ全体）"),
    ("IN-1.2 IN-2.4.9 IN-3.2 OU-3.2 OU-3.9", "`rejectsMisplacedConstraints`（整数に `matches()`） — 文字列の引数だけに付けられる（メッセージ全体）"),
    ("IN-1.2 IN-2.3 IN-2.6 IN-2.7.1 OU-5.8", "`keepsConstraintsWithOptionalAndSensitive`（定義） — `min(1000).optional().sensitive()` のあとも、制約 `1000 以上` が残り、任意になる"),
    ("IN-1.2 IN-2.3 IN-2.6 IN-2.7.1 IN-3.2 IN-4.14 OU-2.1 OU-2.8 OU-2.9", "`keepsConstraintsWithOptionalAndSensitive`（`pin=12`） — 秘密の値は、制約の誤りのメッセージにも出さない（メッセージ全体）"),
    ("IN-1.2 IN-2.1 IN-3.14 IN-4.15 IN-5.8 OU-1.1 OU-1.10", "`parsesCommaSeparatedList`（`files=a.txt,b.txt`・`files=a,,b`） — カンマで分けたリストを取り出し、`asMap()` は指定した文字列のまま。空の要素は空文字。リストは変更できない"),
    ("IN-1.2 IN-2.1 IN-3.14 IN-4.16 IN-5.8 OU-1.10", "`parsesCommaSeparatedList`（`files=`） — 空の値は空のリスト"),
    ("IN-1.2 IN-2.1 IN-3.2 IN-3.14 IN-4.15 IN-5.8 OU-1.1 OU-1.10", "`convertsEachListElement`（`ids=1,2,3`） — 要素ごとに整数に変換する"),
    ("IN-1.2 IN-2.1 IN-3.2 IN-3.14 IN-4.7 OU-2.1 OU-2.6", "`convertsEachListElement`（`ids=1,x`） — 変換できない要素があれば、型の名前 `整数,...` つきの解析の誤り（メッセージ全体）"),
    ("IN-1.2 IN-3.14 IN-5.7.3 IN-5.8 OU-4.1", "`convertsEachListElement`（`getList(\"ids\", STRING)`） — 定義と違う要素の型では取り出せない"),
    ("IN-1.2 IN-2.2 IN-3.9 IN-3.14 IN-4.6 IN-5.5 IN-5.8 OU-1.2 OU-1.5", "`formatsListDefaultValue`（`modes` を省略） — 省略時の値のリストを返し、`asMap()` は `full,dry-run` と書く"),
    ("IN-1.2 IN-2.3 IN-3.14 IN-4.6 IN-5.5 IN-5.8 OU-1.3 OU-1.4", "`formatsListDefaultValue`（`tags` を省略） — 省略時の値のないリストは空（`findList`）で、`asMap()` に入らない"),
    ("IN-1.2 IN-2.1 IN-2.7.4 IN-3.14 IN-4.13 IN-5.8 OU-1.1", "`constrainsListSize`（`files=a,b`） — 要素の数が上限ちょうどなら取り出せる"),
    ("IN-1.2 IN-2.1 IN-2.7.4 IN-3.14 IN-4.14 IN-4.16 OU-2.1 OU-2.9", "`constrainsListSize`（`files=`） — 要素 0 個は `要素 1 個以上` に合わない（メッセージ全体）"),
    ("IN-1.2 IN-2.1 IN-2.7.4 IN-3.14 IN-4.14 IN-4.15 OU-2.1 OU-2.9", "`constrainsListSize`（`files=a,b,c`） — 要素 3 個は `要素 2 個以下` に合わない（メッセージ全体）"),
    ("IN-1.2 IN-2.4.9 IN-3.1 OU-3.2 OU-3.9", "`constrainsListSize`（文字列に `minSize()`） — リストの引数だけに付けられる（メッセージ全体）"),
    ("IN-3.14 OU-5.9", "`sharesListTypePerElementType`（`listOf(STRING)`） — 同じ要素の型に同じインスタンスを返し、型の名前は `文字列,...`"),
    ("IN-2.4.11 IN-3.14 OU-3.1 OU-3.10", "`sharesListTypePerElementType`（`listOf(listOf(STRING))`） — リストの型を要素にはできない（メッセージ全体）"),
    ("IN-1.1 IN-2.1 IN-3.14 IN-4.15 IN-5.1 OU-1.1 OU-1.10", "`sharesListTypePerElementType`（定数 `files`） — `Argument<List<String>>` の定数で定義し、定数で取り出せる"),
    ("IN-1.3 IN-2.1 IN-3.13 IN-3.14 IN-4.1 OU-7.1 OU-7.2", "`listElementConverterReturningNullIsProgrammingError` — 要素の変換の関数が `null` を返すと、利用者の誤りではなく `IllegalStateException`"),
    ("IN-1.2 IN-2.1 IN-4.6 IN-9.1 OU-1.11", "`acceptsDryRun`（省略） — `dryRun()` は `false` で、`asMap()` に `dry-run=false`"),
    ("IN-1.2 IN-2.1 IN-4.1 IN-4.4 IN-9.1 OU-1.11", "`acceptsDryRun`（`dry-run=true`・`dry-run=FALSE`） — 指定どおりの真偽値（大文字と小文字を区別しない）"),
    ("IN-1.2 IN-2.1 IN-4.7 IN-9.1 OU-2.1 OU-2.6", "`acceptsDryRun`（`dry-run=yes`） — 真偽値でない値は解析の誤り（メッセージ全体）"),
    ("IN-1.2 IN-2.1 IN-9.2 OU-1.11", "`acceptsDryRun`（宣言なし・省略） — `dryRun()` は `false`"),
    ("IN-1.2 IN-2.1 IN-4.10 IN-9.2 OU-2.1 OU-2.3", "`acceptsDryRun`（宣言なし・`dry-run=true`） — 未定義の引数（メッセージ全体）"),
    ("IN-1.2 IN-2.4.10 OU-3.1 OU-3.4", "`reservesDryRun`（`bool(\"dry-run\", ...)`） — 予約した名前は `dryRun(...)` 以外では定義できない"),
    ("IN-2.4.1 IN-9.1 OU-3.1 OU-3.3", "`reservesDryRun`（`dryRun` を 2 回） — 重複（メッセージ全体）"),
    ("IN-1.1 IN-2.4.12 OU-3.11", "`rejectsNullWithNullPointerException`（`Argument` のコンストラクタ） — 名前・型・説明の `null` は、それぞれ `name`・`type`・`description`"),
    ("IN-1.1 IN-1.2 IN-2.2 IN-2.4.12 OU-3.11", "`rejectsNullWithNullPointerException`（省略時の値） — `Argument.optional` とビルダーの `string(name, null, ...)` の `null` は `defaultValue`"),
    ("IN-2.4.12 IN-3.10 OU-3.11", "`rejectsNullWithNullPointerException`（`ArgumentType.of`） — 表示名・変換の関数・書き方の関数の `null` は、それぞれ `displayName`・`parser`・`formatter`"),
    ("IN-2.4.12 IN-2.7.3 OU-3.11", "`rejectsNullWithNullPointerException`（`ArgumentConstraint`） — 説明・条件の `null` は、それぞれ `description`・`test`"),
    ("IN-2.4.9 IN-2.4.13 OU-3.12", "`matchesRejectsInvalidRegexFirst`（先頭で `matches(\"[\")`） — 直前の引数がないことより先に、正規表現の誤り"),
    ("IN-1.2 IN-2.4.9 IN-2.4.13 IN-3.2 OU-3.12", "`matchesRejectsInvalidRegexFirst`（整数に `matches(\"[\")`） — 型が違うことより先に、正規表現の誤り"),
]
mapping = []
for n, (marks, text) in enumerate(extra, start=63):
    cols[f"C{n:02d}"] = set(marks.split())
    mapping.append(f"- C{n:02d}: {text}")

head = """
# マトリクス型 PCL：`ArgumentSpecTest`（引数の仕様・解析・取り出し）

対象：`src/test/java/cherry/cli/core/argument/ArgumentSpecTest.java`
仕様：`cherry.cli.core.argument` の `ArgumentSpec`・`ArgumentSpecBuilder`・`Argument`・`ArgumentType`・`Arguments` の Javadoc、`README.md` の「サブコマンドの作り方」「実行識別名（`run-name`）」

サブコマンドの引数の仕様（`ArgumentSpec`）の組み立て、コマンドラインの `name=value` の解析と型の変換、解析した値の取り出し（`Arguments`）を確かめます。行は大項目（太字）と詳細項目（└）の階層に分け、◯ は詳細項目にだけ付けます。テストの前提は次のとおりです。

- 多くのテストは、次の仕様（`builder().add(...)` で定数を加えたもの）を使います：`file`（`STRING`・必須）、`output`（`STRING`・任意・値なし）、`encoding`（`CHARSET`・任意・`UTF-8`）、`limit`（`INTEGER`・任意・値なし）、`date`（`DATE`・任意・値なし）、`force`（`BOOLEAN`・任意・`false`）、`mode`（`enumOf(Mode)`・任意・`FULL`。`Mode` は `FULL`・`DRY_RUN`）
- ビルダーと型名のメソッドのテスト・実行識別名のテストは、それぞれのテストの中で仕様を組み立てます。
- 型名のメソッドのパラメータ化テスト（`typeCases()`）では、列挙型の省略時の値を `DRY_RUN`、10 進数の省略時の値を `1E+3` にしています（書き方の違いが出る値）。
"""
tail = """
## 2. 列（チェック項目）とJUnitテストの対応表

- C01: `parsesTypedValuesAndFillsDefaults`（`file=a=b.txt`） — 値に `=` を含む文字列を、最初の `=` より後ろのすべてとして受け取る
- C02: `parsesTypedValuesAndFillsDefaults`（`output` を省略） — 省略時の値のない引数は空
- C03: `parsesTypedValuesAndFillsDefaults`（`limit=10`） — 整数に変換する
- C04: `parsesTypedValuesAndFillsDefaults`（`date=2026-12-12`） — 日付に変換する
- C05: `parsesTypedValuesAndFillsDefaults`（`force=TRUE`） — 大文字の `TRUE` を真に変換する
- C06: `parsesTypedValuesAndFillsDefaults`（`mode=dry-run`） — ハイフン区切りの値を列挙定数 `DRY_RUN` に変換する
- C07: `parsesTypedValuesAndFillsDefaults`（`encoding=Shift_JIS`） — 文字コードに変換する
- C08: `fillsDefaults`（`file=`） — 空の値を空文字として受け取る
- C09: `fillsDefaults`（`encoding` を省略） — 省略時の値 `UTF-8`
- C10: `fillsDefaults`（`force` を省略） — 省略時の値 `false`
- C11: `fillsDefaults`（`mode` を省略） — 省略時の値 `FULL`
- C12: `fillsDefaults`（`limit` を省略） — 省略時の値のない引数は空
- C13: `fillsDefaults`（`asMap()`） — 値のある引数だけを返し、省略時の値はコマンドラインでの書き方（`UTF-8`・`full`）にする
- C14: `rejectsUnconvertibleValues`（`limit=ten`） — 整数に変換できない（メッセージ全体を確かめる）
- C15: `rejectsUnconvertibleValues`（`date=2026/12/12`） — 日付に変換できない（型の名前 `yyyy-MM-dd`）
- C16: `rejectsUnconvertibleValues`（`force=yes`） — 真偽値に変換できない（型の名前 `true|false`）
- C17: `rejectsUnconvertibleValues`（`mode=partial`） — 選択肢にない列挙値（型の名前 `full|dry-run`）
- C18: `rejectsUnconvertibleValues`（`encoding=no-such-charset`） — 文字コードに変換できない
- C19: `rejectsMalformed`（`file`） — `=` を含まない
- C20: `rejectsMalformed`（`=x`） — 名前が空
- C21: `rejectsUnknownDuplicateAndMissing`（`foo=1`） — 仕様にない名前
- C22: `rejectsUnknownDuplicateAndMissing`（`file=a`・`file=b`） — 同じ名前を 2 回
- C23: `rejectsUnknownDuplicateAndMissing`（引数なし） — 必須の引数がない
- C24: `rejectsUndeclaredLookup`（`find(other)`） — 仕様にない定義で取り出す
- C25: `rejectsUndeclaredLookup`（`find(sameNameOtherType)`） — 名前が同じで型の違う定義で取り出す
- C26: `rejectsUndeclaredLookup`（`get(OUTPUT)`） — 値のない引数を `get` で取り出す
- C27: `rejectsBadDefinitions`（必須に省略時の値） — 定義を作れない
- C28: `rejectsBadDefinitions`（名前 `--a`） — 定義を作れない
- C29: `buildsWithBuilder`（`build()` のあとの `add`） — 一連の流れ：`add(FILE).add(LIMIT)` で `build()` し、そのあと `add(OUTPUT)` する。先に作った仕様は 2 件のまま、作り直した仕様は 3 件で、どちらも加えた順に並ぶ
- C30: `buildsWithBuilder`（`limit=3`） — ビルダーで作った仕様で解析できる
- C31: `buildsWithBuilder`（空のビルダー） — 引数なしの仕様は `none()` と同じインスタンス
- C32: `buildsWithBuilder`（`add` で名前が重複） — 同じ名前を加えられない
- C33: `buildsWithTypeNamedMethods`（定義） — 型名のメソッドと `add` で加えた順に並び、`optional()` で任意になる
- C34: `buildsWithTypeNamedMethods`（`getString("file")`） — 文字列を取り出す
- C35: `buildsWithTypeNamedMethods`（`findString("output")`） — `optional()` で任意にした引数を省略すると空
- C36: `buildsWithTypeNamedMethods`（`getCharset("encoding")`） — 省略時の値 `UTF-8`
- C37: `buildsWithTypeNamedMethods`（`getInteger("limit")`） — 省略時の値 `100`
- C38: `buildsWithTypeNamedMethods`（`getLong("size")`） — `int` の範囲を超える整数
- C39: `buildsWithTypeNamedMethods`（`getDecimal("rate")`） — 省略時の値 `0.5`
- C40: `buildsWithTypeNamedMethods`（`getBoolean("force")`） — `force=true` を真に変換する
- C41: `buildsWithTypeNamedMethods`（`getDate`・`findDate("date")`） — 日付を `get`・`find` の両方で取り出す
- C42: `buildsWithTypeNamedMethods`（`getDateTime("at")`） — 日時に変換する
- C43: `buildsWithTypeNamedMethods`（`getEnum("mode", Mode.class)`） — `dry-run` を `DRY_RUN` に変換する
- C44: `buildsWithTypeNamedMethods`（引数なし） — 型名のメソッドで定義した必須の引数がない
- C45: `rejectsTypeMismatchAndUnknownNameInGetters`（`getInteger("file")`） — 文字列の引数を整数として取り出せない
- C46: `rejectsTypeMismatchAndUnknownNameInGetters`（`getString("nothing")`） — 仕様にない名前
- C47: `rejectsTypeMismatchAndUnknownNameInGetters`（`getEnum("limit", Mode.class)`） — 整数の引数を列挙型として取り出せない
- C48: `rejectsTypeMismatchAndUnknownNameInGetters`（`enumOf` の同一性） — 同じ列挙型に同じインスタンスを返す
- C49: `rejectsMisplacedOptional`（先頭で `optional()`） — 引数を加える前には呼べない
- C50: `rejectsMisplacedOptional`（省略時の値ありの直後） — 任意の引数には呼べない（メッセージに引数名）
- C51: `rejectsMisplacedOptional`（`optional()` の重ね掛け） — 2 回目は呼べない
- C52: `customTypeWithBuilder`（`get("p", percent)`） — 独自の型の省略時の値を、名前と型で取り出す
- C53: `customTypeWithBuilder`（`get("p", INTEGER)`） — 定義と違う型（同じ Java の型でも別の `ArgumentType`）では取り出せない
- C54: `acceptsRunName`（必須・`run-name=run-1`） — 宣言を報告し、値を取り出せる
- C55: `acceptsRunName`（必須・省略） — 必須の引数がない
- C56: `acceptsRunName`（必須・`run-name=a/b`） — `/` を含む値は実行識別名として解釈できない
- C57: `acceptsRunName`（必須・`run-name=`） — 空の値は解析の誤り
- C58: `acceptsRunName`（任意・省略） — 実行識別名は空
- C59: `acceptsRunName`（宣言なし） — 宣言なしを報告し、実行識別名は空
- C60: `acceptsRunName`（宣言なし・`run-name=run-1`） — 未定義の引数
- C61: `reservesRunName`（`string("run-name", ...)`） — 予約した名前は定義できない
- C62: `reservesRunName`（`runName` を 2 回） — 重複
@@EXTRA@@

## 3. 変換メモ・抜け漏れ/要確認事項

- 1 つの `@Test` に入っている独立した検証（取り出す引数ごと、`assertThatThrownBy` ごと）は、列を分けました。パラメータ化テストは、メソッドごとに 1 列にまとめ、確かめる値は対応表に書いています（すべての値で同じ条件と結果を確かめるため）。48 メソッドで 134 列です。`rejectsNullWithNullPointerException` は、`null` を渡す先の型ごとに 1 列にまとめています。`buildsWithBuilder` の C29 だけは、`build()` のあとに `add` する一連の流れなので 1 列にしています。
- 型名のメソッドとゲッターは、`typeCases()` の 9 つの型（`string`・`integer`・`longValue`・`decimal`・`bool`・`date`・`dateTime`・`charset`・`enumeration`）について、必須の形（C63）、省略時の値ありの形と、その書き方（C64）、`optional()`（C65）、変換できない値（C66）を確かめています。`string` は、どんな文字列も受け付けるので、変換できない値を確かめていません。
- 誤りが複数あるときは、引数を指定された順に調べて最初の誤りを報告し、必須の引数の欠落は、指定された引数に誤りがないときだけ報告します（`ArgumentSpec` の Javadoc）。C67〜C70 で確かめています。
- 省略時の値の書き方（`ArgumentType#format`）は、組み込みの型を C64 で、独自の型（書き方の関数なし・あり）を C73〜C76 で確かめています。使い方の表示に出すことは、【他クラス】`UsagePrinterTest` の `printsArgumentsWithFormattedDefaults` で確かめています。
- 階層ごとに見た偏り：
  - [値の取り出し方]：`get(name, type)`・`find(name, type)` を直接使う列は、独自の型（C52・C53・C75）だけで、どれも `get` です。`find(name, type)` を直接使う列はありません。型名のゲッターはこれへの委譲なので、C63〜C65 でも通っています。
- アサーションの弱い列：
  - C15〜C18・C21〜C23・C44・C55・C56・C60・C67〜C70・C72：メッセージだけで、例外の型（`ArgumentException`）を確かめていません（OU-2.1 に ◯ がありません）。メッセージの文言で `ArgumentSpec#parse` の誤りと判断できるので、組み合わせとしては足ります。
  - C20・C57：例外の型だけを確かめ、メッセージを確かめていません。
  - C27・C28・C47・C49・C51・C53：例外の型だけを確かめ、メッセージを確かめていません。
  - C22・C32・C62：重複のメッセージは「重複」を含むことだけを確かめ、引数名を確かめていません。
- 値の制約（`min`・`max`・`matches`・`withConstraint`）は、型に変換したあとの値を検査し、合わない値を引数の誤りにします（C91〜C106）。使い方に制約を出すことは【他クラス】`UsagePrinterTest` の `showsConstraints` で、事例の `hello`（`min(1)`）で使い方つきの誤りになることは、事例の `SampleApplicationTest` の `helloRejectsNonPositiveTimes` で確かめています。
- リストの引数（C107〜C121）は、カンマ区切りの値を要素ごとに変換します。使い方の表示（`<文字列,...>`）は【他クラス】`UsagePrinterTest` の `showsListArgument` で確かめています。
- 試しに動かす指定（C122〜C128）は、`run-name` と同じく予約した引数です。開始のログと、サブコマンドが受け取ることは【他クラス】`CliLauncherTest` の `dryRunIsPassedToSubcommandAndLogged` で確かめています。
- 秘密の値（`sensitive()`）は、記録（`asMap()`）と解析の誤りのメッセージに出さないことをここで確かめています。使い方の省略時の値に出さないことは【他クラス】`UsagePrinterTest` の `masksSensitiveDefaultValue` で、開始のログに出さないことは【他クラス】`CliLauncherTest` の `masksSensitiveArgumentsInLogs` で確かめています。
- このクラスでは ◯ が付かない行：ありません。
- 解析の誤りのときに使い方を標準エラーに出し、終了コード 8 にすることは、【他クラス】`CliLauncherTest` の `returnsErrorOnInvalidArguments`・`rejectsRunNameNotAcceptedOrInvalid` で確かめています。実行識別名を基盤の `ExecutionContext.RUN_NAME` に束縛することは、【他クラス】`CliLauncherTest` の `returnsWarningAndBindsFunctionIdAndRunName` で確かめています。
"""
tail = tail.replace("@@EXTRA@@", "\n".join(mapping))
emit(sys.argv[2], head, rows, cols, tail, expect_unmarked=[])
