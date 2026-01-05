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
import com.yuanrong.m2s.core.servlet.YrWebContext;
import com.yuanrong.m2s.model.YrHttpRequest;

/**
 * Implementation of {@link RequestHandler}.
 * Set path to look up.
 *
 * @since 2023/1/30
 */
public class ApaterRequestHandler extends AbstractRequestHandler {
    private static final int ORDER = 300;

    @Override
    public void doHandle(YrHttpServletRequest request, YrHttpServletResponse response, YrWebContext yrWebContext) {
        if (request.getYrHttpRequest().isFunctionRequest()) {
            return;
        }
        YrHttpRequest yrHttpRequest = request.getYrHttpRequest();
        request.setAttribute("JalorRequestURI", yrHttpRequest.getPath());
        yrHttpRequest.setPath(yrHttpRequest.getPath().substring(request.getServletPath().length()));
    }

    @Override
    public int getOrder() {
        return ORDER;
    }
}