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

package org.yuanrong.m2s.springboot2.handler;

import org.yuanrong.m2s.core.handler.request.RequestHandler;
import org.yuanrong.m2s.core.servlet.YrHttpServletRequest;
import org.yuanrong.m2s.core.servlet.YrHttpServletResponse;
import org.yuanrong.m2s.core.servlet.YrWebContext;
import org.springframework.http.HttpHeaders;

public class RequestHandlerMock implements RequestHandler {
    @Override
    public void preHandle(YrHttpServletRequest request, YrHttpServletResponse response, YrWebContext yrWebContext) throws Exception {

    }

    @Override
    public void handle(YrHttpServletRequest request, YrHttpServletResponse response, YrWebContext yrWebContext) throws Exception {
        response.setHeader(HttpHeaders.CONTENT_TYPE, "application/octet-stream");
    }

    @Override
    public void postHandle(YrHttpServletRequest request, YrHttpServletResponse response, YrWebContext yrWebContext) throws Exception {

    }

    @Override
    public int getOrder() {
        return 0;
    }
}
