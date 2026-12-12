# マトリクス型 PCL：`SubCommandNamesTest`（サブコマンド名と Bean 名の変換）

対象：`src/test/java/cherry/cli/core/SubCommandNamesTest.java`
仕様：`SubCommandNames` の Javadoc、`SubCommand` の Javadoc（Bean 名）、`README.md` の「サブコマンドの作り方」

サブコマンド名（kebab-case）を Bean 名（PascalCase）に変換する `toBeanName` と、使い方の一覧の表示のために Bean 名をサブコマンド名に戻す `toSubcommand` を確かめます。kebab-case は「英小文字で始まり、英小文字と数字の語をハイフン 1 つでつないだもの」、PascalCase は「英大文字で始まる語の連なり」です。`toSubcommand` は、戻したサブコマンド名を `toBeanName` で変換し直して元の Bean 名と一致するものだけを返します。行は大項目（太字）と詳細項目（└）の階層に分け、◯ は詳細項目にだけ付けます。

## 1. マトリクス型PCL

| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[変換の向き]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ サブコマンド名 → Bean 名（`toBeanName`） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |
| IN | IN-1.2 | └ Bean 名 → サブコマンド名（`toSubcommand`） | ◯ | ◯ | ◯ |   | ◯ |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[サブコマンド名（`toBeanName` の入力）]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ kebab-case |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1.1 | 　└ 1 語（`hello`） | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1.2 | 　└ 2 語（`count-lines`） |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1.3 | 　└ 数字を含む語（`export-v2`・`x1`） |   |   | ◯ |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1.4 | 　└ 1 文字の語が続く（`a-b-c`） |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.2 | └ kebab-case でない |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.2.1 | 　└ 空文字 |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.2.2 | 　└ 大文字で始まる（`Hello`） |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.2.3 | 　└ 2 語目が大文字で始まる（`count-Lines`） |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-2.2.4 | 　└ アンダースコアを含む（`count_lines`） |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-2.2.5 | 　└ ハイフンが続く（`count--lines`） |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-2.2.6 | 　└ ハイフンで始まる（`-count`） |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-2.2.7 | 　└ ハイフンで終わる（`count-`） |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-2.2.8 | 　└ 数字で始まる（`1st`） |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-3 | **[Bean 名（`toSubcommand` の入力）]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ PascalCase |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1.1 | 　└ 変換を往復できる（`Hello`・`CountLines`・`ExportV2`・`X1`） | ◯ | ◯ | ◯ |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1.2 | 　└ 大文字 1 文字の語が続く（`ABC`） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.2 | └ PascalCase でない |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.2.1 | 　└ すべて小文字（`hello`） |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-3.2.2 | 　└ 小文字で始まる camelCase（`subCommandRunner`。Spring の既定の Bean 名） |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-3.2.3 | 　└ アンダースコアを含む（`Count_Lines`） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-3.2.4 | 　└ 空文字 |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[`toBeanName` の結果]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 各語の先頭を大文字にしてつなげた Bean 名を返す | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ 空を返す（変換できない） |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |
| OU | OU-2 | **[`toSubcommand` の結果]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 元のサブコマンド名を返す（往復で一致する） | ◯ | ◯ | ◯ |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.2 | └ 空を返す（変換できない） |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ |

## 2. 列（チェック項目）とJUnitテストの対応表

- C01: `convertsBothWays`（`hello,Hello`） — 1 語のサブコマンド名を変換し、往復で戻る
- C02: `convertsBothWays`（`count-lines,CountLines`） — 2 語のサブコマンド名を変換し、往復で戻る
- C03: `convertsBothWays`（`export-v2,ExportV2`） — 数字を含む語を変換し、往復で戻る
- C04: `convertsBothWays`（`a-b-c,ABC`） — 1 文字の語が続くサブコマンド名を変換する（往復は確かめない）
- C05: `convertsBothWays`（`x1,X1`） — 数字を含む 1 語を変換し、往復で戻る
- C06: `rejectsNonKebabCase`（`""`） — 空文字は変換できない
- C07: `rejectsNonKebabCase`（`Hello`） — 大文字で始まる名前は変換できない
- C08: `rejectsNonKebabCase`（`count_lines`） — アンダースコアを含む名前は変換できない
- C09: `rejectsNonKebabCase`（`count--lines`） — ハイフンが続く名前は変換できない
- C10: `rejectsNonKebabCase`（`-count`） — ハイフンで始まる名前は変換できない
- C11: `rejectsNonKebabCase`（`count-`） — ハイフンで終わる名前は変換できない
- C12: `rejectsNonKebabCase`（`1st`） — 数字で始まる名前は変換できない
- C13: `rejectsNonKebabCase`（`count-Lines`） — 2 語目が大文字で始まる名前は変換できない
- C14: `rejectsNonPascalCase`（`hello`） — すべて小文字の Bean 名は戻せない
- C15: `rejectsNonPascalCase`（`subCommandRunner`） — camelCase の Bean 名（Spring の既定の Bean 名）は戻せない
- C16: `rejectsNonPascalCase`（`Count_Lines`） — アンダースコアを含む Bean 名は戻せない
- C17: `rejectsNonPascalCase`（`""`） — 空文字は戻せない

## 3. 変換メモ・抜け漏れ/要確認事項

- パラメータ化テストの値ごとに列を分けました。`convertsBothWays` の 1 つの値で確かめる 2 方向（`toBeanName` と `toSubcommand`）は、同じ値の往復なので 1 列にしています。
- 階層ごとに見た偏り：
  - [サブコマンド名]：kebab-case でない形を 8 種類確かめています。英小文字・数字・ハイフン以外の文字（`.`・空白・全角文字など）を含む名前は、列がありません（正規表現の文字クラスで拒否されるので、アンダースコアの列で代表させています）。
  - [Bean 名]：PascalCase でない形を 4 種類確かめています。数字で始まる Bean 名（`1St` など）の列はありません。
- アサーションの弱い列：
  - C04：`a-b-c` は `toSubcommand` の往復を確かめていません（テストの `if` で除いています）。
- このクラスでは ◯ が付かない行：
  - IN-3.1.2（`ABC` を戻す）：【未作成】実装では `ABC` は `a-b-c` に戻り、`toBeanName("a-b-c")` が `ABC` になるので往復が成り立ちます。テストは `a-b-c` だけ往復を除いていますが、除く理由は見当たりません。[要確認: 往復を確かめない意図があるか。なければ `if` を外して C04 に IN-1.2・IN-3.1.2・OU-2.1 を付けられる]
- サブコマンドの解決（Bean 名で `SubCommand` の Bean を取る、`SubCommand` でない Bean を除く、使い方の一覧に出す）は、【他クラス】`CliApplicationTest` の `returnsErrorWithUsage` で確かめています。
