# マトリクス型 PCL：`ArgumentConstraintTest`（値の制約）

対象：`src/test/java/cherry/cli/core/argument/ArgumentConstraintTest.java`
仕様：`cherry.cli.core.argument` の `ArgumentSpec`・`ArgumentSpecBuilder`・`Argument`・`ArgumentType`・`Arguments` の Javadoc、[仕様書](../specification.md) の 5 章

値の制約（`min`・`max`・`matches`・`minSize`・`maxSize`・`Argument#withConstraint`）を確かめます：型に変換したあとの値を検査し、合わない値を引数の誤りにすること、定義の誤り。行は大項目（太字）と詳細項目（└）の階層に分け、◯ は詳細項目にだけ付けます。テストの前提は次のとおりです。

- 各テストは、テストの中で仕様を組み立てます。

## 1. マトリクス型PCL

| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[引数の仕様の組み立て方]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ `builder().add(Argument)`（`Argument` の定数を加える） |   |   |   |   |   |   |   | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ ビルダーの型名のメソッド（`string`・`integer` など） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   | ◯ |   |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   | ◯ |
| IN | IN-2 | **[引数の定義]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 必須 |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |   | ◯ | ◯ | ◯ |   |   |   |
| IN | IN-2.2 | └ 任意・省略時の値あり | ◯ | ◯ | ◯ |   | ◯ |   |   |   |   | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.3 | └ 任意・省略時の値なし（`Argument.optional` または `optional()`） | ◯ |   |   | ◯ |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ |   |   |   |   |   |   |
| IN | IN-2.4 | └ 定義の誤り |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.4.1 | 　└ 省略時の値が制約に合わない |   |   |   |   |   |   |   |   |   | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.4.2 | 　└ 制約を付けられない（引数を加える前、型が違う） |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ |   |   |   |   |   | ◯ | ◯ | ◯ |
| IN | IN-2.4.3 | 　└ 誤った正規表現を `matches()` に渡す |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ |
| IN | IN-2.5 | └ 秘密の値（`sensitive()`） |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ |   |   |   |   |   |   |
| IN | IN-2.6 | └ 値の制約 |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.6.1 | 　└ 下限・上限（`min`・`max`） | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   | ◯ |   |   |   |   | ◯ | ◯ |   |   |   |   |   |   |
| IN | IN-2.6.2 | 　└ 形（`matches`） |   |   |   |   |   | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.6.3 | 　└ 独自の制約（`Argument#withConstraint`） |   |   |   |   |   |   |   | ◯ | ◯ |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.6.4 | 　└ 要素の数（`minSize`・`maxSize`） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ |   |   |   |
| IN | IN-3 | **[値の型（`ArgumentType`）]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ `STRING` |   |   |   |   |   | ◯ | ◯ |   |   |   |   |   | ◯ |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-3.2 | └ `INTEGER` | ◯ | ◯ | ◯ |   |   |   |   | ◯ | ◯ |   |   |   |   | ◯ |   | ◯ |   |   |   |   |   | ◯ |
| IN | IN-3.3 | └ `LONG` | ◯ |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.4 | └ `DECIMAL` | ◯ |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.5 | └ リストの型（`listOf`・`list`。要素は文字列・整数・列挙型） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ |   |   |   |
| IN | IN-4 | **[コマンドラインの引数（`parse` に渡す `name=value`）]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-4.1 | └ 制約に合う値（境界の値を含む） | ◯ |   |   |   |   | ◯ |   | ◯ |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-4.2 | └ 制約に合わない値 |   | ◯ | ◯ | ◯ | ◯ |   | ◯ |   | ◯ |   |   |   |   |   |   | ◯ |   | ◯ | ◯ |   |   |   |
| IN | IN-4.3 | └ カンマ区切りの複数の値（空の要素を含む） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-4.4 | └ 空の値（`files=`） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-5 | **[値の取り出し方]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-5.1 | └ `get(Argument)` |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-5.2 | └ 型名のゲッター（`getString`・`findString` など） | ◯ |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-5.3 | └ `getList`・`findList`（リスト） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-1 | **[解析した値]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 指定した値を型に変換して返す | ◯ |   |   |   |   | ◯ |   | ◯ |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-2 | **[解析の誤り]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ `ArgumentException` になる |   | ◯ | ◯ | ◯ | ◯ |   | ◯ |   | ◯ |   |   |   |   |   |   | ◯ |   | ◯ | ◯ |   |   |   |
| OU | OU-2.2 | └ メッセージ：秘密の値は、値を出さない |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-2.3 | └ メッセージ：条件（制約の説明）に合わない（引数名・値） |   | ◯ | ◯ | ◯ | ◯ |   | ◯ |   | ◯ |   |   |   |   |   |   | ◯ |   | ◯ | ◯ |   |   |   |
| OU | OU-3 | **[定義の誤り]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ `IllegalArgumentException` になる |   |   |   |   |   |   |   |   |   | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.2 | └ `IllegalStateException` になる（`optional()` の誤り） |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ |   |   |   |   |   | ◯ |   |   |
| OU | OU-3.3 | └ メッセージ：省略時の値が条件に合わない（引数名・制約の説明） |   |   |   |   |   |   |   |   |   | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.4 | └ メッセージ：制約を付けられない（メソッド名・引数名） |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ |   |   |   |   |   | ◯ |   |   |
| OU | OU-3.5 | └ `PatternSyntaxException` になる（直前の引数がない・型が違うより先） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ |
| OU | OU-4 | **[仕様の内容]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-4.1 | └ 制約は、`optional()`・`sensitive()` のあとも残る |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |

