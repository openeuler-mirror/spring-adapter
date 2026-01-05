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

package com.yuanrong.m2s.springboot2;

import static org.assertj.core.api.Assertions.assertThat;

import com.yuanrong.m2s.core.util.Constants;
import com.yuanrong.m2s.model.YrHttpRequest;
import com.yuanrong.m2s.model.YrHttpRequestBuilder;
import com.yuanrong.m2s.model.YrHttpResponse;
import com.yuanrong.m2s.runtime.api.FunctionContext;
import com.yuanrong.m2s.testapp.InvokeEvent;
import com.yuanrong.m2s.testapp.MicroserviceTestCase;
import com.yuanrong.m2s.testapp.Person;
import com.yuanrong.m2s.testapp.TestContext;
import com.yuanrong.m2s.testapp.cxf.CxfApplication;
import com.yuanrong.m2s.testapp.springboot.Application;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

/**
 * MicroserviceAdapter test for Function Request
 *
 * @since 2022/8/4
 */
@RunWith(Parameterized.class)
public class MicroserviceAdapter4FunctionTest {
    private static final Logger LOGGER = LoggerFactory.getLogger(MicroserviceAdapter4FunctionTest.class);

    private static final ObjectMapper OBJECTMAPPER = new ObjectMapper();

    MicroserviceTestCase testCase;

    /**
     * FunctionInvokerTest
     *
     * @param testCase testCase
     */
    public MicroserviceAdapter4FunctionTest(MicroserviceTestCase testCase) {
        this.testCase = testCase;
        System.setProperty(Constants.SPRING_START_CLASS_KEY, testCase.getSpringStartClass());
        System.setProperty(Constants.TEST_MODE_ENABLE, "true");
        System.setProperty(Constants.TEST_MODE_SLEEP_TIME, "6");
    }

    /**
     * Test Cases parameters
     *
     * @return parameters
     */
    @Parameterized.Parameters
    public static Collection<MicroserviceTestCase> data() {
        List<MicroserviceTestCase> testCases = new ArrayList<>();
        // springboot only and cxf
        List<Class<?>> cxfCases = Arrays.asList(CxfApplication.class, Application.class);
        for (Class<?> clazz : cxfCases) {
            boolean isCXF = clazz == CxfApplication.class;
            String respPrefix = isCXF ? "cxf" : "dispatcher";
            String service = isCXF ? "personService" : "personController";
            // test get
            MicroserviceTestCase testCase1 = new MicroserviceTestCase(clazz, isCXF, true);
            testCase1.setRequestBody(buildRequestBody(service, "get", new Object[] {"foo"}));
            testCase1.setExpectRespBody(respPrefix + " get foo");
            testCases.add(testCase1);

            // test post
            MicroserviceTestCase testCase2 = new MicroserviceTestCase(clazz, isCXF, true);
            Person person2 = new Person();
            person2.setName("bar");
            testCase2.setRequestBody(buildRequestBody(service, "post", new Object[] {person2}));
            testCase2.setExpectRespBody(respPrefix + " post bar");
            testCases.add(testCase2);

            // test get with runtime exception
            MicroserviceTestCase testCase3 = new MicroserviceTestCase(clazz, isCXF, true);
            testCase3.setRequestBody(buildRequestBody(service, "exception", new Object[] {}));
            testCase3.setExpectStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            testCase3.setExpectRespBodyContain("test runtime exception");
            testCases.add(testCase3);

            // test invoke no-exist method
            MicroserviceTestCase testCase4 = new MicroserviceTestCase(clazz, isCXF, true);
            testCase4.setRequestBody(buildRequestBody(service, "no_exist_method", new Object[] {}));
            testCase4.setExpectStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            testCase4.setExpectRespBodyContain("Failed to find the target method based on service");
            testCases.add(testCase4);

            // test invoke no-access method
            MicroserviceTestCase testCase5 = new MicroserviceTestCase(clazz, isCXF, true);
            testCase5.setRequestBody(buildRequestBody(service, "privateFunc", new Object[] {}));
            testCase5.setExpectStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            testCase5.setExpectRespBodyContain("Can not access the method 'privateFunc'");
            testCases.add(testCase5);

            // test get with bad args size
            MicroserviceTestCase testCase6 = new MicroserviceTestCase(clazz, isCXF, true);
            testCase6.setRequestBody(
                buildRequestBody(service, "get", new Object[] {"foo", "expected-one-arg-but-two"}));
            testCase6.setExpectStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            testCase6.setExpectRespBodyContain("The length of the parameter is incorrect");
            testCases.add(testCase6);

            // test post with bad type arg
            MicroserviceTestCase testCase7 = new MicroserviceTestCase(clazz, isCXF, true);
            testCase7.setRequestBody(buildRequestBody(service, "post", new Object[] {123}));
            testCase7.setExpectStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            testCase7.setExpectRespBodyContain("An exception occurred when converting method parameter by given input");
            testCases.add(testCase7);

            // test chinese encoding [simple get]
            MicroserviceTestCase testCase8 = new MicroserviceTestCase(clazz, isCXF, true);
            testCase8.setRequestBody(buildRequestBody(service, "get", new Object[] {"张三"}));
            testCase8.setExpectRespBody(respPrefix + " get 张三");
            testCases.add(testCase8);

            // test chinese encoding [post a person]
            MicroserviceTestCase testCase9 = new MicroserviceTestCase(clazz, isCXF, true);
            Person person3 = new Person();
            person3.setName("张三");
            testCase9.setRequestBody(buildRequestBody(service, "post", new Object[] {person3}));
            testCase9.setExpectRespBody(respPrefix + " post 张三");
            testCases.add(testCase9);
        }
        return testCases;
    }

