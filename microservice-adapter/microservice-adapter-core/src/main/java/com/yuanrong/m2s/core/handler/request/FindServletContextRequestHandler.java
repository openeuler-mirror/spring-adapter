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

package com.yuanrong.m2s.core.handler.request;

import com.yuanrong.m2s.core.servlet.YrHttpServletRequest;
import com.yuanrong.m2s.core.servlet.YrHttpServletResponse;
import com.yuanrong.m2s.core.servlet.YrServletRegistration;
import com.yuanrong.m2s.core.servlet.YrWebContext;
import com.yuanrong.m2s.exception.FunctionRuntimeException;
import com.yuanrong.m2s.utils.SecurityUtils;

import java.util.Locale;

import javax.servlet.Servlet;
import javax.servlet.http.HttpServletResponse;

/**
 * Implementation of {@link RequestHandler}.
 * <p>This handler find the {@link YrServletRegistration} that contains the {@link Servlet} to service the request.
 *
 * @since 2023/1/30
 */
public class FindServletContextRequestHandler extends AbstractRequestHandler {
    private static final int ORDER = 200;

    @Override
    public void doHandle(YrHttpServletRequest request, YrHttpServletResponse response, YrWebContext yrWebContext) {
        if (request.getRegistration() != null) {
            return;
        }

        YrServletRegistration yrServletRegistration = yrWebContext.getServletContext()
            .getServletRegByRequest(request.getYrHttpRequest())
            .orElse(null);
        if (yrServletRegistration == null) {
            String statusMsg = SecurityUtils.replaceCrlf(
                String.format(Locale.ROOT, "Request path [%s] can not find the registration.", request.getPathInfo()));
            response.setStatus(HttpServletResponse.SC_NOT_FOUND, statusMsg);
            throw new FunctionRuntimeException(statusMsg);
        }
        request.setRegistration(yrServletRegistration);
        request.setServletPath(yrServletRegistration.getServletPath(request));
    }

    @Override
    public int getOrder() {
        return ORDER;
    }
}