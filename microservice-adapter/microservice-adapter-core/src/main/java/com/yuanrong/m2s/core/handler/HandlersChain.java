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

import com.yuanrong.m2s.core.handler.request.RequestHandler;
import com.yuanrong.m2s.core.servlet.YrHttpServletRequest;
import com.yuanrong.m2s.core.servlet.YrHttpServletResponse;
import com.yuanrong.m2s.core.servlet.YrWebContext;

import org.apache.commons.lang3.builder.ToStringBuilder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.ServiceLoader;

/**
 * This is the entrance of handlers chain and the invoker of handle event. It does the following things.
 * <p>Hold all {@link RequestHandler} in spring container.
 * <p>Choose the specific application context based on to handle request.
 * <p>Invoke all handle.
 *
 * @since 2023/1/30
 */

public class HandlersChain {
    private final List<RequestHandler> requestHandlers;

    /**
     * Load all {@link RequestHandler} and sort them.
     */
    public HandlersChain() {
        List<RequestHandler> list = new ArrayList<>();
        for (RequestHandler requestHandler : ServiceLoader.load(RequestHandler.class)) {
            list.add(requestHandler);
        }
        Collections.sort(list);
        this.requestHandlers = list;
    }

    /**
     * Get all {@linkplain RequestHandler handlers}, choose execution context and invoke all executions.
     *
     * @param request {@linkplain YrHttpServletRequest request}.
     * @param response {@linkplain YrHttpServletResponse response}.
     * @param yrWebContext {@linkplain YrWebContext web context}.
     * @throws Exception {@link Exception}.
     */
    public void handle(YrHttpServletRequest request, YrHttpServletResponse response, YrWebContext yrWebContext)
        throws Exception {
        for (RequestHandler handler : this.requestHandlers) {
            handler.handle(request, response, yrWebContext);
        }
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}