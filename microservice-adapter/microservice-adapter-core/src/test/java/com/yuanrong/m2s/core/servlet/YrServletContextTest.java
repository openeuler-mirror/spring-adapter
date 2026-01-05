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
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.yuanrong.m2s.core.State;
import com.yuanrong.m2s.exception.FunctionRuntimeException;
import com.yuanrong.m2s.model.YrHttpRequest;

import org.junit.Assert;
import org.junit.Test;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.springframework.web.servlet.DispatcherServlet;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CountDownLatch;

import javax.servlet.DispatcherType;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.FilterRegistration;
import javax.servlet.RequestDispatcher;
import javax.servlet.Servlet;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.ServletRegistration;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.SessionTrackingMode;

/**
 * YrServletContextTest
 *
 * @since 2022/8/11
 */
public class YrServletContextTest {
    /**
     * TestFilter
     *
     * @since 2022/8/11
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

    /**
     * TestNoDefConsFilter
     *
     * @since 2022/8/11
     */
    public static class TestNoDefConsFilter extends TestFilter {
        /**
         * TestNoDefConsFilter
         *
         * @param name name
         */
        public TestNoDefConsFilter(String name) {
        }
    }

    /**
     * TestNoPubConsFilter
     *
     * @since 2022/8/11
     */
    public static class TestNoPubConsFilter extends TestFilter {
        private TestNoPubConsFilter() {
        }
    }

    @Test
    public void testGetRealPath() {
        ServletContext context = new YrServletContext();
        assertThat(context.getRealPath("test-path").endsWith("test-path")).isTrue();
        assertThat(context.getRealPath("t est").endsWith("t est")).isTrue();
    }

    @Test
    public void testAddServlet() throws ServletException {
        ServletContext context = new YrServletContext();
        Servlet servlet1 = new DispatcherServlet();
        context.addServlet("AServlet", servlet1);
        context.addServlet("BServlet", DispatcherServlet.class);
        context.addServlet("CServlet", "org.springframework.web.servlet.DispatcherServlet");
        Assert.assertThrows(FunctionRuntimeException.class,
            () -> context.addServlet("DServlet", "org.springframework.web.servlet.TestNotServlet"));

        // getServlet is Deprecated, return null
        assertThat(context.getServlet("AServlet")).isNull();
        assertThat(context.getServlet("BServlet")).isNull();
        assertThat(context.getServlet("CServlet")).isNull();

        YrServletRegistration aServlet = (YrServletRegistration) context.getServletRegistration("AServlet");
        YrServletRegistration bServlet = (YrServletRegistration) context.getServletRegistration("BServlet");
        YrServletRegistration cServlet = (YrServletRegistration) context.getServletRegistration("CServlet");
        assertThat(aServlet.getServlet()).isEqualTo(servlet1);
        assertThat(bServlet.getServlet()).isNotNull();
        assertThat(cServlet.getServlet()).isNotNull();

        // getServlets is Deprecated, so the count of getServlets is 0
        int servletCount = 0;
        Enumeration<Servlet> servlets = context.getServlets();
        while (servlets.hasMoreElements()) {
            servlets.nextElement();
            servletCount++;
        }
        assertThat(servletCount).isEqualTo(0);

        // getServletRegistrations is NORMAL, return real count
        assertThat(context.getServletRegistrations().size()).isEqualTo(3);
    }

    @Test
    public void testAddFilter() {
        ServletContext context = new YrServletContext();
        TestFilter filter = new TestFilter();
        FilterRegistration.Dynamic reg1 = context.addFilter("AFilter", filter);
        FilterRegistration.Dynamic repeatReg1 = context.addFilter("AFilter", filter);
        FilterRegistration.Dynamic reg2 = context.addFilter("BFilter", TestFilter.class);
        FilterRegistration.Dynamic reg3 = context.addFilter("CFilter",
            "com.yuanrong.m2s.core.servlet.YrServletContextTest$TestFilter");

        FilterRegistration aFilter = context.getFilterRegistration("AFilter");
        FilterRegistration bFilter = context.getFilterRegistration("BFilter");
        FilterRegistration cFilter = context.getFilterRegistration("CFilter");

        assertThat(repeatReg1).isNull();
        assertThat(reg1).isEqualTo(aFilter);
        assertThat(reg2).isEqualTo(bFilter);
        assertThat(reg3).isEqualTo(cFilter);
        assertThat(context.getFilterRegistrations().size()).isEqualTo(3);
    }

    @Test
    public void testAddFilterWithoutDefaultConstructor() {
        ServletContext context = new YrServletContext();
        FilterRegistration.Dynamic reg1 = context.addFilter("AFilter", TestNoDefConsFilter.class.getName());
        FilterRegistration.Dynamic reg2 = context.addFilter("AFilter", TestNoPubConsFilter.class.getName());

        assertThat(reg1).isNull();
        assertThat(reg2).isNull();

        Assert.assertThrows(IllegalStateException.class,
            () -> context.addFilter("NFilter", "com.not.TestClass"));
    }

