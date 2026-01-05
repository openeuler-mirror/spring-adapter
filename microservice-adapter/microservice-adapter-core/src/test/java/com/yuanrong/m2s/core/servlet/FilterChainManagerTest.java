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

import static org.assertj.core.api.Assertions.assertThat;

import com.yuanrong.m2s.model.YrHttpRequest;

import org.junit.BeforeClass;
import org.junit.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import javax.servlet.DispatcherType;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.FilterRegistration;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;

/**
 * FilterChainManagerTest
 *
 * @since 2022/8/2
 */
public class FilterChainManagerTest {
    private static FilterChainManager chainManager;

    /**
     * TestFilter
     *
     * @since 2022/8/2
     */
    public static class TestFilter implements Filter {
        @Override
        public void init(FilterConfig filterConfig) throws ServletException {
        }

        @Override
        public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        }

        @Override
        public void destroy() {
        }
    }

    @BeforeClass
    public static void initClass() {
        // add by new Instance
        YrServletContext servletContext = new YrServletContext();
        FilterRegistration.Dynamic registration1 = servletContext.addFilter("Filter1", new TestFilter());
        registration1.addMappingForUrlPatterns(EnumSet.of(DispatcherType.REQUEST), true, "/foo");
        FilterRegistration.Dynamic registration2 = servletContext.addFilter("Filter2", new TestFilter());
        registration2.addMappingForUrlPatterns(EnumSet.of(DispatcherType.REQUEST), true, "/foo/bar");
        FilterRegistration.Dynamic registration3 = servletContext.addFilter("Filter3", new TestFilter());
        registration3.addMappingForUrlPatterns(EnumSet.of(DispatcherType.REQUEST), true, "/foo/bar/*");
        FilterRegistration.Dynamic registration4 = servletContext.addFilter("Filter4", new TestFilter());
        registration4.addMappingForUrlPatterns(EnumSet.of(DispatcherType.REQUEST), true, "/*");
        // can also add by class
        FilterRegistration.Dynamic registration5 = servletContext.addFilter("Filter5", TestFilter.class);
        registration5.addMappingForUrlPatterns(EnumSet.of(DispatcherType.REQUEST), true, "/");

        chainManager = new FilterChainManager(servletContext);
    }

    private List<FilterWrapper> getFilters(YrFilterChain chain) throws NoSuchFieldException, IllegalAccessException {
        Field field = chain.getClass().getDeclaredField("filters");
        field.setAccessible(true);
        return (List<FilterWrapper>) field.get(chain);
    }

    @Test
    public void testGetFilterChainWithNullServlet() throws NoSuchFieldException, IllegalAccessException {
        YrFilterChain filterChain = getFilterChain("/foo/bar");
        List<FilterWrapper> filterWrappers = getFilters(filterChain);
        assertThat(filterWrappers.size()).isEqualTo(3);
        assertThat(containsAll(filterWrappers, "Filter2", "Filter3", "Filter4")).isTrue();

        filterChain = getFilterChain("foo/bar");
        filterWrappers = getFilters(filterChain);
        assertThat(filterWrappers.size()).isEqualTo(3);
        assertThat(containsAll(filterWrappers, "Filter2", "Filter3", "Filter4")).isTrue();

        filterChain = getFilterChain("/foo/bar/baz");
        filterWrappers = getFilters(filterChain);
        assertThat(filterWrappers.size()).isEqualTo(2);
        assertThat(containsAll(filterWrappers, "Filter3", "Filter4")).isTrue();

        filterChain = getFilterChain("/baz");
        filterWrappers = getFilters(filterChain);
        assertThat(filterWrappers.size()).isEqualTo(1);
        assertThat(containsAll(filterWrappers, "Filter4")).isTrue();

        filterChain = getFilterChain("/");
        filterWrappers = getFilters(filterChain);
        assertThat(filterWrappers.size()).isEqualTo(2);
        assertThat(containsAll(filterWrappers, "Filter4", "Filter5")).isTrue();
    }

    private boolean containsAll(List<FilterWrapper> filterWrappers, String... names) {
        if (filterWrappers != null) {
            Set<String> filterNames = filterWrappers.stream()
                .map(FilterWrapper::getFilterConfig).map(FilterConfig::getFilterName)
                .collect(Collectors.toSet());
            return filterNames.containsAll(Arrays.asList(names));
        }
        return false;
    }

    private YrFilterChain getFilterChain(String path) {
        YrHttpRequest request = new YrHttpRequest();
        request.setPath(path);
        YrHttpServletRequest httpServletRequest = new YrHttpServletRequest(request);
        httpServletRequest.setServletContext(new YrServletContext());
        return chainManager.createFilterChain(httpServletRequest, null);
    }
}