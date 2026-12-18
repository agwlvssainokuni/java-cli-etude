/*
 * Copyright 2026 agwlvssainokuni
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

rootProject.name = "cli-sample"

// CLI の仕組み（このリポジトリのルートのビルド）を複合ビルドで取り込む。
// 依存は座標 cherry.cli:java-cli-etude で書き、Gradle がこのビルドの成果物に置き換える。
// ルートのビルドが取り込む基盤（vendor/java-file-space-manager）も、入れ子の複合ビルドとして一緒に取り込まれる。
includeBuild("../..")

// 依存とプラグインの版は、ルートのバージョンカタログ（gradle/libs.versions.toml）を共有する。
dependencyResolutionManagement {
    versionCatalogs {
        create("libs") {
            from(files("../../gradle/libs.versions.toml"))
        }
    }
}
