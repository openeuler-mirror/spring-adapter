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
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.yuanrong.m2s.model.YrHttpRequest;

import org.junit.Assert;
import org.junit.Test;
import org.springframework.web.servlet.DispatcherServlet;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import javax.servlet.Servlet;
import javax.servlet.ServletRegistration;

/**
 * YrServletRegistrationTest
 *
 * @since 2022/8/9
 */
public class YrServletRegistrationTest {
    @Test
    public void testGetName() {
        assertThat(new YrServletRegistration("name", null, null).getName()).isEqualTo("name");
    }

    @Test
    public void testGetRunAsRole() {
        ServletRegistration.Dynamic registration = new YrServletRegistration("name", null, null);
        assertThat(registration.getRunAsRole()).isEqualTo(null);

        registration.setRunAsRole("role");
        assertThat(registration.getRunAsRole()).isEqualTo("role");
    }

    @Test
    public void testLoadOnStartup() {
        YrServletRegistration registration1 = new YrServletRegistration("name1", null, null);
        assertThat(registration1.getLoadOnStartup()).isEqualTo(-1);

        YrServletRegistration registration2 = new YrServletRegistration("name2", null, null);
        registration2.setLoadOnStartup(1);
        assertThat(registration2.getLoadOnStartup()).isEqualTo(1);

        // test compare with loadOnStartup
        assertThat(((Comparable<YrServletRegistration>) registration1).compareTo(registration2)).isLessThan(0);
    }

    @Test
    public void testEqualsAndHashCode() {
        // equals
        YrServletRegistration registration1 = new YrServletRegistration("name1", null, null);
        YrServletRegistration registration2 = new YrServletRegistration("name1", null, null);
        assertThat(
            registration1.equals(registration2) && registration1.hashCode() == registration2.hashCode()).isTrue();

        Servlet servlet1 = new DispatcherServlet();
        YrServletRegistration registration3 = new YrServletRegistration("name1", servlet1, null);
        YrServletRegistration registration4 = new YrServletRegistration("name1", servlet1, null);
        assertThat(
            registration3.equals(registration4) && registration3.hashCode() == registration4.hashCode()).isTrue();

        // not equals
        YrServletRegistration registration5 = new YrServletRegistration("name1", null, null);
        YrServletRegistration registration6 = new YrServletRegistration("name2", null, null);
        assertThat(registration5.equals(registration6)).isFalse();
        assertThat(registration5.hashCode() == registration6.hashCode()).isFalse();

        YrServletRegistration registration7 = new YrServletRegistration("name1", new DispatcherServlet(), null);
        YrServletRegistration registration8 = new YrServletRegistration("name2", new DispatcherServlet(), null);
        assertThat(registration7.equals(registration8)).isFalse();
        assertThat(registration7.hashCode() == registration8.hashCode()).isFalse();
    }

    @Test
    public void testAddMapping() {
        ServletRegistration registration = new YrServletRegistration("name", null, null);
        Set<String> conflicts = registration.addMapping("aaa", "bbb", "ccc", "aaa", "ccc");
        Set<String> set = new HashSet<>();
        set.add("aaa");
        set.add("bbb");
        set.add("ccc");
        // assert add result
        assertThat(set.containsAll(registration.getMappings())).isTrue();
        // assert conflicts
        assertThat(conflicts.contains("aaa")).isTrue();
        assertThat(conflicts.contains("bbb")).isFalse();
        assertThat(conflicts.contains("ccc")).isTrue();
    }

    @Test
    public void testSetInitParameter() {
        ServletRegistration registration = new YrServletRegistration("name", null, null);
        boolean isUpdate1 = registration.setInitParameter("name1", "value1");
        boolean isUpdate2 = registration.setInitParameter("name2", "value2");
        boolean isUpdate3 = registration.setInitParameter("name2", "value3");
        // add result
        assertThat(isUpdate1).isTrue();
        assertThat(isUpdate2).isTrue();
        assertThat(isUpdate3).isFalse();
        Set<String> set = new HashSet<>();
        set.add("name1");
        set.add("name2");
        assertThat(set.containsAll(registration.getInitParameters().keySet())).isTrue();
        // get value
        assertThat(registration.getInitParameter("name1")).isEqualTo("value1"); // test get normally
        assertThat(registration.getInitParameter("name2")).isEqualTo("value2"); // test get no update
        assertThat(registration.getInitParameter("other")).isEqualTo(null); // test a no exist name
    }

    @Test
    public void testSetInitParameterWithNull() {
        ServletRegistration registration = new YrServletRegistration("name", null, null);
        assertThatThrownBy(() -> registration.setInitParameter("name1", null)).isInstanceOf(
            IllegalArgumentException.class);
        assertThatThrownBy(() -> registration.setInitParameter(null, "value2")).isInstanceOf(
            IllegalArgumentException.class);
        assertThatThrownBy(() -> registration.setInitParameter(null, null)).isInstanceOf(
            IllegalArgumentException.class);
        assertThat(registration.getInitParameters().size()).isEqualTo(0);
    }

