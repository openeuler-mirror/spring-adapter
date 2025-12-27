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

package com.yuanrong.m2s.springboot2.handler.request;

import com.yuanrong.m2s.core.handler.request.AbstractRequestHandler;
import com.yuanrong.m2s.core.servlet.YrHttpServletRequest;
import com.yuanrong.m2s.core.servlet.YrHttpServletResponse;
import com.yuanrong.m2s.core.servlet.YrServletRegistration;
import com.yuanrong.m2s.core.servlet.YrWebContext;
import com.yuanrong.m2s.springboot2.servlet.FunctionServlet;

import com.yuanrong.m2s.core.handler.request.FindServletContextRequestHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

/**
 * Custom handler.
 * <p>If it is a function request, then set {@link FunctionServlet} as the handle servlet.
 *
 * @see FindServletContextRequestHandler
 * @since 2023/7/12
 */
public class FunctionServletRequestHandler extends AbstractRequestHandler {
    private static final int ORDER = 120;

    private static final Logger LOGGER = LoggerFactory.getLogger(FunctionServletRequestHandler.class);

    @Override
    protected void doHandle(YrHttpServletRequest request, YrHttpServletResponse response, YrWebContext yrWebContext)
        throws Exception {
        if (request.getYrHttpRequest().isFunctionRequest()) {
            Optional<YrServletRegistration> functionServlet = yrWebContext.getServletContext()
                .getServletRegistrations()
                .values()
                .stream()
                .filter(e -> e.getServlet().getClass() == FunctionServlet.class)
                .findFirst();
            if (!functionServlet.isPresent()) {
                LOGGER.error("Failed to find function servlet.");
                return;
            }
            request.setRegistration(functionServlet.get());
        }
    }

    @Override
    public int getOrder() {
        return ORDER;
    }
}