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

import java.util.Enumeration;

import javax.servlet.ServletConfig;
import javax.servlet.ServletContext;

/**
 * ServletAdapterConfig
 *
 * @since 2025-03-24
 */
public class ServletAdapterConfig implements ServletConfig {
    static final String SERVLET_NAME
        = "com.yuanrong.m2s.springboot2.embedded.ServerlessReactiveEmbeddedServerFactory";

    static final String SERVLET_INFO = "ServerlessReactiveEmbeddedServerFactory";

    private final YrServletContext servletContext;

    public ServletAdapterConfig(YrServletContext servletContext) {
        this.servletContext = servletContext;
    }

    @Override
    public String getServletName() {
        return SERVLET_NAME;
    }

    @Override
    public ServletContext getServletContext() {
        return servletContext;
    }

    @Override
    public String getInitParameter(String s) {
        return null;
    }

    @Override
    public Enumeration<String> getInitParameterNames() {
        return null;
    }
}
