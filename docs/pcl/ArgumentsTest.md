# マトリクス型 PCL：`ArgumentsTest`（解析した値の取り出し）

対象：`src/test/java/cherry/cli/core/argument/ArgumentsTest.java`
仕様：`cherry.cli.core.argument` の `ArgumentSpec`・`ArgumentSpecBuilder`・`Argument`・`ArgumentType`・`Arguments` の Javadoc、[仕様書](../specification.md) の 5 章

解析した値の取り出し（`Arguments`）の誤りを確かめます：仕様にない定義・名前、定義と違う型、値のない引数の `get`。行は大項目（太字）と詳細項目（└）の階層に分け、◯ は詳細項目にだけ付けます。テストの前提は次のとおりです。

- 多くのテストは、標準の仕様（`TestArguments.standardSpec()`）を使います：`file`（`STRING`・必須）、`output`（`STRING`・任意・値なし）、`encoding`（`CHARSET`・任意・`UTF-8`）、`limit`（`INTEGER`・任意・値なし）、`date`（`DATE`・任意・値なし）、`force`（`BOOLEAN`・任意・`false`）、`mode`（`enumOf(Mode)`・任意・`FULL`。`Mode` は `FULL`・`DRY_RUN`）
- 型名のゲッターのテストは、テストの中で仕様を組み立てます。

## 1. マトリクス型PCL

| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[引数の仕様の組み立て方]** |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ `builder().add(Argument)`（`Argument` の定数を加える） | ◯ | ◯ | ◯ |   |   |   |   |   |
| IN | IN-1.2 | └ ビルダーの型名のメソッド（`string`・`integer` など） |   |   |   | ◯ | ◯ | ◯ |   | ◯ |
| IN | IN-2 | **[引数の定義]** |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 任意・省略時の値なし（`Argument.optional` または `optional()`） |   |   | ◯ |   |   |   |   | ◯ |
| IN | IN-3 | **[値の型（`ArgumentType`）]** |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ `STRING` |   |   |   |   |   |   |   | ◯ |
| IN | IN-3.2 | └ `enumOf`（列挙型） |   |   |   |   |   | ◯ | ◯ |   |
| IN | IN-4 | **[コマンドラインの引数（`parse` に渡す `name=value`）]** |   |   |   |   |   |   |   |   |
| IN | IN-4.1 | └ 省略 |   |   | ◯ |   |   |   |   | ◯ |
| IN | IN-5 | **[値の取り出し方]** |   |   |   |   |   |   |   |   |
| IN | IN-5.1 | └ 型名のゲッター（`getString`・`findString` など） |   |   |   |   |   |   |   | ◯ |
| IN | IN-5.2 | └ 取り出しの誤り |   |   |   |   |   |   |   |   |
| IN | IN-5.2.1 | 　└ 仕様にない `Argument` | ◯ |   |   |   |   |   |   |   |
| IN | IN-5.2.2 | 　└ 名前が同じで型の違う `Argument` |   | ◯ |   |   |   |   |   |   |
| IN | IN-5.2.3 | 　└ 定義と違う型で取り出す |   |   |   | ◯ |   | ◯ |   |   |
| IN | IN-5.2.4 | 　└ 仕様にない名前 |   |   |   |   | ◯ |   |   |   |
| IN | IN-5.2.5 | 　└ 値のない引数を `get` |   |   | ◯ |   |   |   |   | ◯ |
| OU | OU-1 | **[取り出しの誤り]** |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ `IllegalArgumentException` になる | ◯ | ◯ |   | ◯ | ◯ | ◯ |   |   |
| OU | OU-1.2 | └ `IllegalStateException` になる（値がない） |   |   | ◯ |   |   |   |   | ◯ |
| OU | OU-1.3 | └ メッセージ：定義の型の名前 |   |   |   | ◯ |   |   |   |   |
| OU | OU-1.4 | └ メッセージ：仕様にない名前 |   |   |   |   | ◯ |   |   |   |
| OU | OU-1.5 | └ メッセージ：値がない（引数名） |   |   |   |   |   |   |   | ◯ |
| OU | OU-2 | **[仕様の内容]** |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ `enumOf` は同じ列挙型に同じインスタンスを返す |   |   |   |   |   |   | ◯ |   |

## 2. 列（チェック項目）とJUnitテストの対応表

- C01: `rejectsUndeclaredLookup`（`find(other)`） — 仕様にない定義で取り出す
- C02: `rejectsUndeclaredLookup`（`find(sameNameOtherType)`） — 名前が同じで型の違う定義で取り出す
- C03: `rejectsUndeclaredLookup`（`get(OUTPUT)`） — 値のない引数を `get` で取り出す
- C04: `rejectsTypeMismatchAndUnknownNameInGetters`（`getInteger("file")`） — 文字列の引数を整数として取り出せない
- C05: `rejectsTypeMismatchAndUnknownNameInGetters`（`getString("nothing")`） — 仕様にない名前
- C06: `rejectsTypeMismatchAndUnknownNameInGetters`（`getEnum("limit", Mode.class)`） — 整数の引数を列挙型として取り出せない
- C07: `rejectsTypeMismatchAndUnknownNameInGetters`（`enumOf` の同一性） — 同じ列挙型に同じインスタンスを返す
- C08: `typeNamedGetterWithoutValueFails`（`getString("output")`） — 値のない引数を型名のゲッターの `get` で取り出すと、引数名つきの `IllegalStateException`

## 3. 変換メモ・抜け漏れ/要確認事項

- 1 つの `@Test` に入っている独立した検証は、列を分けました。パラメータ化テストは、メソッドごとに 1 列にまとめ、確かめる値は対応表に書いています。3 メソッドで 8 列です。
- 正しい取り出し（定数・名前と型・型名のゲッター）は、【他クラス】`ArgumentParserTest`・`ArgumentSpecBuilderTest`・`ArgumentTypeTest` で、値を確かめるときに通っています。
- アサーションの弱い列：
  - C06：例外の型だけを確かめ、メッセージを確かめていません。
- このクラスでは ◯ が付かない行：ありません。