    @Test
    public void testGetVersionAndInfo() {
        ServletContext context = new YrServletContext();
        assertThat(context.getMajorVersion()).isEqualTo(YrServletContext.SERVLET_API_MAJOR_VERSION);
        assertThat(context.getMinorVersion()).isEqualTo(YrServletContext.SERVLET_API_MINOR_VERSION);
        assertThat(context.getEffectiveMajorVersion()).isEqualTo(YrServletContext.SERVLET_API_MAJOR_VERSION);
        assertThat(context.getEffectiveMinorVersion()).isEqualTo(YrServletContext.SERVLET_API_MINOR_VERSION);
        assertThat(context.getServerInfo()).isEqualTo(YrServletContext.SERVER_INFO);
    }

    @Test
    public void testGetMimeType() {
        ServletContext context = new YrServletContext();
        assertThat(context.getMimeType("test.html")).isEqualTo("text/html");
        assertThat(context.getMimeType(File.pathSeparator + "test.txt")).isEqualTo("text/plain");
        assertThat(context.getMimeType("https://test.other")).isEqualTo("application/octet-stream");
        assertThat(context.getMimeType("test")).isEqualTo(null);
        assertThat(context.getMimeType("")).isEqualTo(null);
    }

    @Test
    public void testGetServletForPath() {
        YrServletContext context = new YrServletContext();
        Servlet srv1 = new DispatcherServlet();
        Servlet srv2 = new DispatcherServlet();

        ServletRegistration.Dynamic reg1 = context.addServlet("srv1", srv1);
        ServletRegistration.Dynamic reg2 = context.addServlet("srv2", srv2);

        reg1.addMapping("/srv1");
        reg2.addMapping("/srv2");

        YrHttpRequest req1 = new YrHttpRequest();
        req1.setPath("/srv1/hello");
        assertThat(context.getServletRegByRequest(req1).get().getServlet()).isEqualTo(srv1);

        YrHttpRequest req2 = new YrHttpRequest();
        req2.setPath("/srv1/hello/test");
        assertThat(context.getServletRegByRequest(req2).get().getServlet()).isEqualTo(srv1);

        YrHttpRequest req3 = new YrHttpRequest();
        req3.setPath("/srv2");
        assertThat(context.getServletRegByRequest(req3).get().getServlet()).isEqualTo(srv2);

        YrHttpRequest req4 = new YrHttpRequest();
        req4.setPath("/srv2/hello");
        assertThat(context.getServletRegByRequest(req4).get().getServlet()).isEqualTo(srv2);

        YrHttpRequest req5 = new YrHttpRequest();
        req5.setPath("/srv3");
        assertThat(context.getServletRegByRequest(req5).isPresent()).isFalse();

        YrHttpRequest req6 = new YrHttpRequest();
        req6.setPath("");
        assertThat(context.getServletRegByRequest(req6).isPresent()).isFalse();

        reg2.addMapping("/");
        YrHttpRequest req7 = new YrHttpRequest();
        req7.setPath("/srv3");
        assertThat(context.getServletRegByRequest(req7).get().getServlet()).isEqualTo(srv2);
    }

    /**
     * Jalor场景，会依次初始化cxfServlet、CXFServlet、dispatcherServlet，如果映射路径相同，那么先初始化的Servlet优先级高
     */
    @Test
    public void testGetServletForPathWithJalor() {
        YrServletContext context = new YrServletContext();
        DispatcherServlet servlet1 = new DispatcherServlet();
        ServletRegistration.Dynamic reg1 = context.addServlet("cxfServlet", servlet1);
        reg1.addMapping("/srv1");

        ServletRegistration.Dynamic reg2 = context.addServlet("CXFServlet", new DispatcherServlet());
        reg2.addMapping("/srv1");

        ServletRegistration.Dynamic reg3 = context.addServlet("dispatcherServlet", new DispatcherServlet());
        reg3.addMapping("/srv3");

        YrHttpRequest req1 = new YrHttpRequest();
        req1.setPath("/srv1");
        assertThat(context.getServletRegByRequest(req1).isPresent()).isTrue();
        assertThat(context.getServletRegByRequest(req1).get().getServlet()).isEqualTo(servlet1);

        YrHttpRequest req2 = new YrHttpRequest();
        req2.setPath("/srv3");
        assertThat(context.getServletRegByRequest(req2).isPresent()).isTrue();
    }

