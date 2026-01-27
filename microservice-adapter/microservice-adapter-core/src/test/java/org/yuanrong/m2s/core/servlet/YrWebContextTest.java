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

package org.yuanrong.m2s.core.servlet;

import org.yuanrong.m2s.exception.FunctionRuntimeException;

import org.junit.Assert;
import org.junit.Test;
import org.mockito.Mockito;

import javax.servlet.Servlet;
import javax.servlet.ServletException;
import javax.servlet.ServletRegistration;

public class YrWebContextTest {
    @Test
    public void testInitServlets() throws ServletException {
        YrWebContext yrWebContext = new YrWebContext();
        YrServletContext yrServletContext = new YrServletContext();
        Servlet servlet = Mockito.mock(Servlet.class);
        ServletRegistration.Dynamic reg = yrServletContext.addServlet("servlet1", servlet);
        reg.setLoadOnStartup(1);
        yrServletContext.addServlet("servlet2", servlet);
        yrWebContext.setServletContext(yrServletContext);
        yrWebContext.initServlets();

        Mockito.doThrow(ServletException.class).when(servlet).init(Mockito.any());
        Assert.assertThrows(FunctionRuntimeException.class, yrWebContext::initServlets);
    }
}