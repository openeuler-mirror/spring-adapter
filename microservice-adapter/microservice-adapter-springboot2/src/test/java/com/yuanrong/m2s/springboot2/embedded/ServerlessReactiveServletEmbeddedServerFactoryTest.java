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

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.springframework.boot.web.server.WebServer;
import org.springframework.http.server.reactive.HttpHandler;

@RunWith(PowerMockRunner.class)
@PrepareForTest(value = {ServerlessReactiveServletEmbeddedServerFactory.class})
@PowerMockIgnore( {"javax.management.*", "javax.net.ssl.*", "jdk.internal.reflect.*"})
public class ServerlessReactiveServletEmbeddedServerFactoryTest {
    @Test
    public void testGetWebServer_embeddedWebServer() {
        HttpHandler httpHandler = PowerMockito.mock(HttpHandler.class);
        ServerlessReactiveServletEmbeddedServerFactory serverlessServletEmbeddedServerFactory = new ServerlessReactiveServletEmbeddedServerFactory();
        WebServer webServer = serverlessServletEmbeddedServerFactory.getWebServer(httpHandler);
        Assert.assertTrue(webServer instanceof YrEmbeddedReactiveWebServer);
    }

    @Test
    public void testGetWebServer_nettyWebServer() {
        HttpHandler httpHandler = PowerMockito.mock(HttpHandler.class);
        PowerMockito.mockStatic(ServerlessReactiveServletEmbeddedServerFactory.class);
        PowerMockito.when(ServerlessReactiveServletEmbeddedServerFactory.isEnableWebsocket()).thenReturn(true);

        ServerlessReactiveServletEmbeddedServerFactory serverlessServletEmbeddedServerFactory = new ServerlessReactiveServletEmbeddedServerFactory();
        WebServer webServer = serverlessServletEmbeddedServerFactory.getWebServer(httpHandler);
        Assert.assertTrue(webServer instanceof NettyWebServerWrapper);
    }

    @Test
    public void testGetPort() {
        ServerlessReactiveServletEmbeddedServerFactory serverlessServletEmbeddedServerFactory = new ServerlessReactiveServletEmbeddedServerFactory();
        Assert.assertEquals(8000, serverlessServletEmbeddedServerFactory.getPort());
    }
}