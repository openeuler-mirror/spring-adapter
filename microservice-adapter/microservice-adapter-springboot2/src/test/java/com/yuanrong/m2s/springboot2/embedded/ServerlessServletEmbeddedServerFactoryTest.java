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

package com.yuanrong.m2s.springboot2.embedded;

import static org.assertj.core.api.Assertions.assertThat;

import com.yuanrong.m2s.springboot2.handler.SpringBootHandler;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.modules.junit4.PowerMockRunner;
import org.springframework.boot.web.server.WebServer;
import org.springframework.boot.web.servlet.ServletContextInitializer;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * ServerlessServletEmbeddedServerFactoryTest
 *
 * @since 2022/8/3
 */
@RunWith(PowerMockRunner.class)
@PowerMockIgnore( {"javax.management.*"})
public class ServerlessServletEmbeddedServerFactoryTest {
    @Before
    public void init() {
        new SpringBootHandler(Object.class);
    }

    @Test
    public void testGetWebServer() {
        ServerlessServletEmbeddedServerFactory serverFactory = new ServerlessServletEmbeddedServerFactory();
        WebServer server = serverFactory.getWebServer();
        assertThat(server).isNotNull();
    }

    @Test
    public void testGetWebServerWithServletContextInitializer() {
        ServerlessServletEmbeddedServerFactory serverFactory = new ServerlessServletEmbeddedServerFactory();
        AtomicBoolean initializer1Done = new AtomicBoolean(false);
        ServletContextInitializer initializer1 = context -> initializer1Done.set(true);
        AtomicBoolean initializer2Done = new AtomicBoolean(false);
        ServletContextInitializer initializer2 = context -> initializer2Done.set(true);
        AtomicBoolean initializer3Done = new AtomicBoolean(false);
        ServletContextInitializer initializer3 = context -> initializer3Done.set(true);
        WebServer server = serverFactory.getWebServer(initializer1, initializer2, initializer3);
        assertThat(server).isNotNull();
        assertThat(initializer1Done).isTrue();
        assertThat(initializer2Done).isTrue();
        assertThat(initializer3Done).isTrue();
    }
}