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

package org.yuanrong.m2s.springboot2;

import org.yuanrong.m2s.core.State;
import org.yuanrong.m2s.core.servlet.YrWebContext;
import org.yuanrong.m2s.core.util.Constants;
import org.yuanrong.m2s.model.YrHttpRequest;
import org.yuanrong.m2s.model.YrHttpResponse;
import org.yuanrong.m2s.springboot2.handler.SpringBootHandler;
import org.yuanrong.m2s.springboot2.servlet.YrContextHolder;
import org.yuanrong.m2s.testapp.cxf.CxfApplication;

import org.junit.After;
import org.junit.Assert;
import org.junit.Test;

import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import javax.servlet.http.HttpServletResponse;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashMap;

/**
 * MicroserviceAdapter test for health check request
 *
 * @since 2023-07-18
 */

@RunWith(PowerMockRunner.class)
@PrepareForTest({MicroserviceAdapter.class, SpringBootHandler.class})
@PowerMockIgnore( {"javax.management.*"})
public class MicroserviceAdapter4HealthCheckTest {
    @Test
    public void testHealthCheckWithoutPath() {
        MicroserviceAdapter microserviceAdapter = MicroserviceAdapter.getInstance();
        System.setProperty(Constants.SPRING_START_CLASS_KEY, CxfApplication.class.getName());
        microserviceAdapter.initialize(null);
        microserviceAdapter.healthCheck();

        assertThat(microserviceAdapter.healthCheck()).isEqualTo(true);
    }

    @Test
    public void testHealthCheckWithPath() throws Exception {
        MicroserviceAdapter microserviceAdapter = MicroserviceAdapter.getInstance();
        System.setProperty(Constants.HEARTBEAT_PATH, "bad_flag_turn_to_false");
        System.setProperty(Constants.SPRING_START_CLASS_KEY, CxfApplication.class.getName());
        System.setProperty(Constants.HEARTBEAT_PATH, "/healthcheck");

        microserviceAdapter.initialize(null);

        assertThat(MicroserviceAdapterTestUtil.getState()).isEqualTo(State.READY);
        microserviceAdapter.healthCheck();
        assertThat(microserviceAdapter.healthCheck()).isEqualTo(false);
    }

    @Test
    public void testHealthCheckWithException() throws Exception {
        MicroserviceAdapter microserviceAdapter = MicroserviceAdapter.getInstance();
        microserviceAdapter.initialize(null);

        assertThat(MicroserviceAdapterTestUtil.getState()).isEqualTo(State.FAILED);
        microserviceAdapter.healthCheck();
        assertThat(microserviceAdapter.healthCheck()).isEqualTo(false);
    }

    @Test
    public void testHealthCheckWithApplicationContextID() {
        MicroserviceAdapter microserviceAdapter = PowerMockito.spy(new MicroserviceAdapter());
        PowerMockito.mockStatic(MicroserviceAdapter.class);
        PowerMockito.when(MicroserviceAdapter.getInstance()).thenReturn(microserviceAdapter);

        System.setProperty(Constants.HEARTBEAT_PATH, "bad_flag_turn_to_false");
        System.setProperty(Constants.SPRING_START_CLASS_KEY, CxfApplication.class.getName());
        System.setProperty(Constants.HEARTBEAT_PATH, "/healthcheck");
        System.setProperty("HEALTH_CHECK_APPLICATION_CONTEXT_ID", "application_id_test");

        ArgumentCaptor<YrHttpRequest> requestArgumentCaptor = ArgumentCaptor.forClass(YrHttpRequest.class);
        microserviceAdapter.initialize(null);

        YrHttpResponse yrHttpResponse = new YrHttpResponse(HttpServletResponse.SC_OK);
        PowerMockito.doReturn(yrHttpResponse).when(microserviceAdapter).invoke(requestArgumentCaptor.capture(), Mockito.any());

        // HEALTH_CHECK_APPLICATION_CONTEXT_ID in property, use it
        SpringBootHandler mockHandler = PowerMockito.mock(SpringBootHandler.class);
        PowerMockito.mockStatic(SpringBootHandler.class);
        PowerMockito.when(SpringBootHandler.getInstance()).thenReturn(mockHandler);
        YrContextHolder yrContextHolderMock = Mockito.mock(YrContextHolder.class);
        PowerMockito.when(mockHandler.getYrContextHolder()).thenReturn(yrContextHolderMock);

        HashMap<String, YrWebContext> map = new HashMap<>();
        map.put("test_startup_health_context_id:management", new YrWebContext());

        PowerMockito.when(yrContextHolderMock.getYrWebContextMap()).thenReturn(map);

        boolean result = microserviceAdapter.healthCheck();
        Assert.assertEquals("application_id_test",
            requestArgumentCaptor.getValue().getMultiValueHeaders().getFirst(Constants.X_YR_APPLICATION_CONTEXT_ID));
        Assert.assertTrue(result);
    }

