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

import org.yuanrong.m2s.core.util.YrHttpServletConvert;
import org.yuanrong.m2s.model.YrHttpRequestType;
import org.yuanrong.m2s.utils.SecurityUtils;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;

import javax.servlet.DispatcherType;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;

/**
 * Wrapper of servlet filter
 *
 * @since 2025-08-08
 */
@Getter
@Slf4j
public class FilterWrapper {
    private static final String FILTER_TYPE = "org.yuanrong.filtertype";

    /**
     * Filter Type: Function
     */
    private static final String FILTER_TYPE_FUNCTION = "org.yuanrong.filtertype.function";

    private volatile boolean isInitialized = false;

    private final Filter filter;

    private final YrFilterConfig filterConfig;

    private final YrFilterRegistration filterRegistration;

    FilterWrapper(YrServletContext servletContext, String filterName, Filter filter) {
        this.filter = filter;
        filterConfig = new YrFilterConfig(filterName, servletContext);
        filterRegistration = new YrFilterRegistration(filterName, filter);
        if (filter.getClass().isAnnotationPresent(WebFilter.class)) {
            filterRegistration.constructRegistrationWithAnnotation(filterName, filter);
        }
    }

    private synchronized void init() throws ServletException {
        if (this.isInitialized) {
            return;
        }
        this.getFilter().init(filterConfig);
        this.isInitialized = true;
    }

    void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
        throws ServletException, IOException {
        if (!isInitialized) {
            init();
        }
        log.debug("start do filter {}, dispatcherType {}",
            SecurityUtils.replaceCrlf(filterConfig.getFilterName()),
            SecurityUtils.replaceCrlf(request.getDispatcherType().toString()));
        filter.doFilter(request, response, chain);
        log.debug("end of filter {}, ", SecurityUtils.replaceCrlf(filterConfig.getFilterName()));
    }

    void addFilterToChainForURLMapping(YrFilterChain filterChain, final HttpServletRequest request) {
        if (!checkDispatcherValid(request.getDispatcherType())) {
            return;
        }
        for (String urlPattern : filterRegistration.getUrlPatternList()) {
            if (filterRegistration.isMappedURL(urlPattern, request.getRequestURI())) {
                filterChain.addFilter(this);
            }
        }
    }

    boolean addFilterToChainForRequestTypeMapping(YrFilterChain filterChain, final HttpServletRequest request) {
        if (!checkDispatcherValid(request.getDispatcherType())) {
            // no need to addFilterToChainForURLMapping
            return true;
        }
        if (request.getAttribute(YrHttpServletConvert.YR_REQUEST_TYPE) != YrHttpRequestType.FUNCTION) {
            return false;
        }
        if (FILTER_TYPE_FUNCTION.equals(filterRegistration.getInitParameter(FILTER_TYPE))) {
            log.debug("add filter with YrHttpRequestType.FUNCTION");
            filterChain.addFilter(this);
            return true;
        }
        return false;
    }

    private boolean checkDispatcherValid(DispatcherType type) {
        return filterRegistration.getDispatcherTypes().size() == 0 || filterRegistration.isSupportedDispatcherType(
            type);
    }
}
