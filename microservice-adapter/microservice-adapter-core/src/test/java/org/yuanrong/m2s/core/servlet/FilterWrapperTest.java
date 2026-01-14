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

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import javax.servlet.DispatcherType;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;

/**
 * Test of FilterWrapper
 *
 * @since 2025-08-25
 */
public class FilterWrapperTest {
    @WebFilter(filterName = "TestFilter", urlPatterns = {"/*"})
    public static class TestFilter implements Filter {
        @Override
        public void init(FilterConfig filterConfig) {
        }

        @Override
        public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) {
        }

        @Override
        public void destroy() {
        }
    }

    @Test
    public void testFilterHolderWithAnnotationFilter() {
        FilterWrapper wrapper = new FilterWrapper(null, "test", new TestFilter());

        assertThat(wrapper.getFilterRegistration().getClassName()).isEqualTo(TestFilter.class.getName());
        assertThat(wrapper.getFilterRegistration().getName()).isEqualTo("TestFilter");
        assertThat(wrapper.getFilterRegistration().getName()).isEqualTo("TestFilter");
        assertThat(wrapper.getFilterRegistration().getUrlPatternMappings().size()).isEqualTo(1);
        assertThat(wrapper.getFilterRegistration().getUrlPatternMappings().toArray()[0]).isEqualTo("/*");
    }

    @Test
    public void testSetInitParameters() {
        FilterWrapper wrapper = new FilterWrapper(null, "test", new TestFilter());
        YrFilterRegistration registration = wrapper.getFilterRegistration();
        assertThat(registration.getInitParameters().size()).isEqualTo(0);
        assertThat(registration.setInitParameter("name1", "value1")).isTrue();
        assertThat(registration.setInitParameter("name2", "value2")).isTrue();
        assertThat(registration.setInitParameter("name1", "value1_new")).isFalse(); // repeat name1
        assertThat(registration.getInitParameter("name1")).isEqualTo("value1"); // repeat invalid

        Map<String, String> parameters = new HashMap<>();
        parameters.put("name2", "value2_new"); // repeat name2
        parameters.put("name3", "value3");
        Set<String> conflictNames = registration.setInitParameters(parameters);
        assertThat(conflictNames.size()).isEqualTo(1); // only repeat name2
        assertThat(conflictNames.contains("name2")).isTrue(); // repeat name2
        assertThat(registration.getInitParameter("name2")).isEqualTo("value2"); // repeat invalid
    }

    @Test
    public void testCheckPatternValid() {
        FilterWrapper wrapper = new FilterWrapper(null, "test", new TestFilter());
        YrFilterRegistration registration = wrapper.getFilterRegistration();

        registration.addMappingForUrlPatterns(null, true,
            "/", // 没有通配符
            "part1/part2/part3", // 没有通配符
            "part1/part2/*",  // 通配符在结尾
            "part1/*/part3",  // 通配符不在结尾
            "*",  // 只有通配符
            "",   // 空字符串
            "part1/*/*",  // 多个通配符
            "part1/ *"); // 存在空格

        assertThat(registration.getUrlPatternList()).doesNotContain("part1/*/part3");
        assertThat(registration.getUrlPatternList()).doesNotContain("part1/*/*");
    }

    @Test
    public void testMappedURL() {
        FilterWrapper wrapper = new FilterWrapper(null, "test", new TestFilter());
        YrFilterRegistration registration = wrapper.getFilterRegistration();
        assertTrue(registration.isMappedURL("/exact/match", "/exact/match"));
        // testCaseInsensitiveMatch
        assertTrue(registration.isMappedURL("/exact/match", "/EXACT/MATCH"));
        // testLeadingSlashIgnored
        assertTrue(registration.isMappedURL("exact/match", "/exact/match"));
        assertTrue(registration.isMappedURL("/exact/match", "exact/match"));
        // testPartialMatchWithWildcard
        assertTrue(registration.isMappedURL("*", "/any/path"));
        assertTrue(registration.isMappedURL("/any/*", "/any/path"));
        assertTrue(registration.isMappedURL("/partial/*", "/partial/match"));
        // testPartialMismatch
        assertFalse(registration.isMappedURL("/partial/match", "/partial/different"));
        // testLengthMismatch
        assertFalse(registration.isMappedURL("/short", "/shorter/path"));
    }

    @Test
    public void testSetBasicProperties() {
        YrServletContext servletContext = new YrServletContext();
        FilterWrapper wrapper = new FilterWrapper(servletContext, "test", new TestFilter());
        assertThat(wrapper.getFilterRegistration().getUrlPatternList().size()).isEqualTo(1);
        assertThat(wrapper.getFilterRegistration().isAsyncSupported()).isEqualTo(false);
        wrapper.getFilterRegistration().addMappingForUrlPatterns(null, true);
        assertThat(wrapper.getFilterRegistration().getDispatcherTypes()).contains(DispatcherType.REQUEST);
    }
}