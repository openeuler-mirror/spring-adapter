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
import com.yuanrong.m2s.core.servlet.YrHttpSession;
import com.yuanrong.m2s.core.servlet.YrWebContext;

import javax.servlet.http.Cookie;

/**
 * Test handler for get related session, request and response.
 *
 * @since 2023/7/20
 */
public class HolderHandler extends AbstractRequestHandler {
    public YrHttpSession yrHttpSession;

    public YrHttpServletRequest yrHttpServletRequest;

    public YrHttpServletResponse yrHttpServletResponse;

    @Override
    protected void doHandle(YrHttpServletRequest request, YrHttpServletResponse response, YrWebContext yrWebContext)
        throws Exception {
        this.yrHttpSession = (YrHttpSession) request.getSession();
        this.yrHttpServletRequest = request;
        this.yrHttpServletResponse = response;

        this.yrHttpSession.setAttribute("MockTestAttrKey", "MockTestAttrValue");
        this.yrHttpSession.setAttribute("MockTestRemovedAttrKey", "MockTestRemovedAttrValue");
        this.yrHttpSession.removeAttribute("MockTestRemovedAttrKey");

        this.yrHttpServletResponse.addCookie(new Cookie("test", "value"));
        this.yrHttpServletResponse.addHeader("test", "value");
        this.yrHttpServletResponse.setDateHeader("setDateTest", 1689855558155L);
        this.yrHttpServletResponse.setDateHeader("setDateTest", 1689855358155L);
        this.yrHttpServletResponse.addDateHeader("addDateTest", 1689855358155L);
        this.yrHttpServletResponse.addDateHeader("addDateTest", 1689855558155L);
    }

    @Override
    public int getOrder() {
        return 1000;
    }

    public YrHttpSession getYrHttpSession() {
        return yrHttpSession;
    }

}