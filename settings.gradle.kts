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

rootProject.name = "java-cli-etude"

// ファイル操作の基盤（java-file-space-manager）を git submodule（vendor/java-file-space-manager）に置き、複合ビルドで取り込む。
// 依存は座標 cherry.filespace:java-file-space-manager で書き、Gradle がこのビルドの成果物に置き換える。
// clone 後は git submodule update --init で取得する。
includeBuild("vendor/java-file-space-manager")
