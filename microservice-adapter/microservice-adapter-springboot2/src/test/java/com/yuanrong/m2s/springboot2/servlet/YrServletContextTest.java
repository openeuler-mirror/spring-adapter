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

package com.yuanrong.m2s.springboot2.servlet;

import com.yuanrong.m2s.core.servlet.YrServletContext;
import com.yuanrong.m2s.core.servlet.YrServletRegistration;
import com.yuanrong.m2s.model.Headers;
import com.yuanrong.m2s.model.YrHttpRequest;
import com.yuanrong.m2s.model.YrHttpRequestBuilder;
import com.yuanrong.m2s.model.YrHttpResponse;
import com.yuanrong.m2s.runtime.api.FunctionContext;
import com.yuanrong.m2s.springboot2.MicroserviceAdapter;
import com.yuanrong.m2s.springboot2.embedded.YrEmbeddedWebServer;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.context.WebServerApplicationContext;
import org.springframework.boot.web.context.WebServerInitializedEvent;
import org.springframework.boot.web.servlet.ServletContextInitializer;
import org.springframework.context.ApplicationListener;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.context.WebApplicationContext;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Arrays;
import java.util.Collections;
import java.util.EventListener;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import javax.servlet.MultipartConfigElement;
import javax.servlet.ServletContext;
import javax.servlet.ServletContextAttributeEvent;
import javax.servlet.ServletContextAttributeListener;
import javax.servlet.ServletException;
import javax.servlet.SessionTrackingMode;

/**
 * YrServletContextTest
 *
 * @since 2023-7-18
 */
@SpringBootApplication
public class YrServletContextTest implements ApplicationListener<WebServerInitializedEvent> {
    private static final String LINE_SEPARATOR = System.lineSeparator();

    private static YrServletContext servletContext;

    private static boolean attributeAdded = false;

    private static boolean attributeRemoved = false;

    private static boolean attributeReplaced = false;

    private static int oldSessionTimeout = -1;

    private static int newSessionTimeout = -1;

    @Override
    public void onApplicationEvent(WebServerInitializedEvent event) {
        WebServerApplicationContext applicationContext = event.getApplicationContext();
        if (applicationContext.getWebServer() instanceof YrEmbeddedWebServer) {
            YrEmbeddedWebServer yrEmbeddedWebServer = ((YrEmbeddedWebServer) applicationContext.getWebServer());
            if (applicationContext instanceof WebApplicationContext) {
                servletContext = yrEmbeddedWebServer.getServletContext();
            }
        }
    }

    @Before
    public void initYrServerlessContext() {
        System.setProperty("spring_start_class", "com.yuanrong.m2s.springboot2.servlet.YrServletContextTest");
        MicroserviceAdapter.getInstance().initializer(null, true);
    }

    @Test
    public void testYrRequestDispatcherForward() {
        String resp = "Included" + LINE_SEPARATOR;
        FunctionContext<?> context = Mockito.mock(FunctionContext.class);
        YrHttpRequest ytHttpRequest = (new YrHttpRequestBuilder("/forward_outer_servlet", "GET", context).header(HttpHeaders.CONTENT_TYPE, "")).build();
        YrHttpResponse yrHttpResponse = MicroserviceAdapter.getInstance().invoke(ytHttpRequest, context);
        Assert.assertEquals(resp, yrHttpResponse.getRespBody());
    }

    @Test
    public void testYrRequestDispatcherInclude() {
        String excepted = "Header" + LINE_SEPARATOR + "Included" + LINE_SEPARATOR + "Footer" + LINE_SEPARATOR;
        FunctionContext<?> context = Mockito.mock(FunctionContext.class);
        YrHttpRequest ytHttpRequest = (new YrHttpRequestBuilder("/include_outer_servlet", "GET", context).header(HttpHeaders.CONTENT_TYPE, "")).build();
        YrHttpResponse yrHttpResponse = MicroserviceAdapter.getInstance().invoke(ytHttpRequest, context);
        Assert.assertEquals(excepted, yrHttpResponse.getRespBody());
    }

