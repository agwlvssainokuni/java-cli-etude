# マトリクス型 PCL：`ArgumentTypeTest`（値の型）

対象：`src/test/java/cherry/cli/core/argument/ArgumentTypeTest.java`
仕様：`cherry.cli.core.argument` の `ArgumentSpec`・`ArgumentSpecBuilder`・`Argument`・`ArgumentType`・`Arguments` の Javadoc、[仕様書](../specification.md) の 5 章

値の型（`ArgumentType`）を確かめます：独自の型とその書き方、変換の関数が `null` を返したとき（プログラムの誤り）、リストの型。行は大項目（太字）と詳細項目（└）の階層に分け、◯ は詳細項目にだけ付けます。テストの前提は次のとおりです。

- 各テストは、テストの中で型と仕様を組み立てます。

## 1. マトリクス型PCL

| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[引数の仕様の組み立て方]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ `builder().add(Argument)`（`Argument` の定数を加える） |   |   | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-1.2 | └ ビルダーの型名のメソッド（`string`・`integer` など） |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |
| IN | IN-1.3 | └ ビルダーの `argument(name, type, ...)`（独自の型） | ◯ | ◯ |   |   | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-2 | **[引数の定義]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 必須 |   |   | ◯ | ◯ |   |   |   |   | ◯ |   | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   | ◯ | ◯ |   |
| IN | IN-2.2 | └ 任意・省略時の値あり | ◯ |   |   |   | ◯ | ◯ |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-2.3 | └ 任意・省略時の値なし（`Argument.optional` または `optional()`） |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-2.4 | └ 定義の誤り |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.4.1 | 　└ リストの型を要素にする（`listOf(listOf(...))`） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-3 | **[値の型（`ArgumentType`）]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ `INTEGER` |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ |   |   |   |   |   |   |   | ◯ |
| IN | IN-3.2 | └ `enumOf`（列挙型） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   | ◯ |
| IN | IN-3.3 | └ `ArgumentType.of`（独自の型） | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.4 | └ `ArgumentType.of` に書き方の関数を渡す（独自の型） |   |   |   |   |   | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.5 | └ `ArgumentType.of` の変換の関数が `null` を返す（プログラムの誤り） |   |   |   |   |   |   |   |   | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-3.6 | └ リストの型（`listOf`・`list`。要素は文字列・整数・列挙型） |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-4 | **[コマンドラインの引数（`parse` に渡す `name=value`）]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-4.1 | └ 正しい値を指定 |   |   | ◯ |   |   |   | ◯ |   | ◯ |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-4.2 | └ 省略 | ◯ |   |   |   | ◯ | ◯ |   | ◯ |   |   |   |   |   |   |   | ◯ | ◯ |   |   |   |   |   |
| IN | IN-4.3 | └ 型に変換できない値 |   |   |   | ◯ |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-4.4 | └ カンマ区切りの複数の値（空の要素を含む） |   |   |   |   |   |   |   |   |   |   | ◯ |   | ◯ |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-4.5 | └ 空の値（`files=`） |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-5 | **[値の取り出し方]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-5.1 | └ `get(Argument)` |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-5.2 | └ `get(name, type)` | ◯ |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-5.3 | └ `asMap()` |   |   |   |   | ◯ | ◯ |   | ◯ |   |   |   |   |   |   |   | ◯ | ◯ |   |   |   |   |   |
| IN | IN-5.4 | └ 取り出しの誤り |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-5.4.1 | 　└ 定義と違う型で取り出す |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-5.5 | └ `getList`・`findList`（リスト） |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ |   | ◯ | ◯ | ◯ |   |   |   |   |   |
| IN | IN-5.6 | └ `ArgumentType#parse` を直接呼ぶ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[解析した値]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 指定した値を型に変換して返す |   |   | ◯ |   |   |   | ◯ |   |   |   | ◯ |   | ◯ |   |   |   |   |   |   | ◯ |   | ◯ |
| OU | OU-1.2 | └ 省略時の値を返す | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-1.3 | └ 空を返す |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-1.4 | └ `asMap()` は値のある引数だけを返す |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-1.5 | └ 省略時の値を、コマンドラインでの書き方の文字列にする（`asMap()`・`formattedDefaultValue()`。省略時の値がなければ空） |   |   |   |   | ◯ | ◯ |   | ◯ |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-1.6 | └ リストは、要素ごとに変換した変更できないリスト（空の値は空のリスト、空の要素は空文字） |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-2 | **[解析の誤り]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ `ArgumentException` になる |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-2.2 | └ メッセージ：型として解釈できない（引数名・型の名前・値） |   |   |   | ◯ |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-3 | **[定義の誤り]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ `IllegalArgumentException` になる |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| OU | OU-3.2 | └ メッセージ：リストの型を要素にできない（型の名前） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| OU | OU-4 | **[取り出しの誤り]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-4.1 | └ `IllegalArgumentException` になる |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-5 | **[仕様の内容]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-5.1 | └ `listOf` は同じ要素の型に同じインスタンスを返し、型の名前は `<要素の型の名前>,...` |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-6 | **[プログラムの誤り]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-6.1 | └ `IllegalStateException` になる（利用者の誤りの `ArgumentException` にしない） |   |   |   |   |   |   |   |   | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-6.2 | └ メッセージ：引数名と、型の名前（`null` を返したこと） |   |   |   |   |   |   |   |   | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   | ◯ |   |

