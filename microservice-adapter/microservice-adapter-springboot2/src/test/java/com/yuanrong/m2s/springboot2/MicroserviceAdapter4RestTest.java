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
import com.yuanrong.m2s.testapp.MicroserviceTestCase;
import com.yuanrong.m2s.testapp.TestContext;
import com.yuanrong.m2s.testapp.cxf.CxfApplication;
import com.yuanrong.m2s.testapp.springboot.Application;

import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import javax.ws.rs.core.MediaType;

/**
 * MicroserviceAdapter test for REST Request
 *
 * @since 2022/8/4
 */
@RunWith(Parameterized.class)
public class MicroserviceAdapter4RestTest {
    MicroserviceTestCase testCase;

    /**
     * FunctionInvokerTest
     *
     * @param testCase testCase
     */
    public MicroserviceAdapter4RestTest(MicroserviceTestCase testCase) {
        this.testCase = testCase;
        System.setProperty(Constants.SPRING_START_CLASS_KEY, testCase.getSpringStartClass());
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
            String pathPrefix = isCXF ? "/services/cxf" : "";
            String respPrefix = isCXF ? "cxf" : "dispatcher";
            // test get
            MicroserviceTestCase testCase1 = new MicroserviceTestCase(clazz, isCXF);
            testCase1.setHttpMethod("GET");
            testCase1.setRequestPath(pathPrefix + "/person/get");
            testCase1.setQueryParam("name=foo");
            testCase1.setExpectRespBody(respPrefix + " get foo");
            testCases.add(testCase1);
            // test post
            MicroserviceTestCase testCase2 = new MicroserviceTestCase(clazz, isCXF);
            testCase2.setHttpMethod("POST");
            testCase2.setRequestPath(pathPrefix + "/person/post");
            testCase2.setRequestBody("{\"name\":\"bar\", \"age\":21}");
            testCase2.setExpectRespBody(respPrefix + " post bar");
            testCases.add(testCase2);
            // test get with error
            MicroserviceTestCase testCase3 = new MicroserviceTestCase(clazz, isCXF);
            testCase3.setHttpMethod("GET");
            testCase3.setRequestPath(pathPrefix + "/person/runtime-exception");
            testCase3.setExpectStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            testCase3.setExpectRespBodyContain("invoke function error");
            testCases.add(testCase3);
            // test chinese encoding [POST]
            MicroserviceTestCase testCase4 = new MicroserviceTestCase(clazz, isCXF);
            testCase4.setHttpMethod("POST");
            testCase4.setRequestPath(pathPrefix + "/person/post");
            testCase4.setRequestBody("{\"name\":\"张三\", \"age\":21}");
            testCase4.setExpectRespBody(respPrefix + " post 张三");
            testCases.add(testCase4);
            // test chinese encoding [GET]
            MicroserviceTestCase testCase5 = new MicroserviceTestCase(clazz, isCXF);
            testCase5.setHttpMethod("GET");
            testCase5.setRequestPath(pathPrefix + "/person/get");
            testCase5.setQueryParam("name=张三");
            testCase5.setExpectRespBody(respPrefix + " get 张三");
            testCases.add(testCase5);

            MicroserviceTestCase testCase6 = new MicroserviceTestCase(clazz, isCXF);
            testCase6.setHttpMethod("GET");
            testCase6.setRequestPath(pathPrefix + "/person/variable/张 三");
            testCase6.setExpectRespBody(respPrefix + " var 张 三");
            testCases.add(testCase6);

            MicroserviceTestCase testCase7 = new MicroserviceTestCase(clazz, isCXF);
            testCase7.setHttpMethod("GET");
            testCase7.setRequestPath(pathPrefix + "/person/get");
            testCase7.setQueryParam("name=fo%3Do");
            testCase7.setExpectRespBody(respPrefix + " get fo=o");
            testCases.add(testCase7);

            MicroserviceTestCase testCase8 = new MicroserviceTestCase(clazz, isCXF);
            testCase8.setHttpMethod("GET");
            testCase8.setRequestPath(pathPrefix + "/person/get");
            testCase8.setQueryParam("name=fo%26o======");
            testCase8.setExpectRespBody(respPrefix + " get fo&o======");
            testCases.add(testCase8);

            MicroserviceTestCase testCase9 = new MicroserviceTestCase(clazz, isCXF);
            testCase9.setHttpMethod("GET");
            testCase9.setRequestPath(pathPrefix + "/person/get");
            testCase9.setQueryParam("name=fo&o");
            testCase9.setExpectRespBody(respPrefix + " get fo");
            testCases.add(testCase9);

            MicroserviceTestCase testCase10 = new MicroserviceTestCase(clazz, isCXF);
            testCase10.setHttpMethod("GET");
            testCase10.setRequestPath(pathPrefix + "/person/get");
            testCase10.setQueryParam("name=====foo%26%3Dtest");
            testCase10.setExpectRespBody(respPrefix + " get ====foo&=test");
            testCases.add(testCase10);

            MicroserviceTestCase testCase11 = new MicroserviceTestCase(clazz, isCXF);
            testCase11.setHttpMethod("GET");
            testCase11.setRequestPath(pathPrefix + "/person/get");
            testCase11.setQueryParam("%3Dname=====foo%26%3Dtest");
            testCase11.setExpectRespBody(respPrefix + " get null");
            testCases.add(testCase11);
        }
        return testCases;
    }

    @Test
    public void testHandler() {
        MicroserviceAdapter microserviceAdapter = MicroserviceAdapter.getInstance();
        microserviceAdapter.initialize(null);
        FunctionContext<?> functionContext = new TestContext();
        YrHttpRequest httpRequest = new YrHttpRequestBuilder(testCase.getRequestPath(), testCase.getHttpMethod(),
            functionContext).queryStringParameters(testCase.getQueryParam())
            .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON)
            .body(testCase.getRequestBody())
            .build();

        YrHttpResponse response = microserviceAdapter.invoke(httpRequest, functionContext);

        assertThat(response.getStatusCode()).isEqualTo(testCase.getExpectStatusCode());

        if (testCase.getExpectRespBody() != null) {
            assertThat(response.getRespBody()).isEqualTo(testCase.getExpectRespBody());
        }

        if (testCase.getExpectRespBodyContain() != null) {
            assertThat(response.getRespBody()).contains(testCase.getExpectRespBodyContain());
        }
    }

    @After
    public void reset() throws NoSuchFieldException, IllegalAccessException {
        MicroserviceAdapterTestUtil.reset();
    }
}
