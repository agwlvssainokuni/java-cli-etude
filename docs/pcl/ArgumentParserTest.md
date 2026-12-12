# マトリクス型 PCL：`ArgumentParserTest`（引数の解析）

対象：`src/test/java/cherry/cli/core/argument/ArgumentParserTest.java`
仕様：`cherry.cli.core.argument` の `ArgumentSpec`・`ArgumentSpecBuilder`・`Argument`・`ArgumentType`・`Arguments` の Javadoc、[仕様書](../specification.md) の 5 章

コマンドラインの `name=value` の解析（`ArgumentSpec#parse`）を確かめます：型の変換、省略時の値、誤りのメッセージとその報告の順、記録（`asMap()`）。行は大項目（太字）と詳細項目（└）の階層に分け、◯ は詳細項目にだけ付けます。テストの前提は次のとおりです。

- 多くのテストは、標準の仕様（`TestArguments.standardSpec()`）を使います：`file`（`STRING`・必須）、`output`（`STRING`・任意・値なし）、`encoding`（`CHARSET`・任意・`UTF-8`）、`limit`（`INTEGER`・任意・値なし）、`date`（`DATE`・任意・値なし）、`force`（`BOOLEAN`・任意・`false`）、`mode`（`enumOf(Mode)`・任意・`FULL`。`Mode` は `FULL`・`DRY_RUN`）
- そのほかのテストは、テストの中で仕様を組み立てます。

## 1. マトリクス型PCL

| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 | C27 | C28 | C29 | C30 | C31 | C32 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[引数の仕様の組み立て方]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ `builder().add(Argument)`（`Argument` の定数を加える） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |
| IN | IN-1.2 | └ ビルダーの型名のメソッド（`string`・`integer` など） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[引数の定義]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 必須 | ◯ |   |   |   |   |   |   | ◯ |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   | ◯ | ◯ | ◯ | ◯ |   |
| IN | IN-2.2 | └ 任意・省略時の値あり |   |   |   |   | ◯ | ◯ | ◯ |   | ◯ | ◯ | ◯ |   | ◯ |   |   | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ |   |
| IN | IN-2.3 | └ 任意・省略時の値なし（`Argument.optional` または `optional()`） |   | ◯ | ◯ | ◯ |   |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   | ◯ |
| IN | IN-3 | **[値の型（`ArgumentType`）]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ `STRING` | ◯ | ◯ |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ |   |
| IN | IN-3.2 | └ `INTEGER` |   |   | ◯ |   |   |   |   |   |   |   |   | ◯ |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.3 | └ `BOOLEAN` |   |   |   |   | ◯ |   |   |   |   | ◯ |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.4 | └ `DATE` |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.5 | └ `CHARSET` |   |   |   |   |   |   | ◯ |   | ◯ |   |   |   | ◯ |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.6 | └ `enumOf`（列挙型） |   |   |   |   |   | ◯ |   |   |   |   | ◯ |   | ◯ |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| IN | IN-4 | **[コマンドラインの引数（`parse` に渡す `name=value`）]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-4.1 | └ 正しい値を指定 |   |   | ◯ | ◯ |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ |   |
| IN | IN-4.2 | └ 値に `=` を含む（`file=a=b.txt`） | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-4.3 | └ 値が空（`file=`・`run-name=`） |   |   |   |   |   |   |   | ◯ |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-4.4 | └ 大文字と小文字が違う（`force=TRUE`） |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| IN | IN-4.5 | └ 列挙値をハイフン区切りで指定（`mode=dry-run`） |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| IN | IN-4.6 | └ 省略 |   | ◯ |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   | ◯ | ◯ | ◯ | ◯ |   |
| IN | IN-4.7 | └ 型に変換できない値 |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-4.8 | └ `=` を含まない（`file`） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-4.9 | └ 名前が空（`=x`） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-4.10 | └ 仕様にない名前 |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-4.11 | └ 同じ名前を 2 回 |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-4.12 | └ 列挙値を定数名の形で指定（アンダースコア区切り。`DRY_RUN`・`dry_run`） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| IN | IN-5 | **[値の取り出し方]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-5.1 | └ `get(Argument)` | ◯ |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-5.2 | └ `find(Argument)` |   | ◯ |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-5.3 | └ 型名のゲッター（`getString`・`findString` など） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| IN | IN-5.4 | └ `asMap()` |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ |   |
| IN | IN-6 | **[誤りが複数あるとき]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-6.1 | └ 未定義の引数のあとに、型に変換できない値 |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-6.2 | └ 型に変換できない値のあとに、未定義の引数 |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-6.3 | └ 型に変換できない値と、必須の引数の欠落 |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-6.4 | └ 未定義の引数と、必須の引数の欠落 |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-6.5 | └ 必須の引数が複数ない |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-1 | **[解析した値]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 指定した値を型に変換して返す | ◯ |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-1.2 | └ 省略時の値を返す |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.3 | └ 空を返す |   | ◯ |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.4 | └ `asMap()` は値のある引数だけを返す |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-1.5 | └ 省略時の値を、コマンドラインでの書き方の文字列にする（`asMap()`・`formattedDefaultValue()`。省略時の値がなければ空） |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.6 | └ `asMap()` は、指定した引数を指定した順に、続けて省略時の値を補った引数を定義した順に並べる |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-1.7 | └ `asMap()` は変更できない |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-2 | **[解析の誤り]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ `ArgumentException` になる |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   | ◯ | ◯ |   |   |   |   |   |   |   | ◯ | ◯ |   |   |   |
| OU | OU-2.2 | └ メッセージ：`name=value` の形で指定する |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.3 | └ メッセージ：未定義の引数（引数名） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   | ◯ |   |   | ◯ |   |   |   |   |   |
| OU | OU-2.4 | └ メッセージ：重複 |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.5 | └ メッセージ：必須の引数がない（引数名） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   | ◯ | ◯ |   |   |   |
| OU | OU-2.6 | └ メッセージ：型として解釈できない（引数名・型の名前・値） |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   | ◯ | ◯ |   |   |   |   |   |   |
| OU | OU-2.7 | └ メッセージ：欠けた必須の引数を、すべて定義した順に並べる |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-3 | **[報告する誤り]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ 先に指定された引数の誤りだけを報告する |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ |   |   |   |   |   |   |   |
| OU | OU-3.2 | └ 必須の引数の欠落より、指定された引数の誤りを報告する |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ |   |   |   |   |   |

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
- C24: `reportsFirstErrorInArgumentOrderThenMissing`（`foo=1`・`limit=ten`） — 先にある未定義の引数を報告する
- C25: `reportsFirstErrorInArgumentOrderThenMissing`（`limit=ten`・`foo=1`） — 先にある型の誤りを報告する
- C26: `reportsFirstErrorInArgumentOrderThenMissing`（`limit=ten`、`file` なし） — 必須の欠落より型の誤りを報告する
- C27: `reportsFirstErrorInArgumentOrderThenMissing`（`foo=1`、`file` なし） — 必須の欠落より未定義の引数を報告する
- C28: `reportsAllMissingRequiredInDefinitionOrder`（`c=x`） — 欠けた `a`・`b`・`d` を、定義した順に `a, b, d` と報告する（メッセージ全体）
- C29: `reportsAllMissingRequiredInDefinitionOrder`（`d=x`・`a=y`） — 指定した順に関わらず、欠けた `b` だけを報告する（メッセージ全体）
- C30: `asMapListsSpecifiedInGivenOrderThenDefaults`（並び） — `d=4`・`b=2` を指定した順に、続けて省略時の値の `a`・`c` を定義した順に並べる
- C31: `asMapListsSpecifiedInGivenOrderThenDefaults`（`put`） — 変更しようとすると `UnsupportedOperationException`
- C32: `enumIgnoresCaseAndSeparator`（`DRY_RUN`・`Dry-Run`・`dry_run`・`DRY-RUN`） — 大文字と小文字、ハイフンとアンダースコアの違う値を、どれも `DRY_RUN` に変換する

## 3. 変換メモ・抜け漏れ/要確認事項

- 1 つの `@Test` に入っている独立した検証は、列を分けました。パラメータ化テストは、メソッドごとに 1 列にまとめ、確かめる値は対応表に書いています。9 メソッドで 32 列です。
- 誤りが複数あるときは、引数を指定された順に調べて最初の誤りを報告し、必須の引数の欠落は、指定された引数に誤りがないときだけ報告します（仕様書 5.5）。`reportsFirstErrorInArgumentOrderThenMissing` と `reportsAllMissingRequiredInDefinitionOrder` で確かめています。
- 解析の誤りのときに使い方を標準エラーに出し、終了コード 8 にすることは、【他クラス】`SubCommandResolutionTest` の `returnsErrorOnInvalidArguments` で確かめています。
- アサーションの弱い列：
  - C15〜C18・C21〜C27：メッセージだけで、例外の型（`ArgumentException`）を確かめていません（OU-2.1 に ◯ がありません）。メッセージの文言で `ArgumentSpec#parse` の誤りと判断できるので、組み合わせとしては足ります。
  - C20：例外の型だけを確かめ、メッセージを確かめていません。
  - C22：重複のメッセージは「重複」を含むことだけを確かめ、引数名を確かめていません。
- このクラスでは ◯ が付かない行：ありません。
