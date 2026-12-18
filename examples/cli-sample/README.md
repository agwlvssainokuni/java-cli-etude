# CLI の仕組みを使う事例（cli-sample）

CLI の仕組み（`cherry.cli:java-cli-etude`）を使うアプリケーションの最小限の事例です。次のことを、動くコードで示します。

- 仕組みに依存し、`CliLauncher` で起動する方法
- サブコマンド（`SubCommand` の Bean）と、その引数の仕様（`ArgumentSpec`）の書き方
- ファイルを基盤（`FileSpaceManager`）を通して扱う方法と、実行識別名（`run-name`）の受け取り方
- 仕組みと基盤が配る ArchUnit のルールを、アプリケーションのテストで当てる方法

## 前提と構成

- Java 25（ツールチェーン）、Spring Boot 4.2.1。
- このディレクトリは、仕組みとは別の Gradle のビルドです。自前の Gradle Wrapper を持ち、仕組みは複合ビルド（`includeBuild("../..")`）で取り込みます。仕組みが取り込む基盤（`vendor/java-file-space-manager`）も、入れ子の複合ビルドとして一緒に取り込まれます。

```kotlin
// settings.gradle.kts
includeBuild("../..")

// build.gradle.kts
dependencies {
    implementation(platform(SpringBootPlugin.BOM_COORDINATES))
    implementation("cherry.cli:java-cli-etude")
    testImplementation(testFixtures("cherry.cli:java-cli-etude"))                 // CliTester・CliArchRules
    testImplementation(testFixtures("cherry.filespace:java-file-space-manager"))  // FileSpaceArchRules
}
```

- 仕組みと同じ検査を掛けています。Error Prone、NullAway（`@NullMarked`、ERROR）、`-Xlint:all -Werror`、Spotless のライセンスヘッダ、JaCoCo（下限なし）です。

| クラス（`cherry.cli.example`） | 役割 |
|---|---|
| `SampleApplication` | 起動（`CliLauncher.run`） |
| `command.Hello` | `hello`：挨拶を出す（`name`・`times`。`times` は制約 `min(1)`） |
| `command.CountLines` | `count-lines`：ファイルの行数を数える（`file`・`output`・`encoding`・`run-name`・`dry-run`。`dry-run=true` なら `output` に書かない） |

## ビルドと実行

```sh
cd examples/cli-sample
./gradlew build                    # build/libs/cli-sample.jar
mkdir -p clidata                   # 基底ディレクトリの既定値（application.yml の cli.file-space.base-directory）
java -jar build/libs/cli-sample.jar help                  # サブコマンドの一覧（help hello で hello の引数）
java -jar build/libs/cli-sample.jar hello name=world times=2
java -jar build/libs/cli-sample.jar \
    --cli.file-space.spaces.count-lines=functions/count-lines \
    count-lines file=in.txt output=out/count.txt
```

## 設定（`application.yml`）

| プロパティ | 値 | 理由 |
|---|---|---|
| `spring.main.banner-mode` | `"off"` | バナーを出さない（引用符がないと YAML の真偽値 `false` になる） |
| `spring.main.log-startup-info` | `false` | 起動時の情報のログを出さない |
| `spring.main.web-application-type` | `none` | Web として起動しない |
| `logging.level.root` / `logging.level.cherry.cli` | `warn` / `info` | 仕組みの開始・終了のログだけを出す |
| `cli.file-space.base-directory` | `clidata` | 基底ディレクトリ（作業ディレクトリの `clidata`） |

## テスト

| テスト | 内容 |
|---|---|
| `SampleApplicationTest` | `hello`・`count-lines` を、仕組みが配る `CliTester` で実際に起動して確かめる |
| `ApplicationYmlTest` | `application.yml` の既定値 |
| `ArchitectureTest` | ファイル API を直接使わない（`FileSpaceArchRules`）、仕組みの内部を使わない（`CliArchRules`） |

テストの PCL は [docs/pcl](docs/pcl/README.md) にあります。
