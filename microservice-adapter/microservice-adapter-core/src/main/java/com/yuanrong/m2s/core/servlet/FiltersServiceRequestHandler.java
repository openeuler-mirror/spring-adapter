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

import com.yuanrong.m2s.core.handler.request.AbstractRequestHandler;
import com.yuanrong.m2s.core.handler.request.RequestHandler;

import java.io.IOException;

import javax.servlet.AsyncContext;
import javax.servlet.DispatcherType;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;

/**
 * Implementation of {@link RequestHandler}.
 * <p>This handler not only invoke filter chain do filter,
 * but also invoke {@link javax.servlet.Servlet#service(javax.servlet.ServletRequest, javax.servlet.ServletResponse)}.
 * <p>In order to adapt to 'jalor' framework, servlet service in the last filter.
 *
 * @since 2023/1/30
 */
public class FiltersServiceRequestHandler extends AbstractRequestHandler {
    private static final int ORDER = 500;

    @Override
    public void doHandle(YrHttpServletRequest request, YrHttpServletResponse response, YrWebContext yrWebContext)
        throws ServletException, IOException {
        FilterChain chain = yrWebContext.getFilterChainManager()
            .createFilterChain(request, request.getRegistration().getServlet());
        // Do service in the last filter.
        chain.doFilter(request, response);

        // 只有一个servlet容器，所以需要重新分发到原来的容器上执行任务
        if (requiresReDispatch(request)) {
            chain = yrWebContext.getFilterChainManager()
                .createFilterChain(request, request.getRegistration().getServlet());
            chain.doFilter(request, response);
        }

        if (!response.isCommitted() && request.getDispatcherType() != DispatcherType.ASYNC) {
            response.flushBuffer();
        }
    }

    private boolean requiresReDispatch(YrHttpServletRequest request) {
        if (request.isAsyncStarted()) {
            AsyncContext asyncContext = request.getAsyncContext();
            return asyncContext instanceof YrAsyncContext
                && ((YrAsyncContext) asyncContext).isDispatchStarted();
        }
        return false;
    }

    @Override
    public int getOrder() {
        return ORDER;
    }
}