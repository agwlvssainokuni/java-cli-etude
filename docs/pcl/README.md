# マトリクス型 PCL（プログラムチェックリスト）

テストクラスごとに、何を条件にして何を確かめているかを、マトリクスの形で並べた一覧です。

## 読み方

- **行**：`IN` 行は前提条件・入力・状態、`OU` 行は期待結果（戻り値・状態の変化・例外・副作用）です。大項目（太字の `[...]`）の下に詳細項目（`└`）を置き、必要なら 3 階層目（`　└`）を置きます。
- **列**：`C01`, `C02`... の 1 列が、チェックリストの 1 件（条件と確認事項の組み合わせ 1 つ）です。1 つの `@Test` の中に独立した検証が複数あるときは、列を分けています。パラメータ化テストは、すべての値で同じ条件と結果を確かめるので、メソッドごとに 1 列にまとめ、確かめる値を対応表（第 2 節）に書いています。前の手順の結果を次が使う一連の流れは、1 列にしています。1 列にまとめた列は、対応表（第 2 節）にその手順を書いています。
- **◯**：その列で成り立たせている条件と、アサーションで確かめている結果です。テストの最後で確かめる事後の状態（書いたファイルの中身など）も含みます。◯ は詳細項目にだけ付けます。アサーションのない結果には付けません。
- **◯ のない行**：そのクラスでは確かめていない条件・結果です。各ファイルの第 3 節で、行ごとに次のどれかを示しています。
  - 【他クラス】ほかのテストクラスで確かめている（クラス名とメソッド名を書いています）
  - 【未作成】仕様の範囲にあるが、どのテストクラスにも無い
  - 【対象外】仕様の範囲外、またはテストで確かめる対象ではない（理由を書いています）
- 各ファイルの第 2 節は、列とテストメソッドの対応表です。第 3 節は、階層ごとの偏り、アサーションの弱い列、仕様にあって列のない組み合わせのメモです。仕様から決められない点は `[要確認: ...]` で示します。

## 一覧

CLI の仕組み（このリポジトリのルートのビルド）のテストです。`src/test/java/cherry/cli/`

| 分野 | PCL | 内容 | 列 | 行（IN / OU） |
|---|---|---|---:|---:|
| 起動 | [CliLauncherTest](CliLauncherTest.md) | 起動の形と起動の失敗 | 9 | 21 / 11 |
| 実行 | [SubCommandExecutionTest](SubCommandExecutionTest.md) | サブコマンドの実行（終了コード・出力・ログ・束縛・秘密の値・dry-run） | 18 | 31 / 31 |
| 解決と使い方 | [SubCommandResolutionTest](SubCommandResolutionTest.md) | サブコマンドの解決と使い方（不明・help・引数の誤り） | 21 | 33 / 16 |
| ファイル領域 | [FileSpaceIntegrationTest](FileSpaceIntegrationTest.md) | 窓口の開閉・一時領域・各領域と許可ルールの設定 | 17 | 37 / 20 |
| 引数 | [ArgumentParserTest](ArgumentParserTest.md) | 引数の解析（型の変換・省略時の値・誤りとその報告の順・記録） | 32 | 38 / 19 |
| 引数 | [ArgumentsTest](ArgumentsTest.md) | 解析した値の取り出しの誤り | 8 | 18 / 8 |
| 引数 | [ArgumentSpecBuilderTest](ArgumentSpecBuilderTest.md) | 引数の仕様の組み立て（定義の誤り・型名のメソッド・引数名の規則・null） | 31 | 40 / 22 |
| 引数 | [ArgumentTypeTest](ArgumentTypeTest.md) | 値の型（独自の型・書き方・リスト） | 22 | 31 / 20 |
| 引数 | [ArgumentConstraintTest](ArgumentConstraintTest.md) | 値の制約 | 22 | 32 / 14 |
| 引数 | [SensitiveArgumentTest](SensitiveArgumentTest.md) | 秘密の値 | 4 | 19 / 13 |
| 引数 | [ReservedArgumentTest](ReservedArgumentTest.md) | 予約した引数（`run-name`・`dry-run`） | 16 | 26 / 15 |
| 使い方 | [UsagePrinterTest](UsagePrinterTest.md) | 使い方の出力 | 6 | 19 / 13 |
| サブコマンドの解決 | [SubCommandNamesTest](SubCommandNamesTest.md) | サブコマンド名と Bean 名の変換 | 3 | 27 / 6 |
| 静的検査 | [FileAccessArchTest](FileAccessArchTest.md) | ファイル API の直接の使用の禁止 | 1 | 11 / 3 |
| 静的検査 | [PackageDependencyArchTest](PackageDependencyArchTest.md) | パッケージの依存の向き | 3 | 12 / 3 |
| 利用側に配るルール | [CliArchRulesTest](CliArchRulesTest.md) | 仕組みの内部（実行の仕組み・設定）への依存の禁止 | 4 | 6 / 5 |
| 利用側に配るテストの道具 | [CliTesterTest](CliTesterTest.md) | アプリケーションを起動し、終了コードと出力を取る | 8 | 9 / 10 |
| 中断 | [ShutdownTest](ShutdownTest.md) | 中断（SIGTERM）を受け取ったときの動き（別の JVM） | 4 | 13 / 10 |
| 中断 | [CancellationTest](CancellationTest.md) | 中断の要求とサブコマンドの終わりの順序（同じ JVM） | 4 | 6 / 8 |
| 中断 | [ShutdownGuardTest](ShutdownGuardTest.md) | 中断のフックの判断（同じ JVM。JVM を止める処理を差し替える） | 6 | 12 / 16 |