    @Before
    public void prepareTest() throws NoSuchFieldException, IllegalAccessException {
        MicroserviceAdapterTestUtil.reset();
    }

    @Test
    public void testHandler() throws JsonProcessingException {
        LOGGER.info("Input RequestBody={}", testCase.getRequestBody());
        LOGGER.info("Expect StatusCode={}", testCase.getExpectStatusCode());
        LOGGER.info("Expect RespBody={}", testCase.getExpectRespBody());
        LOGGER.info("Expect RespBodyContain={}", testCase.getExpectRespBodyContain());

        MicroserviceAdapter microserviceAdapter = MicroserviceAdapter.getInstance();
        microserviceAdapter.initialize(null);
        FunctionContext<?> functionContext = new TestContext();
        YrHttpRequest httpRequest = new YrHttpRequestBuilder(functionContext).body(testCase.getRequestBody()).build();

        YrHttpResponse response = microserviceAdapter.invoke(httpRequest, functionContext);

        assertThat(response.getStatusCode()).isEqualTo(testCase.getExpectStatusCode());

        if (testCase.getExpectRespBody() != null) {
            assertThat(OBJECTMAPPER.readValue(response.getRespBody(), String.class)).isEqualTo(
                testCase.getExpectRespBody());
        }

        if (testCase.getExpectRespBodyContain() != null) {
            assertThat(response.getRespBody()).contains(testCase.getExpectRespBodyContain());
        }
    }

    @Test
    public void testSpringBootProperties() {
        MicroserviceAdapter microserviceAdapter = MicroserviceAdapter.getInstance();
        microserviceAdapter.initialize(null);
        assertThat(System.getProperty("spring.mvc.servlet.load-on-startup")).isEqualTo("1");

        System.setProperty("spring.mvc.servlet.load-on-startup", "2");
        microserviceAdapter.initialize(null);
        assertThat(System.getProperty("spring.mvc.servlet.load-on-startup")).isEqualTo("2");
    }

    @After
    public void reset() throws NoSuchFieldException, IllegalAccessException {
        MicroserviceAdapterTestUtil.reset();
        System.clearProperty("spring.mvc.servlet.load-on-startup");
    }

    private static String buildRequestBody(String service, String method, Object[] args) {
        try {
            List<String> argList = new ArrayList<>();
            if (args != null && args.length != 0) {
                for (Object arg : args) {
                    argList.add(OBJECTMAPPER.writeValueAsString(arg));
                }
            }
            InvokeEvent invokeEvent = new InvokeEvent(service, method);
            invokeEvent.setArgs(argList);
            return OBJECTMAPPER.writeValueAsString(invokeEvent);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testDebugMode() throws JsonProcessingException {
        MicroserviceAdapter microserviceAdapter = MicroserviceAdapter.getInstance();
        microserviceAdapter.initialize(null);
        FunctionContext<?> functionContext = new TestContext();
        YrHttpRequest httpRequest = new YrHttpRequestBuilder(functionContext).body(testCase.getRequestBody()).build();

        YrHttpResponse response = microserviceAdapter.invoke(httpRequest, functionContext);

        assertThat(response.getStatusCode()).isEqualTo(testCase.getExpectStatusCode());

        if (testCase.getExpectRespBody() != null) {
            System.out.println("response value is " + response.getRespBody());
            assertThat(OBJECTMAPPER.readValue(response.getRespBody(), String.class)).isEqualTo(
                    testCase.getExpectRespBody());
        }

        if (testCase.getExpectRespBodyContain() != null) {
            assertThat(response.getRespBody()).contains(testCase.getExpectRespBodyContain());
        }
    }
}
