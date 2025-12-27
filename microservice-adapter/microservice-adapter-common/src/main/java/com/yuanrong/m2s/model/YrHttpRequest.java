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

import com.yuanrong.m2s.exception.FunctionRuntimeException;
import com.yuanrong.m2s.runtime.api.FunctionContext;
import com.yuanrong.m2s.utils.SecurityUtils;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Getter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * YuanRong HttpRequest
 *
 * @since 2021-12-20
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class YrHttpRequest {
    private static final Logger LOGGER = LoggerFactory.getLogger(YrHttpRequest.class);

    private String body;

    private Map<String, List<String>> queryStringParameters;

    private Headers multiValueHeaders;

    private Map<String, String> pathParameters;

    private String httpMethod;

    private boolean isBase64Encoded;

    @Getter
    private String requestID = UUID.randomUUID().toString();

    private FunctionContext context;

    /**
     * functionRequest flag, it will be true when invoking by given service and method
     */
    private boolean isFunctionRequest = false;

    private String path;

    public YrHttpRequest() {
        this.multiValueHeaders = new Headers();
        this.pathParameters = new HashMap<>();
        this.queryStringParameters = new LinkedHashMap<>();
    }

    /**
     * Get QueryString
     *
     * @return QueryString
     */
    @JsonIgnore
    public String getQueryString() {
        StringBuilder params = new StringBuilder();
        for (Map.Entry<String, List<String>> entry : this.getQueryStringParameters().entrySet()) {
            List<String> values = entry.getValue();
            for (String value : values) {
                String separator = params.length() == 0 ? "?" : "&";
                params.append(separator).append(entry.getKey()).append('=');
                String encodedValue = encode(value);
                if (encodedValue != null) {
                    params.append(encodedValue);
                }
            }
        }
        return params.toString();
    }

    private String encode(String value) {
        if (value == null) {
            return null;
        }
        try {
            return URLEncoder.encode(value, StandardCharsets.UTF_8.name());
        } catch (UnsupportedEncodingException e) {
            // This should never happen.
            LOGGER.error("The url query string encoding failed.");
            throw new FunctionRuntimeException("The url query string encoding failed.", e);
        }
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public Map<String, List<String>> getQueryStringParameters() {
        return queryStringParameters;
    }

    public void setQueryStringParameters(Map<String, List<String>> queryStringParameters) {
        this.queryStringParameters = queryStringParameters;
    }

    public Headers getMultiValueHeaders() {
        return multiValueHeaders;
    }

    public void setMultiValueHeaders(Headers multiValueHeaders) {
        this.multiValueHeaders = multiValueHeaders;
    }

    public Map<String, String> getPathParameters() {
        return this.pathParameters;
    }

    public void setPathParameters(Map<String, String> pathParameters) {
        this.pathParameters = pathParameters;
    }

    public String getHttpMethod() {
        return this.httpMethod;
    }

    public void setHttpMethod(String httpMethod) {
        this.httpMethod = httpMethod;
    }

    public boolean isFunctionRequest() {
        return this.isFunctionRequest;
    }

    public void setFunctionRequest(boolean isFunctionRequest) {
        this.isFunctionRequest = isFunctionRequest;
    }

    @JsonProperty("isBase64Encoded")
    public boolean isBase64Encoded() {
        return this.isBase64Encoded;
    }

    public void setBase64Encoded(boolean isBase64Encoded) {
        this.isBase64Encoded = isBase64Encoded;
    }

    public String getPath() {
        return this.path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    void setContext(FunctionContext context) {
        this.context = context;
        LOGGER.debug("request ID is {}, context reqID {}", SecurityUtils.replaceCrlf(this.requestID),
            SecurityUtils.replaceCrlf(this.context == null ? "" : this.context.getTraceID()));
    }

    public FunctionContext getFunctionContext() {
        return this.context;
    }

    @Override
    public String toString() {
        return "YrHttpRequest{" + "body='" + body + '\'' + ", queryStringParameters=" + queryStringParameters
            + ", multiValueHeaders=" + multiValueHeaders + ", pathParameters=" + pathParameters + ", httpMethod='"
            + httpMethod + '\'' + ", isBase64Encoded=" + isBase64Encoded + ", isFunctionRequest=" + isFunctionRequest
            + ", path='" + path + ", requestID=" + requestID + '\'' + '}';
    }
}
