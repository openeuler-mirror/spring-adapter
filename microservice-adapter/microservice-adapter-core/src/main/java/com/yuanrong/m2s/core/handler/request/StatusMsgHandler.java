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

import org.apache.commons.lang3.StringUtils;

import javax.servlet.http.HttpServletResponse;

/**
 * Return 'Not Found' when the requested resource cannot be found.
 *
 * @since 2023/2/8
 */
public class StatusMsgHandler extends AbstractRequestHandler {
    private static final int ORDER = 600;

    @Override
    public void doHandle(YrHttpServletRequest request, YrHttpServletResponse response, YrWebContext yrWebContext)
        throws Exception {
        if (!StringUtils.isEmpty(response.getBody())) {
            return;
        }
        if (response.getStatus() == HttpServletResponse.SC_NOT_FOUND) {
            response.setBody("Not Found.");
            return;
        }
        response.setBody(response.getStatusMsg());
    }

    @Override
    public int getOrder() {
        return ORDER;
    }
}