    @Test
    public void testHealthCheckWithApplicationContextIDNotInEnv() {
        MicroserviceAdapter microserviceAdapter = PowerMockito.spy(new MicroserviceAdapter());
        PowerMockito.mockStatic(MicroserviceAdapter.class);
        PowerMockito.when(MicroserviceAdapter.getInstance()).thenReturn(microserviceAdapter);
        System.setProperty(Constants.SPRING_START_CLASS_KEY, CxfApplication.class.getName());
        System.setProperty(Constants.HEARTBEAT_PATH, "/healthcheck");
        ArgumentCaptor<YrHttpRequest> requestArgumentCaptor = ArgumentCaptor.forClass(YrHttpRequest.class);
        microserviceAdapter.initialize(null);
        YrHttpResponse yrHttpResponse = new YrHttpResponse(HttpServletResponse.SC_OK);
        PowerMockito.doReturn(yrHttpResponse).when(microserviceAdapter)
            .invoke(requestArgumentCaptor.capture(), Mockito.any());

        SpringBootHandler mockHandler = PowerMockito.mock(SpringBootHandler.class);
        PowerMockito.mockStatic(SpringBootHandler.class);
        PowerMockito.when(SpringBootHandler.getInstance()).thenReturn(mockHandler);
        YrContextHolder yrContextHolderMock = Mockito.mock(YrContextHolder.class);
        PowerMockito.when(mockHandler.getYrContextHolder()).thenReturn(yrContextHolderMock);

        HashMap<String, YrWebContext> map = new HashMap<>();
        map.put("test_startup_health_context_id:management", new YrWebContext());

        PowerMockito.when(yrContextHolderMock.getYrWebContextMap()).thenReturn(map);


        boolean result = microserviceAdapter.healthCheck();
        Assert.assertEquals("test_startup_health_context_id:management",
            requestArgumentCaptor.getValue().getMultiValueHeaders().getFirst(Constants.X_YR_APPLICATION_CONTEXT_ID));
        Assert.assertTrue(result);
    }

    @Test
    public void testHealthCheckWithApplicationContextIDNotInEnvNotEndWithManagement() {
        MicroserviceAdapter microserviceAdapter = PowerMockito.spy(new MicroserviceAdapter());
        PowerMockito.mockStatic(MicroserviceAdapter.class);
        PowerMockito.when(MicroserviceAdapter.getInstance()).thenReturn(microserviceAdapter);
        System.setProperty(Constants.SPRING_START_CLASS_KEY, CxfApplication.class.getName());
        System.setProperty(Constants.HEARTBEAT_PATH, "/healthcheck");
        ArgumentCaptor<YrHttpRequest> requestArgumentCaptor = ArgumentCaptor.forClass(YrHttpRequest.class);
        microserviceAdapter.initialize(null);
        YrHttpResponse yrHttpResponse = new YrHttpResponse(HttpServletResponse.SC_OK);
        PowerMockito.doReturn(yrHttpResponse).when(microserviceAdapter)
            .invoke(requestArgumentCaptor.capture(), Mockito.any());

        SpringBootHandler mockHandler = PowerMockito.mock(SpringBootHandler.class);
        PowerMockito.mockStatic(SpringBootHandler.class);
        PowerMockito.when(SpringBootHandler.getInstance()).thenReturn(mockHandler);
        YrContextHolder yrContextHolderMock = Mockito.mock(YrContextHolder.class);
        PowerMockito.when(mockHandler.getYrContextHolder()).thenReturn(yrContextHolderMock);

        HashMap<String, YrWebContext> map = new HashMap<>();
        map.put("test_startup_health_context_id", new YrWebContext());

        PowerMockito.when(yrContextHolderMock.getYrWebContextMap()).thenReturn(map);


        boolean result = microserviceAdapter.healthCheck();
        Assert.assertNull(requestArgumentCaptor.getValue().getMultiValueHeaders().getFirst(Constants.X_YR_APPLICATION_CONTEXT_ID));
        Assert.assertTrue(result);
    }


