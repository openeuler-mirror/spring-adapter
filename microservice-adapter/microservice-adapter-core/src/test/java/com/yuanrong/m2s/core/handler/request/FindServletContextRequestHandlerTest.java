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
import com.yuanrong.m2s.core.servlet.YrServletContext;
import com.yuanrong.m2s.core.servlet.YrWebContext;
import com.yuanrong.m2s.exception.FunctionRuntimeException;
import com.yuanrong.m2s.model.YrHttpRequest;

import org.junit.Assert;
import org.junit.Test;

import java.util.concurrent.CountDownLatch;

/**
 * {@link FindServletContextRequestHandler} test.
 */
public class FindServletContextRequestHandlerTest {
    @Test
    public void testException() {
        YrHttpRequest yrHttpRequest = new YrHttpRequest();
        YrHttpServletRequest yrHttpServletRequest = new YrHttpServletRequest(yrHttpRequest);
        YrWebContext yrWebContext = new YrWebContext();
        yrWebContext.setServletContext(new YrServletContext());
        Assert.assertThrows(FunctionRuntimeException.class,
            () -> new FindServletContextRequestHandler().doHandle(yrHttpServletRequest,
                new YrHttpServletResponse(yrHttpServletRequest, new CountDownLatch(0)), yrWebContext));
    }
}