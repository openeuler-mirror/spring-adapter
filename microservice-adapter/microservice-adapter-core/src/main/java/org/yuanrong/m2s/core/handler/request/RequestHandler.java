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

package org.yuanrong.m2s.core.handler.request;

import org.yuanrong.m2s.core.servlet.YrHttpServletRequest;
import org.yuanrong.m2s.core.servlet.YrHttpServletResponse;
import org.yuanrong.m2s.core.servlet.YrWebContext;

/**
 * A {@link RequestHandler} is an object that performs operating tasks
 * on either the request  or on the response, or both.
 * <p>Handlers can do something before service, on service or after service. They are executed in the order.
 *
 * @since 2023/1/30
 */
public interface RequestHandler extends Comparable<RequestHandler> {
    /**
     * Preprocess request and build response based on the {@linkplain YrWebContext application context}.
     *
     * @param request {@link YrHttpServletRequest}.
     * @param response {@link YrHttpServletResponse}.
     * @param yrWebContext {@link YrWebContext}.
     * @throws Exception {@link Exception}.
     */
    void preHandle(YrHttpServletRequest request, YrHttpServletResponse response, YrWebContext yrWebContext)
        throws Exception;

    /**
     * Process request and build response based on the {@linkplain YrWebContext application context}.
     *
     * @param request {@link YrHttpServletRequest}.
     * @param response {@link YrHttpServletResponse}.
     * @param yrWebContext {@link YrWebContext}.
     * @throws Exception {@link Exception}.
     */
    void handle(YrHttpServletRequest request, YrHttpServletResponse response, YrWebContext yrWebContext)
        throws Exception;

    /**
     * Postprocess request and build response based on the {@linkplain YrWebContext application context}.
     *
     * @param request {@link YrHttpServletRequest}.
     * @param response {@link YrHttpServletResponse}.
     * @param yrWebContext {@link YrWebContext}.
     * @throws Exception {@link Exception}.
     */
    void postHandle(YrHttpServletRequest request, YrHttpServletResponse response, YrWebContext yrWebContext)
        throws Exception;

    /**
     * Get execution order.
     *
     * @return {@code int} Execution order.
     */
    int getOrder();

    @Override
    default int compareTo(RequestHandler otherHandler) {
        return this.getOrder() - otherHandler.getOrder();
    }
}