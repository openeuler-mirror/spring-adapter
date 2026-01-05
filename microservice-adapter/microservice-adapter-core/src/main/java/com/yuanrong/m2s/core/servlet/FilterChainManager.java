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

import java.util.Map;
import java.util.Optional;

import javax.servlet.Filter;
import javax.servlet.Servlet;
import javax.servlet.http.HttpServletRequest;

/**
 * FilterChain Manager
 *
 * @since 2021/12/21
 */
public class FilterChainManager implements FilterChainManagerFacade {
    /**
     * YuanRong ServletContext
     */
    protected YrServletContext servletContext;

    private final Map<String, FilterWrapper> filters;

    public FilterChainManager(YrServletContext context) {
        this.servletContext = context;
        this.filters = context.getFilters();
    }

    @Override
    public YrFilterChain createFilterChain(final HttpServletRequest request, Servlet servlet) {
        YrFilterChain filterChain = new YrFilterChain();
        // 将filters里所有符合要求的filter加入
        for (FilterWrapper filterWrapper : filters.values()) {
            // 元戎自定义类型Filter，用于通过service/method调用的场景，该场景下没有请求路径，不用再走UrlPatternMapping
            if (filterWrapper.addFilterToChainForRequestTypeMapping(filterChain, request)) {
                continue;
            }
            filterWrapper.addFilterToChainForURLMapping(filterChain, request);
        }

        // 使用传入servlet，构造执行调用的filter(DispatcherServlet)；最后一个加入的filter是最先被执行的
        Optional<YrServletRegistration> optionalYrServletRegistration = findRegistration(servlet);
        if (optionalYrServletRegistration.isPresent()) {
            YrServletRegistration registration = optionalYrServletRegistration.get();
            Filter dispatcherServletFilter = new ServletExecutionFilter(registration);
            filterChain.addFilter(
                new FilterWrapper(servletContext, ServletExecutionFilter.class.getName(), dispatcherServletFilter));
        }
        return filterChain;
    }

    private Optional<YrServletRegistration> findRegistration(Servlet servlet) {
        Map<String, YrServletRegistration> servletRegistrationMap = servletContext.getServletRegistrations();
        for (YrServletRegistration registration : servletRegistrationMap.values()) {
            if (servlet.equals(registration.getServlet())) {
                return Optional.of(registration);
            }
        }
        return Optional.empty();
    }
}
