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

package com.yuanrong.m2s.model;

import com.yuanrong.m2s.runtime.api.FunctionContext;
import com.yuanrong.m2s.utils.MediaType;

import java.util.Collection;
import java.util.Map;
import java.util.Objects;

/**
 * YuanRong HttpRequest Builder
 *
 * @since 2021-12-20
 */
public class YrHttpRequestBuilder {
    private static final String CONTENT_TYPE = "Content-Type";

    private YrHttpRequest request;

    /**
     * Create a YuanRong HttpRequest Builder for functionRequest
     *
     * @param context FunctionContext
     */
    public YrHttpRequestBuilder(FunctionContext<?> context) {
        this(null, null, context, true);
    }

    /**
     * Create a YuanRong HttpRequest Builder for RESTRequest
     *
     * @param path requestPath
     * @param httpMethod httpMethod
     * @param context FunctionContext
     */
    public YrHttpRequestBuilder(String path, String httpMethod, FunctionContext<?> context) {
        this(path, httpMethod, context, false);
    }

    private YrHttpRequestBuilder(String path, String httpMethod, FunctionContext<?> context, boolean isFunctionReq) {
        this.request = new YrHttpRequest();
        if (!isFunctionReq) {
            Objects.requireNonNull(path, "Request path cannot be null");
            Objects.requireNonNull(httpMethod, "HttpMethod cannot be null");
            String correctPath = path;
            if (!path.startsWith("/")) {
                correctPath = "/" + path;
            }
            this.request.setHttpMethod(httpMethod);
            this.request.setPath(correctPath);
        }
        this.request.setFunctionRequest(isFunctionReq);
        this.request.setContext(context);
    }

    /**
     * Build and get YuanRong HttpRequest
     *
     * @return YuanRong HttpRequest object
     */
    public YrHttpRequest build() {
        return this.request;
    }

    /**
     * Add a header
     *
     * @param key header key
     * @param value header value
     * @return YuanRong HttpRequest Builder object
     */
    public YrHttpRequestBuilder header(String key, String value) {
        this.request.getMultiValueHeaders().add(key, value);
        return this;
    }

    /**
     * Add headers by single key and value map
     *
     * @param headers single key and value map
     * @return YuanRong HttpRequest Builder object
     */
    public YrHttpRequestBuilder headers(Map<String, String> headers) {
        if (headers != null && !headers.isEmpty()) {
            for (Map.Entry<String, String> entry : headers.entrySet()) {
                this.request.getMultiValueHeaders().add(entry.getKey(), entry.getValue());
            }
        }
        return this;
    }

    /**
     * Add headers by single key and multiple value map
     *
     * @param headers single key and multiple value map
     * @return YuanRong HttpRequest Builder object
     */
    public YrHttpRequestBuilder multiValueHeaders(Map<String, ? extends Collection<String>> headers) {
        if (headers != null && !headers.isEmpty()) {
            for (Map.Entry<String, ? extends Collection<String>> entry : headers.entrySet()) {
                if (entry.getValue() == null) {
                    continue;
                }
                this.request.getMultiValueHeaders().addAll(entry.getKey(), entry.getValue());
            }
        }
        return this;
    }

    /**
     * Set queryString parameters
     *
     * @param queryString queryString parameters
     * @return YuanRong HttpRequest Builder object
     */
    public YrHttpRequestBuilder queryStringParameters(String queryString) {
        if (queryString != null && !queryString.isEmpty()) {
            this.request.setPath(this.request.getPath() + "?" + queryString);
        }
        return this;
    }

    /**
     * Set request body
     *
     * @param body request body
     * @return YuanRong HttpRequest Builder object
     */
    public YrHttpRequestBuilder body(String body) {
        this.request.setBody(body);
        return this;
    }

    /**
     * Set json contentType
     *
     * @return YuanRong HttpRequest Builder object
     */
    public YrHttpRequestBuilder json() {
        return this.header(CONTENT_TYPE, MediaType.APPLICATION_JSON);
    }

    @Override
    public String toString() {
        return "YrHttpRequestBuilder{" + "request=" + request + '}';
    }
}