## 2. 列（チェック項目）とJUnitテストの対応表

- C01: `customTypeWithBuilder`（`get("p", percent)`） — 独自の型の省略時の値を、名前と型で取り出す
- C02: `customTypeWithBuilder`（`get("p", INTEGER)`） — 定義と違う型（同じ Java の型でも別の `ArgumentType`）では取り出せない
- C03: `customType`（`port=8080`） — 独自の型で変換する
- C04: `customType`（`port=0`） — 独自の型の変換の関数が投げた例外を、型の名前つきの解析の誤りにする
- C05: `customTypeFormatsDefaultValue`（`a`：書き方の関数なし） — 省略時の値 `50` を `String.valueOf` で `50` と書く
- C06: `customTypeFormatsDefaultValue`（`b`：書き方の関数あり） — 省略時の値 `50` を、渡した関数で `50%` と書く
- C07: `customTypeFormatsDefaultValue`（`b=50%`） — 書き方の文字列を、独自の型の変換の関数で読む
- C08: `customTypeFormatsDefaultValue`（`c`：省略時の値なし） — `asMap()` に入らず、`formattedDefaultValue()` は空
- C09: `converterReturningNullIsProgrammingError`（`parse`） — 解析は、引数名つきの `IllegalStateException` にし、原因に型の名前を出す
- C10: `converterReturningNullIsProgrammingError`（`ArgumentType#parse`） — 型の変換そのものも `IllegalStateException` にする
- C11: `parsesCommaSeparatedList`（`files=a.txt,b.txt`・`files=a,,b`） — カンマで分けたリストを取り出し、`asMap()` は指定した文字列のまま。空の要素は空文字。リストは変更できない
- C12: `parsesCommaSeparatedList`（`files=`） — 空の値は空のリスト
- C13: `convertsEachListElement`（`ids=1,2,3`） — 要素ごとに整数に変換する
- C14: `convertsEachListElement`（`ids=1,x`） — 変換できない要素があれば、型の名前 `整数,...` つきの解析の誤り（メッセージ全体）
- C15: `convertsEachListElement`（`getList("ids", STRING)`） — 定義と違う要素の型では取り出せない
- C16: `formatsListDefaultValue`（`modes` を省略） — 省略時の値のリストを返し、`asMap()` は `full,dry-run` と書く
- C17: `formatsListDefaultValue`（`tags` を省略） — 省略時の値のないリストは空（`findList`）で、`asMap()` に入らない
- C18: `sharesListTypePerElementType`（`listOf(STRING)`） — 同じ要素の型に同じインスタンスを返し、型の名前は `文字列,...`
- C19: `sharesListTypePerElementType`（`listOf(listOf(STRING))`） — リストの型を要素にはできない（メッセージ全体）
- C20: `sharesListTypePerElementType`（定数 `files`） — `Argument<List<String>>` の定数で定義し、定数で取り出せる
- C21: `listElementConverterReturningNullIsProgrammingError` — 要素の変換の関数が `null` を返すと、利用者の誤りではなく `IllegalStateException`
- C22: `parseReturnsConvertedValue` — 型の変換を直接呼ぶと、変換した値を返す（`INTEGER` の `12`、列挙型の `dry-run`、リストの `a,b`）

## 3. 変換メモ・抜け漏れ/要確認事項

- 1 つの `@Test` に入っている独立した検証は、列を分けました。パラメータ化テストは、メソッドごとに 1 列にまとめ、確かめる値は対応表に書いています。10 メソッドで 22 列です。
- 組み込みの型の変換と書き方は、【他クラス】`ArgumentSpecBuilderTest` の型名のメソッドのパラメータ化テストで確かめています。
- リストの使い方の表示（`<文字列,...>`）は【他クラス】`UsagePrinterTest` の `showsListArgument` で確かめています。
- アサーションの弱い列：
  - C04：メッセージだけで、例外の型（`ArgumentException`）を確かめていません（OU-2.1 に ◯ がありません）。メッセージの文言で `ArgumentSpec#parse` の誤りと判断できるので、組み合わせとしては足ります。
  - C02：例外の型だけを確かめ、メッセージを確かめていません。
- このクラスでは ◯ が付かない行：ありません。
