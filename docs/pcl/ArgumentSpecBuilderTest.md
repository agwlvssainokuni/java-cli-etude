# マトリクス型 PCL：`ArgumentSpecBuilderTest`（引数の仕様の組み立て）

対象：`src/test/java/cherry/cli/core/argument/ArgumentSpecBuilderTest.java`
仕様：`cherry.cli.core.argument` の `ArgumentSpec`・`ArgumentSpecBuilder`・`Argument`・`ArgumentType`・`Arguments` の Javadoc、[仕様書](../specification.md) の 5 章

引数の仕様の組み立て（`ArgumentSpecBuilder`・`Argument`）を確かめます：定義の誤り、型名のメソッドと型名のゲッター、`optional()`、引数名の規則、`null` を渡したとき。行は大項目（太字）と詳細項目（└）の階層に分け、◯ は詳細項目にだけ付けます。テストの前提は次のとおりです。

- 各テストは、テストの中で仕様を組み立てます（定数 `FILE`・`OUTPUT`・`LIMIT` は `TestArguments` のもの）。
- 型名のメソッドのパラメータ化テスト（`typeCases()`）は、9 つの型（`string`・`integer`・`longValue`・`decimal`・`bool`・`date`・`dateTime`・`charset`・`enumeration`）を対象にし、列挙型の省略時の値を `DRY_RUN`、10 進数の省略時の値を `1E+3` にしています（書き方の違いが出る値）。

## 1. マトリクス型PCL

| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 | C27 | C28 | C29 | C30 | C31 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[引数の仕様の組み立て方]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ `builder().add(Argument)`（`Argument` の定数を加える） |   |   | ◯ | ◯ |   | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ |   |   |
| IN | IN-1.2 | └ ビルダーの型名のメソッド（`string`・`integer` など） |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   | ◯ |   |   |
| IN | IN-1.3 | └ 引数を加えずに `build()` |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2 | **[引数の定義]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 必須 |   |   |   |   |   |   | ◯ | ◯ |   |   |   |   |   |   |   |   |   | ◯ |   |   |   | ◯ |   |   | ◯ | ◯ |   |   |   |   |   |
| IN | IN-2.2 | └ 任意・省略時の値あり |   |   |   |   |   |   | ◯ |   |   | ◯ | ◯ |   | ◯ | ◯ |   |   | ◯ |   |   |   |   |   | ◯ |   |   |   |   |   | ◯ |   |   |
| IN | IN-2.3 | └ 任意・省略時の値なし（`Argument.optional` または `optional()`） |   |   |   | ◯ |   |   | ◯ |   | ◯ |   |   | ◯ |   |   | ◯ | ◯ |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-2.4 | └ 定義の誤り |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.4.1 | 　└ 同じ名前を 2 回（`add`・`runName`） |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.4.2 | 　└ 必須の引数に省略時の値 | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.4.3 | 　└ 名前が規則に合わない（`--a`・空・数字や記号で始まる・空白・`=`・英字以外の文字） |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-2.4.4 | 　└ 引数を加える前に `optional()` |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.4.5 | 　└ 必須でない引数の直後に `optional()`（省略時の値あり・`optional()` の重ね掛け） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.4.6 | 　└ `null` を渡す（定義の名前・型・説明、省略時の値、型の表示名・関数、制約の説明・条件） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2.5 | └ 規則に合う名前（英字で始まり、英数字・`.`・`_`・`-` からなる） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-2.6 | └ 値の制約 |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.6.1 | 　└ 独自の制約（`Argument#withConstraint`） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| IN | IN-3 | **[値の型（`ArgumentType`）]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ `STRING` |   |   |   |   |   |   |   | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ |   | ◯ |   |   |   |   |   |
| IN | IN-3.2 | └ `INTEGER` |   |   |   | ◯ |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |
| IN | IN-3.3 | └ `LONG` |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |
| IN | IN-3.4 | └ `DECIMAL` |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |
| IN | IN-3.5 | └ `BOOLEAN` |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |
| IN | IN-3.6 | └ `DATE` |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |
| IN | IN-3.7 | └ `DATE_TIME` |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |
| IN | IN-3.8 | └ `CHARSET` |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |
| IN | IN-3.9 | └ `enumOf`（列挙型） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |
| IN | IN-3.10 | └ `ArgumentType.of`（独自の型） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-4 | **[コマンドラインの引数（`parse` に渡す `name=value`）]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-4.1 | └ 正しい値を指定 |   |   |   | ◯ |   |   |   | ◯ |   |   |   | ◯ |   | ◯ | ◯ | ◯ |   |   |   |   |   | ◯ |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-4.2 | └ 列挙値をハイフン区切りで指定（`mode=dry-run`） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-4.3 | └ 省略 |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ |   | ◯ |   |   |   |   | ◯ |   |   |   |   | ◯ | ◯ |   |   |   |   |   |   |   |
| IN | IN-4.4 | └ 型に変換できない値 |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-5 | **[値の取り出し方]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-5.1 | └ `get(Argument)` |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-5.2 | └ 型名のゲッター（`getString`・`findString` など） |   |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   | ◯ | ◯ | ◯ |   | ◯ |   |   |   |   |   |
| IN | IN-5.3 | └ `asMap()` |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-6 | **[ビルダーの状態]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-6.1 | └ `build()` のあとに `add` |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1 | **[解析した値]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 指定した値を型に変換して返す |   |   |   | ◯ |   |   |   | ◯ |   |   |   | ◯ |   | ◯ | ◯ | ◯ | ◯ |   |   |   |   | ◯ |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-1.2 | └ 省略時の値を返す |   |   |   |   |   |   |   |   |   | ◯ | ◯ |   | ◯ |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-1.3 | └ 空を返す |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-1.4 | └ 省略時の値を、コマンドラインでの書き方の文字列にする（`asMap()`・`formattedDefaultValue()`。省略時の値がなければ空） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-1.5 | └ 書き方の文字列を、もう一度解析できる |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-2 | **[解析の誤り]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ `ArgumentException` になる |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-2.2 | └ メッセージ：必須の引数がない（引数名） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.3 | └ メッセージ：型として解釈できない（引数名・型の名前・値） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-3 | **[定義の誤り]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ `IllegalArgumentException` になる | ◯ | ◯ |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-3.2 | └ `IllegalStateException` になる（`optional()` の誤り） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.3 | └ メッセージ：重複 |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.4 | └ メッセージ：引数名（`optional()` の誤り） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.5 | └ メッセージ：名前が規則に合わない（引数名） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-3.6 | └ `NullPointerException` になる（メッセージは引数名） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ |
| OU | OU-4 | **[仕様の内容]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-4.1 | └ 引数を加えた順に並ぶ |   |   | ◯ |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-4.2 | └ 必須・任意が定義どおり（`optional()` で任意になる） |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |
| OU | OU-4.3 | └ `build()` で作った仕様は、あとの `add` の影響を受けない |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-4.4 | └ `ArgumentSpec.none()` と同じインスタンス |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |

## 2. 列（チェック項目）とJUnitテストの対応表

- C01: `rejectsBadDefinitions`（必須に省略時の値） — 定義を作れない
- C02: `rejectsBadDefinitions`（名前 `--a`） — 定義を作れない
- C03: `buildsWithBuilder`（`build()` のあとの `add`） — 一連の流れ：`add(FILE).add(LIMIT)` で `build()` し、そのあと `add(OUTPUT)` する。先に作った仕様は 2 件のまま、作り直した仕様は 3 件で、どちらも加えた順に並ぶ
- C04: `buildsWithBuilder`（`limit=3`） — ビルダーで作った仕様で解析できる
- C05: `buildsWithBuilder`（空のビルダー） — 引数なしの仕様は `none()` と同じインスタンス
- C06: `buildsWithBuilder`（`add` で名前が重複） — 同じ名前を加えられない
- C07: `buildsWithTypeNamedMethods`（定義） — 型名のメソッドと `add` で加えた順に並び、`optional()` で任意になる
- C08: `buildsWithTypeNamedMethods`（`getString("file")`） — 文字列を取り出す
- C09: `buildsWithTypeNamedMethods`（`findString("output")`） — `optional()` で任意にした引数を省略すると空
- C10: `buildsWithTypeNamedMethods`（`getCharset("encoding")`） — 省略時の値 `UTF-8`
- C11: `buildsWithTypeNamedMethods`（`getInteger("limit")`） — 省略時の値 `100`
- C12: `buildsWithTypeNamedMethods`（`getLong("size")`） — `int` の範囲を超える整数
- C13: `buildsWithTypeNamedMethods`（`getDecimal("rate")`） — 省略時の値 `0.5`
- C14: `buildsWithTypeNamedMethods`（`getBoolean("force")`） — `force=true` を真に変換する
- C15: `buildsWithTypeNamedMethods`（`getDate`・`findDate("date")`） — 日付を `get`・`find` の両方で取り出す
- C16: `buildsWithTypeNamedMethods`（`getDateTime("at")`） — 日時に変換する
- C17: `buildsWithTypeNamedMethods`（`getEnum("mode", Mode.class)`） — `dry-run` を `DRY_RUN` に変換する
- C18: `buildsWithTypeNamedMethods`（引数なし） — 型名のメソッドで定義した必須の引数がない
- C19: `rejectsMisplacedOptional`（先頭で `optional()`） — 引数を加える前には呼べない
- C20: `rejectsMisplacedOptional`（省略時の値ありの直後） — 任意の引数には呼べない（メッセージに引数名）
- C21: `rejectsMisplacedOptional`（`optional()` の重ね掛け） — 2 回目は呼べない
- C22: `typeNamedRequiredForm`（`typeCases()` の 9 つの型） — 必須の形 `xxx(name, desc)` で定義し、正しい値を `get`・`find` の両方で取り出す（`abc`・`-12`・`10000000000`・`1.50`・`false`・`2026-12-12`・`2026-12-12T09:30:00`・`Shift_JIS`・`full`）
- C23: `typeNamedDefaultForm`（9 つの型） — 省略時の値ありの形で定義し、省略時の値を `get`・`find` の両方で取り出す。`asMap()` と `formattedDefaultValue()` は書き方を返し、その文字列をもう一度解析できる（`d`・`7`・`7`・`1E+3` を `1000`・`true`・`2000-01-01`・`2000-01-01T00:00`・`UTF-8`・`DRY_RUN` を `dry-run`）
- C24: `typeNamedOptionalForm`（9 つの型） — 必須の形に `optional()` を付け、省略すると `find` が空
- C25: `typeNamedRejectsInvalidValue`（`string` を除く 8 つの型） — 変換できない値は、型の名前つきの解析の誤り（メッセージ全体）（`1.5`・`1e3`・`abc`・`0`・`2026-13-01`・`2026-12-12`（時刻なし）・`no-such-charset`・`partial`）
- C26: `acceptsArgumentNames`（`a`・`A1`・`a.b_c-1`・`x-`） — 規則に合う名前で定義し、`<名前>=v` を取り出せる
- C27: `rejectsArgumentNames`（空文字・`1st`・`-a`・`.a`・`_a`・`a b`・`a=b`・`引数`） — 空、数字や記号で始まる、空白・`=`・英字以外の文字を含む名前は定義できない（メッセージ全体）
- C28: `rejectsNullWithNullPointerException`（`Argument` のコンストラクタ） — 名前・型・説明の `null` は、それぞれ `name`・`type`・`description`
- C29: `rejectsNullWithNullPointerException`（省略時の値） — `Argument.optional` とビルダーの `string(name, null, ...)` の `null` は `defaultValue`
- C30: `rejectsNullWithNullPointerException`（`ArgumentType.of`） — 表示名・変換の関数・書き方の関数の `null` は、それぞれ `displayName`・`parser`・`formatter`
- C31: `rejectsNullWithNullPointerException`（`ArgumentConstraint`） — 説明・条件の `null` は、それぞれ `description`・`test`

## 3. 変換メモ・抜け漏れ/要確認事項

- 1 つの `@Test` に入っている独立した検証は、列を分けました。パラメータ化テストは、メソッドごとに 1 列にまとめ、確かめる値は対応表に書いています。11 メソッドで 31 列です。
- `buildsWithBuilder` の `build()` のあとの `add` は、一連の流れなので 1 列にしています。`rejectsNullWithNullPointerException` は、`null` を渡す先の型ごとに 1 列にまとめています。
- 型名のメソッドとゲッターは、必須の形・省略時の値ありの形とその書き方・`optional()`・変換できない値を、`typeCases()` の型について確かめています。`string` は、どんな文字列も受け付けるので、変換できない値を確かめていません。
- アサーションの弱い列：
  - C18：メッセージだけで、例外の型（`ArgumentException`）を確かめていません（OU-2.1 に ◯ がありません）。メッセージの文言で `ArgumentSpec#parse` の誤りと判断できるので、組み合わせとしては足ります。
  - C01・C02・C19・C21：例外の型だけを確かめ、メッセージを確かめていません。
  - C06：重複のメッセージは「重複」を含むことだけを確かめ、引数名を確かめていません。
- このクラスでは ◯ が付かない行：ありません。
