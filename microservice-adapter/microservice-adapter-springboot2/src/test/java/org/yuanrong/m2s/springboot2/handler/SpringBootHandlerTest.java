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

package org.yuanrong.m2s.springboot2.handler;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.fail;
import static org.junit.Assert.assertThrows;

import org.yuanrong.datasystem.stream.Consumer;
import org.yuanrong.datasystem.stream.StreamClient;
import org.yuanrong.m2s.core.handler.HandlersChain;
import org.yuanrong.m2s.core.handler.request.RequestHandler;
import org.yuanrong.m2s.core.servlet.YrHttpServletRequest;
import org.yuanrong.m2s.core.servlet.YrServletContext;
import org.yuanrong.m2s.core.servlet.YrServletRegistration;
import org.yuanrong.m2s.core.servlet.YrWebContext;
import org.yuanrong.m2s.core.util.Constants;
import org.yuanrong.m2s.exception.FunctionRuntimeException;
import org.yuanrong.m2s.model.Headers;
import org.yuanrong.m2s.model.YrHttpRequest;
import org.yuanrong.m2s.model.YrHttpResponse;
import org.yuanrong.m2s.runtime.api.FunctionContext;
import org.yuanrong.m2s.runtime.api.FunctionLogger;
import org.yuanrong.m2s.springboot2.ServiceMethodInvoker;
import org.yuanrong.m2s.springboot2.embedded.ServerlessServletEmbeddedServerFactory;
import org.yuanrong.m2s.springboot2.servlet.YrContextHolder;
import org.yuanrong.m2s.springboot2.spring.ServerlessSpringApplicationBuilder;
import org.yuanrong.m2s.utils.StreamUtil;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.web.reactive.context.AnnotationConfigReactiveWebServerApplicationContext;
import org.springframework.boot.web.servlet.context.AnnotationConfigServletWebServerApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.support.AbstractApplicationContext;
import org.springframework.context.support.AbstractXmlApplicationContext;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MutablePropertySources;
import org.springframework.http.HttpHeaders;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;

import javax.servlet.Servlet;
import javax.servlet.ServletConfig;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.ServletRegistration;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;

