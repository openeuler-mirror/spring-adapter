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

import org.springframework.http.server.reactive.ServletHttpHandlerAdapter;

import java.io.IOException;

import javax.servlet.Servlet;
import javax.servlet.ServletConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;

/**
 * Common implements for spring web flux and netty server
 *
 * @since 2025-03-24
 */
public class ReactiveServletHelper implements Servlet {
    private ServletHttpHandlerAdapter handler;
    private ServletConfig config;

    /**
     * The constructor of ReactiveServletHelper
     *
     * @param handler ServletHttpHandlerAdapter
     */
    public ReactiveServletHelper(ServletHttpHandlerAdapter handler) {
        this.handler = handler;
    }

    @Override
    public void init(ServletConfig servletConfig) throws ServletException {
        this.config = servletConfig;
    }

    @Override
    public ServletConfig getServletConfig() {
        return this.config;
    }

    @Override
    public void service(ServletRequest servletRequest, ServletResponse servletResponse)
        throws ServletException, IOException {
        handler.service(servletRequest, servletResponse);
    }

    @Override
    public String getServletInfo() {
        return SERVLET_INFO;
    }

    @Override
    public void destroy() {

    }
}
