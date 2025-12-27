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

package com.yuanrong.m2s.core.servlet;

import java.io.IOException;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;

/**
 * Use dispatcherServlet to service request
 *
 * @since 2025-08-22
 */
public class ServletExecutionFilter implements Filter {
    private final YrServletRegistration servletRegistration;

    private boolean isInitialized;

    /**
     * Constructor
     *
     * @param reg ServletRegistration
     */
    public ServletExecutionFilter(YrServletRegistration reg) {
        servletRegistration = reg;
        isInitialized = servletRegistration.getServlet().getServletConfig() != null;
    }

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        if (isInitialized || servletRegistration.getLoadOnStartup() >= 0) {
            return;
        }
        servletRegistration.getServlet().init(servletRegistration.getServletConfig());
        isInitialized = true;
    }

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain)
        throws IOException, ServletException {
        servletRegistration.getServlet().service(servletRequest, servletResponse);
        filterChain.doFilter(servletRequest, servletResponse);
    }

    @Override
    public void destroy() {
    }
}