    @Test
    public void testGetInitParameter() {
        ServletContext context = new YrServletContext();
        context.setInitParameter("name1", "value1");
        context.setInitParameter("name2", "value2");
        context.setInitParameter("name1", "new_value1");

        assertThat(context.getInitParameter("name1")).isEqualTo("new_value1");
        assertThat(context.getInitParameter("name2")).isEqualTo("value2");
    }

    /**
     * 测试空实现方法，后边若实现了方法可再修改此处用例
     */
    @Test
    public void testEmptyImplMethod() {
        ServletContext context = new YrServletContext();
        assertThat(context.getJspConfigDescriptor()).isNull();
        assertThat(context.getServletContextName()).isNull();
        assertThatThrownBy(() -> context.getResourcePaths("")).isInstanceOf(IllegalArgumentException.class);
    }

    /**
     * {@link YrServletContext#getResourcePaths(String)} test.
     */
    @Test
    public void should_return_correct_path_set() {
        YrServletContext servletContext = new YrServletContext();
        String path = Objects.requireNonNull(YrServletContextTest.class.getClassLoader().getResource("mock-resources"))
            .getPath();
        System.setProperty("RUNTIME_CODE_ROOT", path);
        Assert.assertEquals(newSet("/WEB-INF/", "/WEB-INF2/"), servletContext.getResourcePaths("/"));
        Assert.assertEquals(newSet("/WEB-INF/1", "/WEB-INF/1D/"), servletContext.getResourcePaths("/WEB-INF"));
        Assert.assertEquals(newSet("/WEB-INF/1", "/WEB-INF/1D/"), servletContext.getResourcePaths("/WEB-INF/"));
        Assert.assertEquals(newSet("/WEB-INF/1D/2", "/WEB-INF/1D/2D/"), servletContext.getResourcePaths("/WEB-INF/1D"));
        Assert.assertNull(servletContext.getResourcePaths("/WEB-INF/1"));
        Assert.assertNull(servletContext.getResourcePaths("/WEB-INF/1/"));
        Assert.assertNull(servletContext.getResourcePaths("/WEB-INF/222"));
        Assert.assertEquals(newSet("/WEB-INF2/11D/22D/33"), servletContext.getResourcePaths("/WEB-INF2/11D/22D"));
        Assert.assertEquals(newSet("/WEB-INF/1", "/WEB-INF/1D/"), servletContext.getResourcePaths("/./WEB-INF"));
        Assert.assertEquals(newSet("/WEB-INF/", "/WEB-INF2/"), servletContext.getResourcePaths("/./WEB-INF/../"));
        System.clearProperty("RUNTIME_CODE_ROOT");
    }

    /**
     * {@link YrServletContext#getResourcePaths(String)} test.
     */
    @Test
    public void should_throw_exception_when_path_illegal() {
        YrServletContext servletContext = new YrServletContext();
        String path = Objects.requireNonNull(YrServletContextTest.class.getClassLoader().getResource("mock-resources"))
            .getPath();
        System.setProperty("RUNTIME_CODE_ROOT", path);
        Assert.assertThrows(IllegalArgumentException.class, () -> servletContext.getResourcePaths(""));
        Assert.assertThrows(IllegalArgumentException.class, () -> servletContext.getResourcePaths("/../"));
        Assert.assertThrows(IllegalArgumentException.class,
            () -> servletContext.getResourcePaths("/../mock-resources/WEB-INF"));
        System.clearProperty("RUNTIME_CODE_ROOT");
    }

    private Set<String> newSet(String... args) {
        return new HashSet<>(Arrays.asList(args));
    }

    @Test
    public void testGetDispatcher() throws Exception {
        YrServletContext servletContext = new YrServletContext();
        Assert.assertNull(servletContext.getRequestDispatcher("/test"));
        Assert.assertNull(servletContext.getNamedDispatcher("test"));

        ServletMapper servletMapper = Mockito.mock(ServletMapper.class);
        YrServletContext yrServletContext = new YrServletContext();
        Field mapperField = yrServletContext.getClass().getDeclaredField("servletMapper");
        mapperField.setAccessible(true);
        mapperField.set(yrServletContext, servletMapper);
        mapperField.setAccessible(false);
        YrWebContext yrWebContext = new YrWebContext();
        FilterChainManager filterChainManager = Mockito.mock(FilterChainManager.class);
        Mockito.doReturn(Mockito.mock(YrFilterChain.class))
            .when(filterChainManager)
            .createFilterChain(Mockito.any(), Mockito.any());
        yrWebContext.setFilterChainManager(filterChainManager);
        yrServletContext.setYrWebContext(yrWebContext);
        Optional<YrServletRegistration> servletRegistration = Optional.of(
            new YrServletRegistration("name", Mockito.mock(Servlet.class), yrServletContext));
        Mockito.when(servletMapper.findServletRegByPath(Mockito.anyString())).thenReturn(servletRegistration);
        Mockito.when(servletMapper.findServletRegByName(Mockito.anyString())).thenReturn(servletRegistration);
        RequestDispatcher requestDispatcher = yrServletContext.getRequestDispatcher("/test");
        Assert.assertNotNull(requestDispatcher);
        YrHttpServletRequest yrHttpServletRequest = new YrHttpServletRequest(new YrHttpRequest());
        YrHttpServletResponse yrHttpServletResponse = new YrHttpServletResponse(yrHttpServletRequest,
            new CountDownLatch(0));
        requestDispatcher.forward(yrHttpServletRequest, yrHttpServletResponse);
        Assert.assertThrows(IllegalStateException.class,
            () -> requestDispatcher.forward(Mockito.mock(ServletRequest.class), yrHttpServletResponse));
        requestDispatcher.include(yrHttpServletRequest, yrHttpServletResponse);
        Assert.assertNotNull(yrServletContext.getNamedDispatcher("test"));
        Assert.assertEquals(DispatcherType.FORWARD,
            yrHttpServletRequest.getAttribute(YrHttpServletRequest.DISPATCHER_TYPE_ATTRIBUTE));
    }

