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

import static org.yuanrong.m2s.springboot2.embedded.ServletAdapterConfig.SERVLET_INFO;
import static org.junit.Assert.*;

import org.yuanrong.m2s.core.servlet.YrServletContext;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.springframework.http.server.reactive.ServletHttpHandlerAdapter;

import javax.servlet.ServletException;

/**
 * YrEmbeddedReactiveWebServer单元测试类
 *
 * @since 2025-03-27
 */
public class YrEmbeddedReactiveWebServerTest {
    @Mock
    private YrServletContext servletContext;

    @Mock
    private ServletHttpHandlerAdapter handler;

    private YrEmbeddedReactiveWebServer yrEmbeddedReactiveWebServer;

    @Before
    public void setUp() {
        yrEmbeddedReactiveWebServer = new YrEmbeddedReactiveWebServer(handler, servletContext);
    }

    @Test
    public void testGetPort() {
        Assert.assertEquals(0, yrEmbeddedReactiveWebServer.getPort());
    }

    @Test
    public void testGetServletContext() {
        assertEquals(servletContext, yrEmbeddedReactiveWebServer.getServletContext());
    }

    @Test
    public void testInitAndGetServletInfo() throws ServletException {
        ServletAdapterConfig servletAdapterConfig = new ServletAdapterConfig(servletContext);
        yrEmbeddedReactiveWebServer.init(servletAdapterConfig);
        assertEquals(servletAdapterConfig, yrEmbeddedReactiveWebServer.getServletConfig());
    }

    @Test
    public void testGetServletInfo() {
        assertEquals(SERVLET_INFO, yrEmbeddedReactiveWebServer.getServletInfo());
    }
}