事例（`examples/cli-sample`）のテストの PCL は、[事例の PCL の一覧](../../examples/cli-sample/docs/pcl/README.md)にあります。

## 保守

テストを足したり変えたりしたときは、対応する PCL も合わせて直します。行・列の ID は、並びが自然になるように振り直してかまいません。

PCL の表は手で書かず、定義から作ります。定義はテストクラスごとに `tools/defs/` にあります（`core/` が仕組み、`example/` が事例）。行（IN・OU）、列ごとの ◯ の行、対応表の文言、前置きとメモを書いています。表の組み立てと ◯ の付け方の検査は `tools/pcl.py` が行います。

```sh
python3 docs/pcl/tools/generate.py           # 定義から、すべての PCL を作り直し、一覧の列数と行数を直す
python3 docs/pcl/tools/generate.py --check   # 検査だけをする（食い違いがあれば終了コード 1）
```

`--check` は、次のことを確かめます。

- 定義から作った PCL が、今のファイルと同じであること（定義を直してファイルを作り直し忘れていない、表を手で書き換えていない）
- ◯ の付け方（親の行に ◯ がない、各列に IN と OU がある、◯ のない行が定義で想定したとおり）
- PCL の「対象」のテストクラスがあり、そのテストメソッドと対応表のメソッドが一致すること
- 一覧（このファイルと、事例の一覧）に PCL の行があり、その列数と行数が、表と一致すること
- 定義のない PCL がないこと

テストを足したら、定義を直して `generate.py` を実行し、`--check` で確かめます。一覧の列数と行数は `generate.py` が直します。テストクラスを新しく作ったときは、定義のファイルを足し、一覧に行（分野・内容）を手で足します（列数と行数は `generate.py` が埋めます）。

PCL を作る・直すときに AI へ渡すプロンプトは [docs/pcl-prompt.md](../pcl-prompt.md) です。このリポジトリでは、次のように当てはめます。

- 変更・再構成のポイントは、PCL のメモではなくコミットメッセージに書きます。PCL のメモには今の状態だけを書きます。
- ◯ のない行の区分は、メモに【他クラス】【未作成】【対象外】の印で書きます。
- 3 階層目の字下げは、全角スペース（`　└`）にします。Markdown の表では、セルの先頭の半角スペースが消えるためです。