## 2. 列（チェック項目）とJUnitテストの対応表

- C01: `constrainsNumbersWithMinAndMax`（`times=10`・`size=0`・`rate=1`） — 境界の値は制約に合い、取り出せる
- C02: `constrainsNumbersWithMinAndMax`（`times=0`） — 下限 `1 以上` に合わない（メッセージ全体）
- C03: `constrainsNumbersWithMinAndMax`（`times=11`） — 上限 `10 以下` に合わない（メッセージ全体）
- C04: `constrainsNumbersWithMinAndMax`（`size=-1`） — 整数（`long`）の下限 `0 以上` に合わない（メッセージ全体）
- C05: `constrainsNumbersWithMinAndMax`（`rate=1.5`） — 10 進数の上限 `1 以下` に合わない（メッセージ全体）
- C06: `constrainsStringWithPattern`（`code=ABC`） — 形 `[A-Z]{3}` に一致し、取り出せる
- C07: `constrainsStringWithPattern`（`code=ABCD`） — 値の全体が一致しないので誤り（メッセージ全体）
- C08: `constrainsWithCustomPredicate`（`port=8080`） — 独自の制約に合い、定数で取り出せる
- C09: `constrainsWithCustomPredicate`（`port=0`） — 独自の制約 `1〜65535` に合わない（メッセージ全体）
- C10: `rejectsDefaultValueViolatingConstraint`（`integer("times", 0, ...).min(1)`） — 省略時の値が下限に合わないので、定義できない（メッセージ全体）
- C11: `rejectsDefaultValueViolatingConstraint`（`withConstraint`） — 省略時の値が独自の制約に合わないので、定義できない（メッセージ全体）
- C12: `rejectsMisplacedConstraints`（先頭で `min()`） — 引数を加える前には付けられない（メッセージ全体）
- C13: `rejectsMisplacedConstraints`（文字列に `max()`） — 整数・10 進数の引数だけに付けられる（メッセージ全体）
- C14: `rejectsMisplacedConstraints`（整数に `matches()`） — 文字列の引数だけに付けられる（メッセージ全体）
- C15: `keepsConstraintsWithOptionalAndSensitive`（定義） — `min(1000).optional().sensitive()` のあとも、制約 `1000 以上` が残り、任意になる
- C16: `keepsConstraintsWithOptionalAndSensitive`（`pin=12`） — 秘密の値は、制約の誤りのメッセージにも出さない（メッセージ全体）
- C17: `constrainsListSize`（`files=a,b`） — 要素の数が上限ちょうどなら取り出せる
- C18: `constrainsListSize`（`files=`） — 要素 0 個は `要素 1 個以上` に合わない（メッセージ全体）
- C19: `constrainsListSize`（`files=a,b,c`） — 要素 3 個は `要素 2 個以下` に合わない（メッセージ全体）
- C20: `constrainsListSize`（文字列に `minSize()`） — リストの引数だけに付けられる（メッセージ全体）
- C21: `matchesRejectsInvalidRegexFirst`（先頭で `matches("[")`） — 直前の引数がないことより先に、正規表現の誤り
- C22: `matchesRejectsInvalidRegexFirst`（整数に `matches("[")`） — 型が違うことより先に、正規表現の誤り

## 3. 変換メモ・抜け漏れ/要確認事項

- 1 つの `@Test` に入っている独立した検証は、列を分けました。パラメータ化テストは、メソッドごとに 1 列にまとめ、確かめる値は対応表に書いています。8 メソッドで 22 列です。
- 使い方に制約を出すことは【他クラス】`UsagePrinterTest` の `showsConstraints` で、事例の `hello`（`min(1)`）で使い方つきの誤りになることは、事例の `SampleApplicationTest` の `helloRejectsNonPositiveTimes` で確かめています。
- このクラスでは ◯ が付かない行：ありません。
