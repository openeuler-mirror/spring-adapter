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

package org.yuanrong.m2s.runtime.api.runtime;

import org.apache.commons.lang3.builder.ToStringBuilder;

import java.util.List;
import java.util.Map;

/**
 * APIGTriggerEvent
 *
 * @since 2022/11/15
 */
public class APIGTriggerEvent {
    private boolean isBase64Encoded;

    private String httpMethod;

    private String path;

    private String body;

    private Map<String, Object> pathParameters;

    private Map<String, List<String>> headers;

    private Map<String, List<String>> queryStringParameters;

    /**
     * Return request body encode format. Return true if the format is 'base64'.
     *
     * @return {@code boolean} is 'base64' encode format.
     */
    public boolean isBase64Encoded() {
        return isBase64Encoded;
    }

    /**
     * Set request body encode format. Set true if the format is 'base64'.
     *
     * @param isBase64Encoded {@code boolean} is 'base64' encode format.
     */
    public void setBase64Encoded(boolean isBase64Encoded) {
        this.isBase64Encoded = isBase64Encoded;
    }

    /**
     * Get http method.
     *
     * @return {@linkplain String http method}.
     */
    public String getHttpMethod() {
        return httpMethod;
    }

    /**
     * Set http method.
     *
     * @param httpMethod {@linkplain String http method}.
     */
    public void setHttpMethod(String httpMethod) {
        this.httpMethod = httpMethod;
    }

    /**
     * Get request path.
     *
     * @return {@linkplain String request path}.
     */
    public String getPath() {
        return path;
    }

    /**
     * Set request path.
     *
     * @param path {@linkplain String request path}.
     */
    public void setPath(String path) {
        this.path = path;
    }

    /**
     * Get body.
     *
     * @return {@linkplain String body}.
     */
    public String getBody() {
        return body;
    }

    /**
     * Set body.
     *
     * @param body {@linkplain String body}.
     */
    public void setBody(String body) {
        this.body = body;
    }

    /**
     * Get path parameters
     *
     * @return Path parameters.
     */
    public Map<String, Object> getPathParameters() {
        return pathParameters;
    }

    /**
     * Set path parameters.
     *
     * @param pathParameters Path parameters.
     */
    public void setPathParameters(Map<String, Object> pathParameters) {
        this.pathParameters = pathParameters;
    }

    /**
     * Get request headers.
     *
     * @return Request headers.
     */
    public Map<String, List<String>> getHeaders() {
        return headers;
    }

    /**
     * Set request headers.
     *
     * @param headers Request headers.
     */
    public void setHeaders(Map<String, List<String>> headers) {
        this.headers = headers;
    }

    /**
     * Get query parameters.
     *
     * @return Query parameters.
     */
    public Map<String, List<String>> getQueryStringParameters() {
        return queryStringParameters;
    }

    /**
     * Set query parameters.
     *
     * @param queryStringParameters Query parameters.
     */
    public void setQueryStringParameters(Map<String, List<String>> queryStringParameters) {
        this.queryStringParameters = queryStringParameters;
    }

    /**
     * Get the first value from headers according to the specified key.
     *
     * @param key {@linkplain String key}.
     * @return {@linkplain String value}.
     */
    public String getHeaderFirst(String key) {
        if (this.headers == null) {
            return null;
        }
        List<String> list = this.headers.get(key);
        if (list == null || list.isEmpty()) {
            return null;
        }
        return list.get(0);
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}