    @Test
    public void testAttribute() throws Exception {
        YrServletContext servletContext = new YrServletContext();
        servletContext.setAttribute("key", "value");
        servletContext.addListener(new TestEventListener());
        servletContext.addListener(TestEventListener.class.getName());
        servletContext.addListener(TestEventListener.class);

        servletContext.setAttribute("key", "value");
        servletContext.setAttribute("key1", "value");
        servletContext.removeAttribute("key");
        Assert.assertNull(servletContext.getAttribute("key"));
        Assert.assertEquals("value", servletContext.getAttribute("key1"));

        Assert.assertThrows(NullPointerException.class, () -> servletContext.setAttribute(null, null));
        servletContext.setAttribute("test", null);

        TestEventListener testEventListener = Mockito.mock(TestEventListener.class);
        servletContext.addListener(testEventListener);
        PowerMockito.doThrow(new RuntimeException()).when(testEventListener).attributeReplaced(Mockito.any());
        PowerMockito.doThrow(new RuntimeException()).when(testEventListener).attributeAdded(Mockito.any());
        PowerMockito.doThrow(new RuntimeException()).when(testEventListener).attributeRemoved(Mockito.any());
        servletContext.setAttribute("key", "value");
        servletContext.setAttribute("key1", "value");
        servletContext.removeAttribute("key1");
    }

    @Test
    public void testSessionTrackingModes() {
        YrServletContext servletContext = new YrServletContext();
        servletContext.setSessionTrackingModes(Collections.singleton(SessionTrackingMode.COOKIE));
        Assert.assertEquals(SessionTrackingMode.COOKIE,
            servletContext.getEffectiveSessionTrackingModes().iterator().next());

        Assert.assertThrows(IllegalArgumentException.class,
            () -> servletContext.setSessionTrackingModes(Collections.emptySet()));

        HashSet<SessionTrackingMode> set = new HashSet<>();
        set.add(SessionTrackingMode.COOKIE);
        set.add(SessionTrackingMode.SSL);
        Assert.assertThrows(IllegalArgumentException.class, () -> servletContext.setSessionTrackingModes(set));

        servletContext.state.set(State.READY);
        Assert.assertThrows(IllegalStateException.class,
            () -> servletContext.setSessionTrackingModes(Collections.singleton(SessionTrackingMode.COOKIE)));
    }

    @Test
    public void testStateInitializedException() {
        YrServletContext servletContext = new YrServletContext();
        servletContext.state.set(State.READY);

        Assert.assertThrows(IllegalStateException.class, () -> servletContext.setSessionTimeout(22));
        Assert.assertThrows(IllegalStateException.class,
            () -> servletContext.setRequestCharacterEncoding(StandardCharsets.UTF_8.name()));
        Assert.assertThrows(IllegalStateException.class,
            () -> servletContext.setResponseCharacterEncoding(StandardCharsets.UTF_8.name()));
        Assert.assertThrows(IllegalStateException.class, () -> servletContext.addListener(new TestEventListener()));
    }

    @Test
    public void testGetContext() {
        YrServletContext servletContext = new YrServletContext();
        Assert.assertEquals(servletContext, servletContext.getContext(""));
    }

    @Test
    public void testGetResourcePaths() {
        YrServletContext servletContext = new YrServletContext();
        Assert.assertNull(servletContext.getResourcePaths(null));
    }

    @Test
    public void testGetServletNames() {
        YrServletContext servletContext = new YrServletContext();
        Assert.assertFalse(servletContext.getServletNames().hasMoreElements());
    }
}