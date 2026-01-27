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

import static org.yuanrong.m2s.springboot2.embedded.ServletAdapterConfig.SERVLET_NAME;

import org.yuanrong.m2s.core.servlet.YrServletContext;

import reactor.netty.http.server.HttpServer;

import org.springframework.boot.web.embedded.netty.NettyWebServer;
import org.springframework.boot.web.server.Shutdown;
import org.springframework.boot.web.server.WebServerException;
import org.springframework.http.server.reactive.ReactorHttpHandlerAdapter;
import org.springframework.http.server.reactive.ServletHttpHandlerAdapter;

import java.io.IOException;

import javax.servlet.Servlet;
import javax.servlet.ServletConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;

/**
 * Web server and servlet implement
 *
 * @since 2025-03-24
 */
public class NettyWebServerWrapper extends NettyWebServer implements Servlet {
    private ServletHttpHandlerAdapter handler;

    private YrServletContext servletContext;

    private ReactiveServletHelper reactiveServletHelper;

    /**
     * The constructor of NettyWebServerWrapper
     *
     * @param httpServer HttpServer
     * @param handlerAdapter ReactorHttpHandlerAdapter
     * @param shutdown Shutdown
     * @param servletContext YrServletContext
     * @param handler ServletHttpHandlerAdapter
     */
    public NettyWebServerWrapper(HttpServer httpServer, ReactorHttpHandlerAdapter handlerAdapter, Shutdown shutdown,
        YrServletContext servletContext, ServletHttpHandlerAdapter handler) {
        // we don't need to set lifecycleTimeout
        super(httpServer, handlerAdapter, null, shutdown);
        this.servletContext = servletContext;
        this.handler = handler;
        this.reactiveServletHelper = new ReactiveServletHelper(handler);
    }

    /**
     * Get {@link YrServletContext}.
     *
     * @return {@link YrServletContext}.
     */
    public YrServletContext getServletContext() {
        return servletContext;
    }

    @Override
    public void start() throws WebServerException {
        super.start();
        servletContext.addServlet(SERVLET_NAME, this).addMapping("/");
        handler.init(new ServletAdapterConfig(servletContext));
    }

    @Override
    public void stop() throws WebServerException {
        super.stop();
    }

    @Override
    public void init(ServletConfig servletConfig) throws ServletException {
        this.reactiveServletHelper.init(servletConfig);
    }

    @Override
    public ServletConfig getServletConfig() {
        return this.reactiveServletHelper.getServletConfig();
    }

    @Override
    public void service(ServletRequest servletRequest, ServletResponse servletResponse)
        throws ServletException, IOException {
        this.reactiveServletHelper.service(servletRequest, servletResponse);
    }

    @Override
    public String getServletInfo() {
        return this.reactiveServletHelper.getServletInfo();
    }

    @Override
    public void destroy() {
        this.reactiveServletHelper.destroy();
    }
}