    @Test
    public void testYrRequestDispatcherForwardNotFound() {
        int excepted = 500;
        YrHttpRequest ytHttpRequest = (new YrHttpRequestBuilder("/forward_not_found_servlet", "GET", null)).build();
        YrHttpResponse yrHttpResponse = MicroserviceAdapter.getInstance().invoke(ytHttpRequest, null);
        Assert.assertEquals(excepted, yrHttpResponse.getStatusCode());
    }

    @Test(expected = IllegalStateException.class)
    public void testIllegalStateExceptionWhileChangeConfig() {
        servletContext.setSessionTimeout(15);
    }

    @Test
    public void testGetServletContextName() {
        String excepted = "YrServerlessContext";
        Assert.assertEquals(excepted, servletContext.getServletContextName());
    }

    @Test
    public void testGetSessionCookieConfig() {
        String exceptedDomain = "com";
        String exceptedPath = "/hello/world";
        String exceptedComment = "hello cookie";
        String exceptedName = "hello cookie";
        int exceptedMaxAge = 60;
        Assert.assertEquals(exceptedDomain, servletContext.getSessionCookieConfig().getDomain());
        Assert.assertEquals(exceptedPath, servletContext.getSessionCookieConfig().getPath());
        Assert.assertEquals(exceptedComment, servletContext.getSessionCookieConfig().getComment());
        Assert.assertEquals(exceptedName, servletContext.getSessionCookieConfig().getName());
        Assert.assertTrue(servletContext.getSessionCookieConfig().isHttpOnly());
        Assert.assertEquals(exceptedMaxAge, servletContext.getSessionCookieConfig().getMaxAge());
        Assert.assertTrue(servletContext.getSessionCookieConfig().isSecure());
    }

    @Test
    public void testGetEffectiveSessionTrackingModes() {
        SessionTrackingMode excepted = SessionTrackingMode.URL;
        Assert.assertEquals(1, servletContext.getEffectiveSessionTrackingModes().size());
        Assert.assertTrue(servletContext.getEffectiveSessionTrackingModes().contains(excepted));
    }

    @Test
    public void testGetDefaultSessionTrackingModes() {
        Set<SessionTrackingMode> excepted = new HashSet<>(
            Arrays.asList(SessionTrackingMode.URL, SessionTrackingMode.COOKIE));
        Assert.assertEquals(2, servletContext.getDefaultSessionTrackingModes().size());
        Assert.assertTrue(servletContext.getDefaultSessionTrackingModes().containsAll(excepted));
    }

    @Test
    public void testAddListenerWithClassName() {
        Assert.assertFalse(attributeAdded);
        Assert.assertFalse(attributeRemoved);
        Assert.assertFalse(attributeReplaced);
        servletContext.setAttribute("addedKey", "addedValue");
        servletContext.removeAttribute("removedKey");
        servletContext.setAttribute("replacedKey", "replacedValue");
        Assert.assertTrue(attributeAdded);
        Assert.assertTrue(attributeRemoved);
        Assert.assertTrue(attributeReplaced);
    }

