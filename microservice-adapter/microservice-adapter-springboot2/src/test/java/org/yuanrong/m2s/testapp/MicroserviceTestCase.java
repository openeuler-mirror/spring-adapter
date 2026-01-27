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

package org.yuanrong.m2s.testapp;

import org.springframework.http.HttpStatus;

/**
 * TestCase for FunctionInvoker: CXF or general Spring Boot
 *
 * @since 2022/8/4
 */
public class MicroserviceTestCase {
    /**
     * CXF or SpringBoot only
     */
    private final boolean isCXF;

    /**
     * Function request or REST request (default)
     */
    private final boolean isFunction;

    /**
     * spring start class
     */
    private final String springStartClass;

    private String httpMethod;

    private String requestPath;

    private String requestBody;

    private String queryParam;

    private Object expectRespBody;

    private String expectRespBodyContain;

    private int expectStatusCode = HttpStatus.OK.value();

    public MicroserviceTestCase(Class<?> startClass, boolean isCXF) {
        this(startClass, isCXF, false);
    }

    public MicroserviceTestCase(Class<?> startClass, boolean isCXF, boolean isFunction) {
        this.isCXF = isCXF;
        this.springStartClass = startClass.getName();
        this.isFunction = isFunction;
    }

    public boolean isCXF() {
        return isCXF;
    }

    public boolean isFunction() {
        return isFunction;
    }

    public String getSpringStartClass() {
        return springStartClass;
    }

    public String getHttpMethod() {
        return httpMethod;
    }

    public void setHttpMethod(String httpMethod) {
        this.httpMethod = httpMethod;
    }

    public String getRequestPath() {
        return requestPath;
    }

    public void setRequestPath(String requestPath) {
        this.requestPath = requestPath;
    }

    public Object getExpectRespBody() {
        return expectRespBody;
    }

    public void setExpectRespBody(Object expectRespBody) {
        this.expectRespBody = expectRespBody;
    }

    public String getRequestBody() {
        return requestBody;
    }

    public void setRequestBody(String requestBody) {
        this.requestBody = requestBody;
    }

    public String getQueryParam() {
        return queryParam;
    }

    public void setQueryParam(String queryParam) {
        this.queryParam = queryParam;
    }

    public int getExpectStatusCode() {
        return expectStatusCode;
    }

    public void setExpectStatusCode(int expectStatusCode) {
        this.expectStatusCode = expectStatusCode;
    }

    public String getExpectRespBodyContain() {
        return expectRespBodyContain;
    }

    public void setExpectRespBodyContain(String expectRespBodyContain) {
        this.expectRespBodyContain = expectRespBodyContain;
    }
}