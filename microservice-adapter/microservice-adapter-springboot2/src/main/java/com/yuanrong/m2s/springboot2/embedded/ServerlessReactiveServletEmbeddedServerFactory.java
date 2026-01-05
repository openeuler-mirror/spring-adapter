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

import com.yuanrong.m2s.core.servlet.YrServletContext;

import reactor.netty.http.HttpProtocol;
import reactor.netty.http.server.HttpServer;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.AutoConfigureOrder;
import org.springframework.boot.web.embedded.netty.SslServerCustomizer;
import org.springframework.boot.web.reactive.server.AbstractReactiveWebServerFactory;
import org.springframework.boot.web.server.WebServer;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.HttpHandler;
import org.springframework.http.server.reactive.ReactorHttpHandlerAdapter;
import org.springframework.http.server.reactive.ServletHttpHandlerAdapter;

import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.List;

/**
 * For spring webflux
 *
 * @since 2025-03-24
 */
@AutoConfigureOrder(Ordered.HIGHEST_PRECEDENCE)
@ComponentScan(basePackages = {"com.yuanrong.m2s.core"})
public class ServerlessReactiveServletEmbeddedServerFactory extends AbstractReactiveWebServerFactory {
    /**
     * websocket enabled
     */
    private static final boolean IS_ENABLE_WEBSOCKET = StringUtils.equalsIgnoreCase("true",
        System.getenv("RUNTIME_WEBSOCKET_ENABLE"));

    private static final Logger LOGGER = LoggerFactory.getLogger(ServerlessReactiveServletEmbeddedServerFactory.class);

    private YrServletContext servletContext;

    // websocket port 8000
    private int port = 8000;

    @Override
    public WebServer getWebServer(HttpHandler httpHandler) {
        this.servletContext = new YrServletContext();
        ServletHttpHandlerAdapter handler = new ServletHttpHandlerAdapter(httpHandler);
        if (!isEnableWebsocket()) {
            return new YrEmbeddedReactiveWebServer(handler, servletContext);
        }
        LOGGER.info("netty server start...");
        HttpServer httpServer = this.createHttpServer();
        ReactorHttpHandlerAdapter handlerAdapter = new ReactorHttpHandlerAdapter(httpHandler);
        NettyWebServerWrapper webServer = new NettyWebServerWrapper(httpServer, handlerAdapter, this.getShutdown(),
            servletContext, handler);
        return webServer;
    }

    public int getPort() {
        return this.port;
    }

    /**
     * Return if websocket enabled
     *
     * @return websocket enabled
     */
    public static boolean isEnableWebsocket() {
        return IS_ENABLE_WEBSOCKET;
    }

    // Compression algorithm not implemented yet
    // reference: org.springframework.boot.web.embedded.netty.NettyReactiveWebServerFactory
    private HttpServer createHttpServer() {
        HttpServer server = HttpServer.create();
        server = server.bindAddress(this::getListenAddress);
        if (this.getSsl() != null && this.getSsl().isEnabled()) {
            SslServerCustomizer sslServerCustomizer = new SslServerCustomizer(getSsl(), getHttp2(),
                getOrCreateSslStoreProvider());
            server = sslServerCustomizer.apply(server);
        }
        server = server.protocol(this.listProtocols()).forwarded(false);
        return server;
    }

    private InetSocketAddress getListenAddress() {
        return this.getAddress() != null
            ? new InetSocketAddress(this.getAddress().getHostAddress(), this.getPort())
            : new InetSocketAddress(this.getPort());
    }

    private HttpProtocol[] listProtocols() {
        List<HttpProtocol> protocols = new ArrayList<>();
        protocols.add(HttpProtocol.HTTP11);

        if (isHttp2Enabled()) {
            protocols.add(isSslEnabled() ? HttpProtocol.H2 : HttpProtocol.H2C);
        }

        return protocols.toArray(new HttpProtocol[0]);
    }

    private boolean isHttp2Enabled() {
        return this.getHttp2() != null && this.getHttp2().isEnabled();
    }

    private boolean isSslEnabled() {
        return this.getSsl() != null && this.getSsl().isEnabled();
    }
}