    @Test
    public void testCreateListener() throws ServletException {
        EventListener listener = servletContext.createListener(ServletContextAttributeTestListener.class);
        Assert.assertNotNull(listener);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreateListenerThrowIllegalArgumentException() throws ServletException {
        EventListener listener = servletContext.createListener(WrongTypeServletContextEventListener.class);
        Assert.assertNotNull(listener);
    }

    @Test
    public void testGetVirtualServerName() {
        String excepted = "yuanrong/serverless";
        Assert.assertEquals(excepted, servletContext.getVirtualServerName());
    }

    @Test
    public void testGetRequestCharacterEncoding() {
        String excepted = "utf-8";
        Assert.assertEquals(excepted, servletContext.getRequestCharacterEncoding());
    }

    @Test
    public void testGetResponseCharacterEncoding() {
        String excepted = "GBK";
        Assert.assertEquals(excepted, servletContext.getResponseCharacterEncoding());
    }

    @Test
    public void testGetSessionTimeout() {
        int exceptedOldValue = 30;
        int exceptedNewValue = 15;
        Assert.assertEquals(exceptedOldValue, oldSessionTimeout);
        Assert.assertEquals(exceptedNewValue, newSessionTimeout);
    }

    @Test
    public void testSetMultipartConfig() {
        String servletPath = "/multipart-config";
        String servletName = "multipartConfigAnnotatedServlet";
        Optional<YrServletRegistration> servlet1 = servletContext.getServletRegByPath(servletPath);
        Optional<YrServletRegistration> servlet2 = servletContext.getServletRegByName(servletName);
        Assert.assertTrue(servlet1.isPresent() && servlet2.isPresent());
        Assert.assertSame(servlet1.get(), servlet2.get());
        MultipartConfigElement multipartConfig = servlet1.get().getMultipartConfigElement();
        Assert.assertNotNull(multipartConfig);
        Assert.assertEquals("/multipart-config", multipartConfig.getLocation());
        Assert.assertEquals(1024, multipartConfig.getMaxFileSize());
        Assert.assertEquals(512, multipartConfig.getMaxRequestSize());
        Assert.assertEquals(2048, multipartConfig.getFileSizeThreshold());
    }

    @Test
    public void testSetAsyncSupported() {
        String servletName = "asyncSupportedServlet";
        Optional<YrServletRegistration> servletRegistration = servletContext.getServletRegByName(servletName);
        Assert.assertTrue(servletRegistration.isPresent());
        Assert.assertTrue(servletRegistration.get().isSupportAsync());
    }

    @Component
    public static class ServletContextTestInitializer implements ServletContextInitializer {
        @Override
        public void onStartup(ServletContext servletContext) {
            if (servletContext instanceof YrServletContext) {
                YrServletContext yrServletContext = (YrServletContext) servletContext;
                // prepared for testGetServletContextName
                yrServletContext.setServletContextName("YrServerlessContext");
                // prepared for testGetSessionCookieConfig
                yrServletContext.getSessionCookieConfig().setDomain("com");
                yrServletContext.getSessionCookieConfig().setPath("/hello/world");
                yrServletContext.getSessionCookieConfig().setComment("hello cookie");
                yrServletContext.getSessionCookieConfig().setName("hello cookie");
                yrServletContext.getSessionCookieConfig().setHttpOnly(true);
                yrServletContext.getSessionCookieConfig().setMaxAge(60);
                yrServletContext.getSessionCookieConfig().setSecure(true);
                // prepared for testGetEffectiveSessionTrackingModes testGetDefaultSessionTrackingModes
                Set<SessionTrackingMode> trackingModes = new HashSet<>(
                    Collections.singletonList(SessionTrackingMode.URL));
                yrServletContext.setSessionTrackingModes(trackingModes);
                // prepared for testAddListenerWithClassName
                yrServletContext.addListener(ServletContextAttributeTestListener.class.getName());
                yrServletContext.setAttribute("replacedKey", "replacedValue");
                yrServletContext.setAttribute("removedKey", "removedValue");
                // prepared for testGetSessionTimeout
                yrServletContext.addPropertyChangeListener(new ServletContextPropertyChangeListener());
                yrServletContext.setSessionTimeout(15);
                // prepared for getRequestCharacterEncoding getResponseCharacterEncoding
                yrServletContext.setRequestCharacterEncoding("utf-8");
                yrServletContext.setResponseCharacterEncoding("GBK");
            }
        }
    }

    public static class ServletContextAttributeTestListener implements ServletContextAttributeListener {
        @Override
        public void attributeAdded(ServletContextAttributeEvent event) {
            if (event != null && "addedKey".equals(event.getName())) {
                attributeAdded = true;
            }
        }

        @Override
        public void attributeRemoved(ServletContextAttributeEvent event) {
            if (event != null && "removedKey".equals(event.getName())) {
                attributeRemoved = true;
            }
        }

        @Override
        public void attributeReplaced(ServletContextAttributeEvent event) {
            if (event != null && "replacedKey".equals(event.getName())) {
                attributeReplaced = true;
            }
        }
    }

    public static class WrongTypeServletContextEventListener implements EventListener {
    }

    public static class ServletContextPropertyChangeListener implements PropertyChangeListener {
        @Override
        public void propertyChange(PropertyChangeEvent event) {
            if (event != null && "sessionTimeout".equals(event.getPropertyName())) {
                oldSessionTimeout = (int) event.getOldValue();
                newSessionTimeout = (int) event.getNewValue();
            }
        }
    }
}