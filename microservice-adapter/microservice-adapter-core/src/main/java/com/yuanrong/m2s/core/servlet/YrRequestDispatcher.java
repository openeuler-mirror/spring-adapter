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

import com.yuanrong.m2s.core.util.AutoCloseableUtil;

import java.io.IOException;
import java.util.Collections;
import java.util.Locale;

import javax.servlet.DispatcherType;
import javax.servlet.RequestDispatcher;
import javax.servlet.Servlet;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;

/**
 * Standard implementation of RequestDispatcher that allows a request to be forwarded to a different resource
 * to create the ultimate response, or to include the output of another resource in the response from this resource.
 *
 * @since 2023-7-17
 */
public class YrRequestDispatcher implements RequestDispatcher {
    private final Servlet servlet;

    private final FilterChainManagerFacade filterChainManager;

    public YrRequestDispatcher(YrServletContext servletContext, Servlet servlet) {
        this.servlet = servlet;
        filterChainManager = servletContext.getYrWebContext().getFilterChainManager();
    }

    @Override
    public void forward(ServletRequest request, ServletResponse response) throws ServletException, IOException {
        if (response.isCommitted()) {
            throw new IllegalStateException(
                String.format(Locale.ROOT, "can't forward request, response committed:%s", response.isCommitted()));
        }
        if (request.getAttribute(YrHttpServletRequest.DISPATCHER_TYPE_ATTRIBUTE) != null
            && request.getAttribute(YrHttpServletRequest.DISPATCHER_TYPE_ATTRIBUTE) != DispatcherType.ERROR) {
            request.setAttribute(YrHttpServletRequest.DISPATCHER_TYPE_ATTRIBUTE, DispatcherType.FORWARD);
        }
        checkDispatcherStatus(request);
        response.resetBuffer();
        YrFilterChain filterChain = filterChainManager.createFilterChain((HttpServletRequest) request, servlet);
        filterChain.doFilter(request, response);
        if (response instanceof YrHttpServletResponse) {
            YrHttpServletResponse yrResponse = (YrHttpServletResponse) response;
            yrResponse.finish();
        } else {
            AutoCloseableUtil.close(Collections.singletonList(response.getWriter()));
            AutoCloseableUtil.close(Collections.singletonList(response.getOutputStream()));
        }
    }

    @Override
    public void include(ServletRequest request, ServletResponse response) throws ServletException, IOException {
        checkDispatcherStatus(request);
        YrFilterChain filterChain = filterChainManager.createFilterChain((HttpServletRequest) request, servlet);
        filterChain.doFilter(request, response);
    }

    private void checkDispatcherStatus(ServletRequest request) {
        if (!(request instanceof HttpServletRequest)) {
            throw new IllegalStateException(
                String.format(Locale.ROOT, "can't forward request, request type wrong:%s",
                    request.getClass().getName()));
        }
        if (filterChainManager == null) {
            throw new IllegalStateException("can't forward request, filterChainManager is null");
        }
    }
}
