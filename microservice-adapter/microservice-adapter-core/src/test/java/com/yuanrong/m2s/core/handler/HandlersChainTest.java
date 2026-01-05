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

package com.yuanrong.m2s.core.handler;

import com.yuanrong.m2s.core.constants.HttpHeaderConstant;
import com.yuanrong.m2s.core.handler.request.HolderHandler;
import com.yuanrong.m2s.core.handler.request.RequestHandler;
import com.yuanrong.m2s.core.servlet.FilterChainManager;
import com.yuanrong.m2s.core.servlet.YrHttpServletRequest;
import com.yuanrong.m2s.core.servlet.YrHttpServletResponse;
import com.yuanrong.m2s.core.servlet.YrHttpSession;
import com.yuanrong.m2s.core.servlet.YrServletContext;
import com.yuanrong.m2s.core.servlet.YrWebContext;
import com.yuanrong.m2s.core.util.YrHttpServletConvert;
import com.yuanrong.m2s.model.YrHttpRequest;
import com.yuanrong.m2s.model.YrHttpRequestType;

import org.apache.cxf.transport.servlet.CXFServlet;
import org.junit.Assert;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.ServiceLoader;
import java.util.concurrent.CountDownLatch;

import javax.servlet.DispatcherType;
import javax.servlet.ServletRegistration;

/**
 * {@link HandlersChain} test.
 * {@code microservice-adapter-core} endpoint to endpoint test.
 */
public class HandlersChainTest {
    /**
     * {@link HandlersChain#handle(YrHttpServletRequest, YrHttpServletResponse, YrWebContext)} test.
     *
     * @throws Exception {@link Exception}.
     */
    @Test
    public void should_return_correct_value_when_handle() throws Exception {
        YrHttpRequest yrHttpRequest = new YrHttpRequest();
        yrHttpRequest.setBody(
            "{\"accountingPeriodStatusId\":\"1000000000011\",\"unitCode\":\"0021\",\"startDate\":\"2023-02-01\",\"endDate\":\"2023-02-28\"}");
        yrHttpRequest.getMultiValueHeaders().putSingle("requestpath", "/services/test");
        yrHttpRequest.setHttpMethod("POST");
        yrHttpRequest.setPath("/services/test");

        YrHttpServletRequest request = YrHttpServletConvert.convertHTTPRequestToServletRequest(yrHttpRequest);
        request.setServletPath("");
        request.setAttribute("com.yuanrong.dispatchertype", DispatcherType.REQUEST);
        request.setAttribute("com.yuanrong.request.type", YrHttpRequestType.HTTP);
        YrHttpServletResponse yrHttpServletResponse = new YrHttpServletResponse(request, new CountDownLatch(0));
        yrHttpServletResponse.setHeader("Content-Language", "zh");

        YrServletContext yrServletContext = new YrServletContext();
        ServletRegistration.Dynamic cxfServletReg = yrServletContext.addServlet("cxfServlet", new CXFServlet());
        cxfServletReg.addMapping("/");
        YrWebContext yrWebContext = new YrWebContext();
        yrWebContext.setServletContext(yrServletContext);
        yrWebContext.setFilterChainManager(new FilterChainManager(yrServletContext));

        List<RequestHandler> list = new ArrayList<>();
        for (RequestHandler requestHandler : ServiceLoader.load(RequestHandler.class)) {
            list.add(requestHandler);
        }
        HolderHandler holderHandler = new HolderHandler();
        list.add(holderHandler);
        Collections.sort(list);
        HandlersChain handlersChain = new HandlersChain();
        Field requestHandlers = handlersChain.getClass().getDeclaredField("requestHandlers");
        requestHandlers.setAccessible(true);
        requestHandlers.set(handlersChain, list);
        requestHandlers.setAccessible(false);

        handlersChain.handle(request, yrHttpServletResponse, yrWebContext);

        YrHttpSession yrHttpSession = holderHandler.getYrHttpSession();
        Assert.assertEquals(yrHttpRequest.getRequestID(), yrHttpSession.getId());
        Assert.assertNotNull(yrHttpSession.getServletContext());
        Assert.assertEquals("MockTestAttrValue", yrHttpSession.getAttribute("MockTestAttrKey"));
        Assert.assertNull(yrHttpSession.getAttribute("MockTestRemovedAttrKey"));

        Assert.assertEquals(2, yrHttpServletResponse.getHeaders("addDateTest").size());
        Assert.assertTrue(yrHttpServletResponse.containsHeader(HttpHeaderConstant.CONTENT_TYPE));
        Assert.assertEquals("test=value", yrHttpServletResponse.getHeader("Set-Cookie"));
        Assert.assertEquals(1, yrHttpServletResponse.getHeaders("setDateTest").size());
    }
}