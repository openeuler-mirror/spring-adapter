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

import static com.yuanrong.m2s.springboot2.embedded.ServletAdapterConfig.SERVLET_INFO;
import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.yuanrong.m2s.core.servlet.YrServletContext;

import io.netty.channel.group.ChannelGroup;
import reactor.netty.http.server.HttpServer;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.springframework.boot.web.server.Shutdown;
import org.springframework.http.server.reactive.ReactorHttpHandlerAdapter;
import org.springframework.http.server.reactive.ServletHttpHandlerAdapter;

import javax.servlet.ServletException;

/**
 * NettyWebServerWrapper单元测试类
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest( {NettyWebServerWrapper.class, HttpServer.class})
@PowerMockIgnore( {"javax.management.*", "org.springframework.boot.web.embedded.netty.NettyWebServer"})
public class NettyWebServerWrapperTest {
    @Mock
    private HttpServer httpServer;

    @Mock
    private ReactorHttpHandlerAdapter handlerAdapter;

    @Mock
    private YrServletContext servletContext;

    @Mock
    private ServletHttpHandlerAdapter handler;

    private NettyWebServerWrapper nettyWebServerWrapper;

    @Before
    public void setUp() {
        when(httpServer.channelGroup(any(ChannelGroup.class))).thenReturn(PowerMockito.mock(HttpServer.class));
        nettyWebServerWrapper = new NettyWebServerWrapper(httpServer, handlerAdapter, Shutdown.IMMEDIATE,
            servletContext, handler);
    }

    @Test
    public void testGetServletContext() {
        assertEquals(servletContext, nettyWebServerWrapper.getServletContext());
    }

    @Test
    public void testInitAndGetServletInfo() throws ServletException {
        ServletAdapterConfig servletAdapterConfig = new ServletAdapterConfig(servletContext);
        nettyWebServerWrapper.init(servletAdapterConfig);
        assertEquals(servletAdapterConfig, nettyWebServerWrapper.getServletConfig());
    }

    @Test
    public void testGetServletInfo() {
        assertEquals(SERVLET_INFO, nettyWebServerWrapper.getServletInfo());
    }
}
