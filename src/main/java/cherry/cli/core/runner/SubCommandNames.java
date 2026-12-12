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

package cherry.cli.core.runner;

import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * サブコマンド名（kebab-case）と Bean 名（PascalCase）の変換。
 *
 * <p>サブコマンド名は、英小文字で始まり、英小文字と数字の語をハイフン 1 つでつないだもの
 * （{@code hello}、{@code count-lines}、{@code export-v2}）。各語の先頭を大文字にしてつなげたものを Bean 名とする
 * （{@code Hello}、{@code CountLines}、{@code ExportV2}）。
 */
public final class SubCommandNames {

    private static final Pattern KEBAB_CASE = Pattern.compile("[a-z][a-z0-9]*(?:-[a-z0-9]+)*");
    private static final Pattern PASCAL_CASE = Pattern.compile("(?:[A-Z][a-z0-9]*)+");

    private SubCommandNames() {
    }

    /**
     * サブコマンド名を Bean 名に変換する。
     *
     * @param subcommand サブコマンド名
     * @return Bean 名。サブコマンド名が kebab-case でなければ空
     */
    public static Optional<String> toBeanName(String subcommand) {
        if (!KEBAB_CASE.matcher(subcommand).matches()) {
            return Optional.empty();
        }
        StringBuilder sb = new StringBuilder(subcommand.length());
        for (String word : subcommand.split("-", -1)) {
            sb.append(Character.toUpperCase(word.charAt(0))).append(word, 1, word.length());
        }
        return Optional.of(sb.toString());
    }

    /**
     * Bean 名をサブコマンド名に変換する（使い方の一覧の表示に使う）。
     *
     * @param beanName Bean 名
     * @return サブコマンド名。Bean 名が PascalCase でない、または変換を往復できない場合は空
     */
    public static Optional<String> toSubcommand(String beanName) {
        if (!PASCAL_CASE.matcher(beanName).matches()) {
            return Optional.empty();
        }
        StringBuilder sb = new StringBuilder(beanName.length() + 4);
        for (int i = 0; i < beanName.length(); i++) {
            char c = beanName.charAt(i);
            if (i > 0 && Character.isUpperCase(c)) {
                sb.append('-');
            }
            sb.append(c);
        }
        String subcommand = sb.toString().toLowerCase(Locale.ROOT);
        return toBeanName(subcommand).filter(beanName::equals).map(ignored -> subcommand);
    }
}