    @Test
    public void testSetInitParameters() {
        ServletRegistration registration = new YrServletRegistration("name", null, null);
        Map<String, String> params1 = new HashMap<>();
        params1.put("name1", "value1");
        params1.put("name2", "value2");
        Set<String> conflict1 = registration.setInitParameters(params1);
        Set<String> set = new HashSet<>();
        set.add("name1");
        set.add("name2");
        // add result
        assertThat(set.containsAll(registration.getInitParameters().keySet())).isTrue();
        // add conflict
        assertThat(conflict1.isEmpty()).isTrue();
        // get value
        assertThat(registration.getInitParameter("name1")).isEqualTo("value1"); // test get normally
        assertThat(registration.getInitParameter("name2")).isEqualTo("value2"); // test get normally
        assertThat(registration.getInitParameter("other")).isEqualTo(null); // test a no exist name

        Map<String, String> params2 = new HashMap<>();
        params2.put("name2", "new_value2");
        params2.put("name3", "value3");
        Set<String> conflict2 = registration.setInitParameters(params2);
        // add result
        Set<String> set2 = new HashSet<>();
        set2.add("name1");
        set2.add("name2");
        set2.add("name3");
        assertThat(set2.containsAll(registration.getInitParameters().keySet())).isTrue();
        // add conflict
        Set<String> set3 = new HashSet<>();
        set3.add("name2");
        assertThat(set3.containsAll(conflict2)).isTrue();
        // get value
        assertThat(registration.getInitParameter("name1")).isEqualTo("value1"); // test get old add normally
        assertThat(registration.getInitParameter("name3")).isEqualTo("value3"); // test get new add normally
        assertThat(registration.getInitParameter("name2")).isEqualTo("value2"); // test get no update
    }

    @Test
    public void testSetInitParametersWithNull() {
        ServletRegistration registration = new YrServletRegistration("name", null, null);
        // add normally
        Map<String, String> params1 = new HashMap<>();
        params1.put("name1", "value1");
        params1.put("name2", "value2");
        registration.setInitParameters(params1);
        // add contains null key
        Map<String, String> params2 = new HashMap<>();
        params2.put("name3", "value2");
        params2.put(null, "value1");
        assertThatThrownBy(() -> registration.setInitParameters(params2)).isInstanceOf(IllegalArgumentException.class);
        Set<String> set = new HashSet<>();
        set.add("name1");
        set.add("name2");
        assertThat(set.containsAll(registration.getInitParameters().keySet())).isTrue();
        // add contains null value
        Map<String, String> params3 = new HashMap<>();
        params3.put("name3", "value2");
        params3.put("name2", null);
        assertThatThrownBy(() -> registration.setInitParameters(params3)).isInstanceOf(IllegalArgumentException.class);
        assertThat(set.containsAll(registration.getInitParameters().keySet())).isTrue();
        // add contains null key and null value
        Map<String, String> params4 = new HashMap<>();
        params4.put("name3", "value3");
        params4.put(null, null);
        params4.put("name4", "value4");
        assertThatThrownBy(() -> registration.setInitParameters(params4)).isInstanceOf(IllegalArgumentException.class);
        assertThat(set.containsAll(registration.getInitParameters().keySet())).isTrue();
    }

    @Test
    public void testGetInitParametersWithAdd() {
        ServletRegistration registration = new YrServletRegistration("name", null, null);
        // add normally
        Map<String, String> params1 = new HashMap<>();
        params1.put("name1", "value1");
        params1.put("name2", "value2");
        registration.setInitParameters(params1);
        // try add by getInitParameters
        assertThatThrownBy(() -> registration.getInitParameters().put("name3", "value3")).isInstanceOf(
            UnsupportedOperationException.class);
        Set<String> set = new HashSet<>();
        set.add("name1");
        set.add("name2");
        assertThat(set.containsAll(registration.getInitParameters().keySet())).isTrue();
    }

    @Test
    public void should_return_correct_servlet_path() {
        YrServletRegistration registration = new YrServletRegistration("test", null, null);
        registration.addMapping("/test", "/", "/*", "/test/", "/mock/*");

        YrHttpRequest req1 = new YrHttpRequest();
        req1.setPath("/test/test");
        Assert.assertEquals("/test", registration.getServletPath(new YrHttpServletRequest(req1)));

        YrHttpRequest req2 = new YrHttpRequest();
        req2.setPath("/mock/test");
        Assert.assertEquals("/mock", registration.getServletPath(new YrHttpServletRequest(req2)));

        YrHttpRequest req3 = new YrHttpRequest();
        req3.setPath("/testmock");
        Assert.assertEquals("", registration.getServletPath(new YrHttpServletRequest(req3)));

        YrHttpRequest req4 = new YrHttpRequest();
        req4.setPath("/test");
        Assert.assertEquals("", registration.getServletPath(new YrHttpServletRequest(req4)));

        YrHttpRequest req5 = new YrHttpRequest();
        req5.setPath("/mock");
        Assert.assertEquals("", registration.getServletPath(new YrHttpServletRequest(req5)));
    }
}