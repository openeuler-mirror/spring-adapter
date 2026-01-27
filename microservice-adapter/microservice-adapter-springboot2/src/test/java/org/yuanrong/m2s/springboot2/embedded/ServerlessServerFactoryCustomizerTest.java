/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025. All rights reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.yuanrong.m2s.springboot2.embedded;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.yuanrong.m2s.springboot2.handler.SpringBootHandler;

import org.junit.Before;
import org.junit.Test;
import org.springframework.boot.autoconfigure.web.ServerProperties;

/**
 * ServerlessServerFactoryCustomizerTest
 *
 * @since 2022/8/2
 */
public class ServerlessServerFactoryCustomizerTest {
    @Before
    public void init() {
        new SpringBootHandler(Object.class);
    }

    @Test
    public void testCustomize() {
        ServerlessServletEmbeddedServerFactory factory = new ServerlessServletEmbeddedServerFactory();
        String contextPath = "/my-app";
        initCustomizer(contextPath).customize(factory);
        assertThat(SpringBootHandler.getInstance().getYrContextHolder().getContextPath()).isEqualTo(contextPath);
    }

    @Test
    public void testCustomizeWithoutPrefix() {
        ServerlessServletEmbeddedServerFactory factory = new ServerlessServletEmbeddedServerFactory();
        assertThatThrownBy(() -> initCustomizer("my-app").customize(factory)).isInstanceOf(
            IllegalArgumentException.class);
    }

    @Test
    public void testCustomizeWithNullOrEmpty() {
        ServerlessServletEmbeddedServerFactory factory = new ServerlessServletEmbeddedServerFactory();

        initCustomizer(null).customize(factory);
        assertThat(SpringBootHandler.getInstance().getYrContextHolder().getContextPath()).isEqualTo("");

        initCustomizer("").customize(factory);
        assertThat(SpringBootHandler.getInstance().getYrContextHolder().getContextPath()).isEqualTo("");
    }

    private ServerlessServerFactoryCustomizer initCustomizer(String contextPath) {
        ServerProperties properties = new ServerProperties();
        properties.getServlet().setContextPath(contextPath);
        return new ServerlessServerFactoryCustomizer(properties);
    }
}