/**
 * SpringBootHandlerTest
 *
 * @since 2022/8/3
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({SpringBootHandler.class, System.class, StreamUtil.class})
@PowerMockIgnore("javax.management.*")
@SuppressStaticInitializationFor("org.yuanrong.datasystem.stream.StreamClient")
public class SpringBootHandlerTest {
    /**
     * TestBootClass
     */
    public static class TestBootClass {
        static int beforeMethodInvoked = 0;

        static int afterMethodInvoked = 0;

        static long beforeMethodInvokedDate = 0L;

        static long afterMethodInvokedDate = 0L;

        /**
         * beforeMethod
         */
        public static void beforeMethod() {
            beforeMethodInvoked++;
            beforeMethodInvokedDate = System.currentTimeMillis();
        }

        /**
         * afterMethod
         *
         * @throws InterruptedException Exception occur when sleep
         */
        public static void afterMethod() throws InterruptedException {
            // The sleep avoidance beforeMethod and afterMethod are executed at the same time
            Thread.sleep(10);
            afterMethodInvoked++;
            afterMethodInvokedDate = System.currentTimeMillis();
        }
    }

    /**
     * TestServlet
     */
    public static class TestServlet implements Servlet {
        private final List<Integer> invokeRecords;

        public TestServlet(List<Integer> invokeRecords) {
            this.invokeRecords = invokeRecords;
        }

        @Override
        public void init(ServletConfig config) throws ServletException {
            this.invokeRecords.add(1);
        }

        @Override
        public ServletConfig getServletConfig() {
            return null;
        }

        @Override
        public void service(ServletRequest req, ServletResponse res) throws ServletException, IOException {
        }

        @Override
        public String getServletInfo() {
            return null;
        }

        @Override
        public void destroy() {
        }
    }

    @Test
    public void testInitializeExecuteBeforeAfterMethod() throws Exception {
        // Mock: do not start spring container
        mock4NotStartRealSpringBoot();
        // Record
        String beforeMethod = System.getProperty(Constants.BEFORE_METHOD);
        String afterMethod = System.getProperty(Constants.AFTER_METHOD);
        // Set new
        System.setProperty(Constants.BEFORE_METHOD, "beforeMethod");
        System.setProperty(Constants.AFTER_METHOD, "afterMethod");

        // Do Initialize
        SpringBootHandler handler = new SpringBootHandler(TestBootClass.class);
        handler.initialize(null);
        // Reset
        if (beforeMethod != null) {
            System.setProperty(Constants.BEFORE_METHOD, beforeMethod);
        }
        if (afterMethod != null) {
            System.setProperty(Constants.AFTER_METHOD, afterMethod);
        }
        // Assert
        assertThat(TestBootClass.beforeMethodInvoked).isEqualTo(1);
        assertThat(TestBootClass.afterMethodInvoked).isEqualTo(1);
        assertThat(TestBootClass.afterMethodInvokedDate).isGreaterThan(TestBootClass.beforeMethodInvokedDate);
    }

    @Test
    public void testInitializeWithServletRegistrations() throws Exception {
        mock4NotStartRealSpringBoot();
        new SpringBootHandler(TestBootClass.class);

        int lazyInit = -1;
        int initImmediately = 0;
        YrWebContext yrWebContext = new YrWebContext();
        YrServletContext servletContext = new YrServletContext();
        yrWebContext.setServletContext(servletContext);
        List<Integer> invokeRecords1 = new ArrayList<>();
        servletContext.addServlet("AServlet", new TestServlet(invokeRecords1));
        setLoadOnStartup(servletContext, "AServlet", lazyInit);
        // initImmediately
        List<Integer> invokeRecords2 = new ArrayList<>();
        servletContext.addServlet("BServlet", new TestServlet(invokeRecords2));
        setLoadOnStartup(servletContext, "BServlet", initImmediately);

        List<Integer> invokeRecords3 = new ArrayList<>();
        servletContext.addServlet("dispatcherServlet", new TestServlet(invokeRecords3));
        setLoadOnStartup(servletContext, "dispatcherServlet", lazyInit);

        List<Integer> invokeRecords4 = new ArrayList<>();
        servletContext.addServlet("cxfServlet", new TestServlet(invokeRecords4));
        setLoadOnStartup(servletContext, "cxfServlet", lazyInit);
        yrWebContext.initServlets();
        // Do Initialize
        assertThat(invokeRecords1.size()).isEqualTo(0);
        assertThat(invokeRecords2.size()).isEqualTo(1);
        assertThat(invokeRecords3.size()).isEqualTo(0);
        assertThat(invokeRecords4.size()).isEqualTo(0);
    }

    @Test
    public void testRequestContentType() throws Exception {
        mock4NotStartRealSpringBoot();

        YrContextHolder yrContextHolderMock = Mockito.mock(YrContextHolder.class);
        HandlersChain handlersChainMock = Mockito.mock(HandlersChain.class);


        PowerMockito.whenNew(YrContextHolder.class).withAnyArguments().thenReturn(yrContextHolderMock);
        PowerMockito.when(yrContextHolderMock, "getHandlersChain").thenReturn(handlersChainMock);
        PowerMockito.when(yrContextHolderMock, "getRootYrWebContext").thenReturn(new YrWebContext());

        PowerMockito.doNothing().when(handlersChainMock).handle(Mockito.any(), Mockito.any(), Mockito.any());

        CountDownLatch mockLatch = PowerMockito.mock(CountDownLatch.class);
        PowerMockito.whenNew(CountDownLatch.class).withAnyArguments().thenReturn(mockLatch);

        YrHttpRequest yrReq = new YrHttpRequest();
        yrReq.setHttpMethod("GET");
        yrReq.setPath("/abc");
        yrReq.setBody("{\"name\":\"test\"}");

        Headers headers = new Headers();
        yrReq.setMultiValueHeaders(headers);
        SpringBootHandler handler = new SpringBootHandler(TestBootClass.class);
        FunctionContext<?> context = Mockito.mock(FunctionContext.class);
        PowerMockito.when(context.getReqStreamName()).thenReturn("");
        FunctionLogger functionLogger = PowerMockito.mock(FunctionLogger.class);
        PowerMockito.when(context.getLogger()).thenReturn(functionLogger);
        PowerMockito.doNothing().when(functionLogger).debug(Mockito.any());
        PowerMockito.mockStatic(System.class);
        PowerMockito.when(System.getenv(Constants.STREAM_CONTENT_TYPE_WHITELIST)).thenReturn("{\"application/octet-stream\":true,\"application/x-www-form-urlencoded\":true}");
        YrHttpResponse response = handler.handleRequest(yrReq, context);
        Assert.assertNull(response.getHeaders().get(HttpHeaders.CONTENT_TYPE));

        // case 1: context.getReqStreamName() is not empty, stream request, no exception
        PowerMockito.when(context.getReqStreamName()).thenReturn("test");
        StreamClient streamClientMock = Mockito.mock(StreamClient.class);
        PowerMockito.mockStatic(StreamUtil.class);
        PowerMockito.when(StreamUtil.getStreamClient()).thenReturn(streamClientMock);
        Consumer consumerMock = ComsumerMock.getMockConsumer();
        PowerMockito.when(streamClientMock.subscribe(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(consumerMock);
        headers.putSingle(HttpHeaders.CONTENT_LENGTH, "6");
        handler = new SpringBootHandler(TestBootClass.class);
        response = handler.handleRequest(yrReq, context);
        Assert.assertNull(response.getHeaders().get(HttpHeaders.CONTENT_TYPE));

        // case 2: context.getReqStreamName() is empty, stream response, no exception
        List<RequestHandler> list = new ArrayList<>();
        list.add(new RequestHandlerMock());
        Collections.sort(list);
        HandlersChain handlersChain = new HandlersChain();
        Field requestHandlers = handlersChain.getClass().getDeclaredField("requestHandlers");
        requestHandlers.setAccessible(true);
        requestHandlers.set(handlersChain, list);
        requestHandlers.setAccessible(false);
        PowerMockito.when(yrContextHolderMock, "getHandlersChain").thenReturn(handlersChain);
        PowerMockito.when(context.getReqStreamName()).thenReturn("");
        streamClientMock = Mockito.mock(StreamClient.class);
        consumerMock = ComsumerMock.getMockConsumer();
        PowerMockito.when(streamClientMock.subscribe(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(consumerMock);
        headers.putSingle(HttpHeaders.CONTENT_LENGTH, "6");
        handler = new SpringBootHandler(TestBootClass.class);
        response = handler.handleRequest(yrReq, context);
        Assert.assertEquals(
                "application/octet-stream", response.getHeaders().get(HttpHeaders.CONTENT_TYPE));
    }

    /**
     * 测试servlet context转换正确
     */
    @Test
    public void testGetApplicationContext_servlet() throws Exception {
        AnnotationConfigServletWebServerApplicationContext mockContext = PowerMockito.mock(
            AnnotationConfigServletWebServerApplicationContext.class);

        Method method = SpringBootHandler.class.getDeclaredMethod("getApplicationContext",
            ConfigurableApplicationContext.class);
        method.setAccessible(true);
        AbstractApplicationContext context = (AbstractApplicationContext) method.invoke(null, mockContext);
        Assert.assertTrue(context instanceof AnnotationConfigServletWebServerApplicationContext);

    }

    /**
     * 测试reactive context转换正确
     */
    @Test
    public void testGetApplicationContext_reactive() throws Exception {
        AnnotationConfigReactiveWebServerApplicationContext mockContext = PowerMockito.mock(
            AnnotationConfigReactiveWebServerApplicationContext.class);

        Method method = SpringBootHandler.class.getDeclaredMethod("getApplicationContext",
            ConfigurableApplicationContext.class);
        method.setAccessible(true);
        AbstractApplicationContext context = (AbstractApplicationContext) method.invoke(null, mockContext);
        Assert.assertTrue(context instanceof AnnotationConfigReactiveWebServerApplicationContext);
    }

    /**
     * 测试其他类型的context返回异常
     */
    @Test
    public void testGetApplicationContext_others() throws Exception {
        AbstractXmlApplicationContext mockContext = PowerMockito.mock(
            AbstractXmlApplicationContext.class);

        Method method = SpringBootHandler.class.getDeclaredMethod("getApplicationContext",
            ConfigurableApplicationContext.class);
        method.setAccessible(true);

        InvocationTargetException exception = assertThrows(InvocationTargetException.class, () -> {
            method.invoke(null, mockContext);
        });
        Assert.assertTrue(exception.getCause().getMessage().contains("Create application context error"));
    }

    private void mock4NotStartRealSpringBoot() throws Exception {
        ServerlessSpringApplicationBuilder mockBuilder = PowerMockito.mock(ServerlessSpringApplicationBuilder.class);
        AnnotationConfigServletWebServerApplicationContext mockContext = PowerMockito.mock(
            AnnotationConfigServletWebServerApplicationContext.class);
        PowerMockito.whenNew(ServerlessSpringApplicationBuilder.class.getConstructor(Class[].class))
            .withArguments(ServerlessServletEmbeddedServerFactory.class, TestBootClass.class)
            .thenReturn(mockBuilder);
        PowerMockito.when(mockBuilder.web(WebApplicationType.SERVLET)).thenReturn(mockBuilder);
        PowerMockito.when(mockBuilder.run()).thenReturn(mockContext);
        PowerMockito.when(mockContext.getBean(ServiceMethodInvoker.class)).thenReturn(new ServiceMethodInvoker());
        PowerMockito.when(mockContext.getServletContext()).thenReturn(new YrServletContext());
        ConfigurableEnvironment env = PowerMockito.mock(ConfigurableEnvironment.class);
        PowerMockito.when(mockContext.getEnvironment()).thenReturn(env);
        PowerMockito.when(env.getPropertySources()).thenReturn(new MutablePropertySources());
    }

    private void setLoadOnStartup(ServletContext servletContext, String servletName, int loadOnStartup) {
        ServletRegistration reg = servletContext.getServletRegistration(servletName);
        if (reg instanceof YrServletRegistration) {
            ((YrServletRegistration) reg).setLoadOnStartup(loadOnStartup);
            return;
        }
        throw new UnsupportedOperationException("only support YrServletRegistration");
    }

    @Test
    public void testHandleStream() throws Exception {
        // case1, handleStream finished successfully, put 123456 info into request inputstream
        FunctionContext<?> context = Mockito.mock(FunctionContext.class);
        YrHttpRequest yrReq = new YrHttpRequest();
        Headers headers = new Headers();
        headers.putSingle(HttpHeaders.CONTENT_LENGTH, "6");
        yrReq.setMultiValueHeaders(headers);
        YrHttpServletRequest yrHttpServletRequest = new YrHttpServletRequest(yrReq);
        StreamClient streamClientMock = Mockito.mock(StreamClient.class);
        PowerMockito.mockStatic(StreamUtil.class);
        PowerMockito.when(StreamUtil.getStreamClient()).thenReturn(streamClientMock);
        Consumer consumerMock = ComsumerMock.getMockConsumer();
        PowerMockito.when(streamClientMock.subscribe(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(consumerMock);
        SpringBootHandler handler = new SpringBootHandler(TestBootClass.class);
        FunctionLogger functionLogger = PowerMockito.mock(FunctionLogger.class);
        PowerMockito.when(context.getLogger()).thenReturn(functionLogger);
        PowerMockito.doNothing().when(functionLogger).debug(Mockito.any());
        handler.handleStream(context, yrHttpServletRequest);
        Assert.assertNotNull(yrHttpServletRequest.getInputStream());

        // case2, handleStream throws DataSystemException exception
        headers.putSingle(HttpHeaders.CONTENT_LENGTH, "");
        PowerMockito.mockStatic(StreamUtil.class);
        PowerMockito.when(StreamUtil.getStreamClient()).thenReturn(streamClientMock);
        consumerMock = ExceptionConsumerMock.getExceptionMockConsumer();
        PowerMockito.when(streamClientMock.subscribe(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(consumerMock);
        FunctionRuntimeException exception = assertThrows(FunctionRuntimeException.class,
                () -> handler.handleStream(context, yrHttpServletRequest));
        Assert.assertTrue(exception.getMessage().contains("request Content-Length header is empty"));
    }
}
