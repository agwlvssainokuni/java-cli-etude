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

package cherry.cli.example;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.core.env.PropertySource;
import org.springframework.core.io.ClassPathResource;

/**
 * 本体の {@code application.yml} の既定値を確かめる。
 *
 * <p>値が実際に効いていること（開始・終了のログが出ること）は {@link SampleApplicationTest} で確かめる。
 */
class ApplicationYmlTest {

    private static PropertySource<?> applicationYml() throws IOException {
        List<PropertySource<?>> sources =
                new YamlPropertySourceLoader().load("application.yml", new ClassPathResource("application.yml"));
        assertThat(sources).hasSize(1);
        return sources.getFirst();
    }

    @Test
    void defaultsBaseDirectoryToClidata() throws IOException {
        assertThat(applicationYml().getProperty("cli.file-space.base-directory")).hasToString("clidata");
    }

    @Test
    void logsCliAtInfoAndOthersAtWarn() throws IOException {
        PropertySource<?> yml = applicationYml();
        assertThat(yml.getProperty("logging.level.cherry.cli")).hasToString("info");
        assertThat(yml.getProperty("logging.level.root")).hasToString("warn");
    }

    @Test
    void runsQuietlyWithoutWeb() throws IOException {
        PropertySource<?> yml = applicationYml();
        assertThat(yml.getProperty("spring.main.banner-mode")).hasToString("off");
        assertThat(yml.getProperty("spring.main.web-application-type")).hasToString("none");
        assertThat(yml.getProperty("spring.main.log-startup-info")).hasToString("false");
    }
}
