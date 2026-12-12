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

import cherry.cli.core.SubCommand;
import java.util.Optional;
import java.util.SortedMap;
import java.util.TreeMap;
import org.springframework.beans.factory.ListableBeanFactory;

/**
 * サブコマンドの Bean の台帳。サブコマンド名と Bean 名の対応（{@link SubCommandNames}）に従って、Bean を引く。
 */
final class SubCommandRegistry {

    /** 組み込みの使い方のサブコマンド名。予約していて、Bean 名 {@code Help} のサブコマンドは引かない・一覧に出さない。 */
    static final String HELP = "help";

    private final ListableBeanFactory beanFactory;

    /**
     * 台帳を作る。
     *
     * @param beanFactory サブコマンドの Bean を探す Bean ファクトリ
     */
    SubCommandRegistry(ListableBeanFactory beanFactory) {
        this.beanFactory = beanFactory;
    }

    /**
     * サブコマンド名で Bean を引く。
     *
     * @param name サブコマンド名（kebab-case）
     * @return サブコマンド。名前が kebab-case でない、該当する Bean がない、Bean が {@link SubCommand} でない、
     *     予約した名前（{@value #HELP}）の場合は空
     */
    Optional<SubCommand> find(String name) {
        if (HELP.equals(name)) {
            return Optional.empty();
        }
        return SubCommandNames.toBeanName(name)
                .filter(bean -> beanFactory.containsBean(bean) && beanFactory.isTypeMatch(bean, SubCommand.class))
                .map(bean -> beanFactory.getBean(bean, SubCommand.class));
    }

    /**
     * すべてのサブコマンドを、サブコマンド名の順に返す。Bean 名が PascalCase でないものと、予約した名前（{@value #HELP}）は含めない。
     *
     * @return サブコマンド名からサブコマンドへの対応
     */
    SortedMap<String, SubCommand> all() {
        SortedMap<String, SubCommand> commands = new TreeMap<>();
        for (String bean : beanFactory.getBeanNamesForType(SubCommand.class)) {
            SubCommandNames.toSubcommand(bean)
                    .filter(sub -> !HELP.equals(sub))
                    .ifPresent(sub -> commands.put(sub, beanFactory.getBean(bean, SubCommand.class)));
        }
        return commands;
    }
}