    @Test
    public void testStartupHealthCheckWithoutPath() {
        MicroserviceAdapter microserviceAdapter = MicroserviceAdapter.getInstance();
        System.setProperty(Constants.SPRING_START_CLASS_KEY, CxfApplication.class.getName());
        microserviceAdapter.initialize(null);
        microserviceAdapter.startupHealthCheck();
        assertThat(microserviceAdapter.healthCheck()).isEqualTo(true);
    }

    @Test
    public void testStartupHealthCheckWithPath() throws Exception {
        MicroserviceAdapter microserviceAdapter = MicroserviceAdapter.getInstance();
        System.setProperty(Constants.SPRING_START_CLASS_KEY, CxfApplication.class.getName());
        System.setProperty(Constants.HEARTBEAT_PATH, "/healthcheck");
        microserviceAdapter.initialize(null);
        assertThat(MicroserviceAdapterTestUtil.getState()).isEqualTo(State.READY);
        microserviceAdapter.startupHealthCheck();
        assertThat(microserviceAdapter.healthCheck()).isEqualTo(false);
    }

    @Test
    public void testStartupHealthCheckWithException() throws Exception {
        MicroserviceAdapter microserviceAdapter = MicroserviceAdapter.getInstance();
        microserviceAdapter.initialize(null);
        assertThat(MicroserviceAdapterTestUtil.getState()).isEqualTo(State.FAILED);
        microserviceAdapter.startupHealthCheck();
        assertThat(microserviceAdapter.healthCheck()).isEqualTo(false);
    }

    @Test
    public void testStartupHealthCheckWithApplicationContextID() {
        MicroserviceAdapter microserviceAdapter = PowerMockito.spy(new MicroserviceAdapter());
        PowerMockito.mockStatic(MicroserviceAdapter.class);
        PowerMockito.when(MicroserviceAdapter.getInstance()).thenReturn(microserviceAdapter);
        System.setProperty(Constants.STARTUP_HEARTBEAT_PATH, "bad_flag_turn_to_false");
        System.setProperty(Constants.SPRING_START_CLASS_KEY, CxfApplication.class.getName());
        System.setProperty(Constants.STARTUP_HEARTBEAT_PATH, "/healthcheck");
        System.setProperty("HEALTH_CHECK_APPLICATION_CONTEXT_ID", "application_id_test1");
        ArgumentCaptor<YrHttpRequest> requestArgumentCaptor = ArgumentCaptor.forClass(YrHttpRequest.class);
        microserviceAdapter.initialize(null);
        YrHttpResponse yrHttpResponse = new YrHttpResponse(HttpServletResponse.SC_OK);
        PowerMockito.doReturn(yrHttpResponse).when(microserviceAdapter)
            .invoke(requestArgumentCaptor.capture(), Mockito.any());

        // HEALTH_CHECK_APPLICATION_CONTEXT_ID in property, use it
        SpringBootHandler mockHandler = PowerMockito.mock(SpringBootHandler.class);
        PowerMockito.mockStatic(SpringBootHandler.class);
        PowerMockito.when(SpringBootHandler.getInstance()).thenReturn(mockHandler);
        YrContextHolder yrContextHolderMock = Mockito.mock(YrContextHolder.class);
        PowerMockito.when(mockHandler.getYrContextHolder()).thenReturn(yrContextHolderMock);

        HashMap<String, YrWebContext> map = new HashMap<>();
        map.put("test_startup_health_context_id:management", new YrWebContext());

        PowerMockito.when(yrContextHolderMock.getYrWebContextMap()).thenReturn(map);

        boolean result = microserviceAdapter.startupHealthCheck();
        Assert.assertEquals("application_id_test1",
            requestArgumentCaptor.getValue().getMultiValueHeaders().getFirst(Constants.X_YR_APPLICATION_CONTEXT_ID));
        Assert.assertTrue(result);
    }

