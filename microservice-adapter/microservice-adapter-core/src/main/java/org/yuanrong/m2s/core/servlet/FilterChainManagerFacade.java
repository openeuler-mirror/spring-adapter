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

import javax.servlet.Servlet;
import javax.servlet.http.HttpServletRequest;

/**
 * Provides a method to create a filter chain.
 *
 * @since 2025-09-11
 */
public interface FilterChainManagerFacade {
    /**
     * Creates a filter chain for handling HTTP requests.
     *
     * @param request The HTTP request object
     * @param servlet The servlet that will handle the request
     * @return A filter chain containing all applicable filters
     */
    YrFilterChain createFilterChain(final HttpServletRequest request, Servlet servlet);
}
