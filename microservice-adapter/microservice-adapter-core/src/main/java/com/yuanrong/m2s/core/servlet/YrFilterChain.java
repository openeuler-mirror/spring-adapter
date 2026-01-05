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

package com.yuanrong.m2s.core.servlet;

import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;

/**
 * Filters use the YrFilterChain to invoke the next filter in the chain
 *
 * @since 2025-08-08
 */
@Slf4j
public class YrFilterChain implements FilterChain {
    private List<FilterWrapper> filters = new ArrayList<>();

    private int currentFilter = -1;

    void addFilter(FilterWrapper filter) {
        filters.add(filter);
    }

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse)
        throws IOException, ServletException {
        currentFilter++;
        if (currentFilter < filters.size()) {
            FilterWrapper filterWrapper = filters.get(currentFilter);
            if (!filterWrapper.getFilterRegistration().isSupportedDispatcherType(servletRequest.getDispatcherType())) {
                this.doFilter(servletRequest, servletResponse);
            }
            filterWrapper.doFilter(servletRequest, servletResponse, this);
        }
    }
}