    @Test
    public void testStartupHealthCheckWithApplicationContextIDNotInEnv() {
        MicroserviceAdapter microserviceAdapter = PowerMockito.spy(new MicroserviceAdapter());
        PowerMockito.mockStatic(MicroserviceAdapter.class);
        PowerMockito.when(MicroserviceAdapter.getInstance()).thenReturn(microserviceAdapter);
        System.setProperty(Constants.SPRING_START_CLASS_KEY, CxfApplication.class.getName());
        System.setProperty(Constants.STARTUP_HEARTBEAT_PATH, "/healthcheck");
        ArgumentCaptor<YrHttpRequest> requestArgumentCaptor = ArgumentCaptor.forClass(YrHttpRequest.class);
        microserviceAdapter.initialize(null);
        YrHttpResponse yrHttpResponse = new YrHttpResponse(HttpServletResponse.SC_OK);
        PowerMockito.doReturn(yrHttpResponse).when(microserviceAdapter)
            .invoke(requestArgumentCaptor.capture(), Mockito.any());

        SpringBootHandler mockHandler = PowerMockito.mock(SpringBootHandler.class);
        PowerMockito.mockStatic(SpringBootHandler.class);
        PowerMockito.when(SpringBootHandler.getInstance()).thenReturn(mockHandler);
        YrContextHolder yrContextHolderMock = Mockito.mock(YrContextHolder.class);
        PowerMockito.when(mockHandler.getYrContextHolder()).thenReturn(yrContextHolderMock);

        HashMap<String, YrWebContext> map = new HashMap<>();
        map.put("test_startup_health_context_id:management", new YrWebContext());

        PowerMockito.when(yrContextHolderMock.getYrWebContextMap()).thenReturn(map);


        boolean result = microserviceAdapter.startupHealthCheck();
        Assert.assertEquals("test_startup_health_context_id:management",
            requestArgumentCaptor.getValue().getMultiValueHeaders().getFirst(Constants.X_YR_APPLICATION_CONTEXT_ID));
        Assert.assertTrue(result);
    }

    @Test
    public void testStartupHealthCheckWithApplicationContextIDNotInEnvNotEndWithManagement() {
        MicroserviceAdapter microserviceAdapter = PowerMockito.spy(new MicroserviceAdapter());
        PowerMockito.mockStatic(MicroserviceAdapter.class);
        PowerMockito.when(MicroserviceAdapter.getInstance()).thenReturn(microserviceAdapter);
        System.setProperty(Constants.SPRING_START_CLASS_KEY, CxfApplication.class.getName());
        System.setProperty(Constants.STARTUP_HEARTBEAT_PATH, "/healthcheck");
        ArgumentCaptor<YrHttpRequest> requestArgumentCaptor = ArgumentCaptor.forClass(YrHttpRequest.class);
        microserviceAdapter.initialize(null);
        YrHttpResponse yrHttpResponse = new YrHttpResponse(HttpServletResponse.SC_OK);
        PowerMockito.doReturn(yrHttpResponse).when(microserviceAdapter)
            .invoke(requestArgumentCaptor.capture(), Mockito.any());

        SpringBootHandler mockHandler = PowerMockito.mock(SpringBootHandler.class);
        PowerMockito.mockStatic(SpringBootHandler.class);
        PowerMockito.when(SpringBootHandler.getInstance()).thenReturn(mockHandler);
        YrContextHolder yrContextHolderMock = Mockito.mock(YrContextHolder.class);
        PowerMockito.when(mockHandler.getYrContextHolder()).thenReturn(yrContextHolderMock);

        HashMap<String, YrWebContext> map = new HashMap<>();
        map.put("test_startup_health_context_id", new YrWebContext());

        PowerMockito.when(yrContextHolderMock.getYrWebContextMap()).thenReturn(map);


        boolean result = microserviceAdapter.startupHealthCheck();
        Assert.assertNull(requestArgumentCaptor.getValue().getMultiValueHeaders().getFirst(Constants.X_YR_APPLICATION_CONTEXT_ID));
        Assert.assertTrue(result);
    }

    @After
    public void reset() throws NoSuchFieldException, IllegalAccessException {
        MicroserviceAdapterTestUtil.reset();

        // reset property
        System.clearProperty(Constants.SPRING_START_CLASS_KEY);
        System.clearProperty(Constants.HEARTBEAT_PATH);
        System.clearProperty(Constants.STARTUP_HEARTBEAT_PATH);
        System.clearProperty("HEALTH_CHECK_APPLICATION_CONTEXT_ID");
    }
}
