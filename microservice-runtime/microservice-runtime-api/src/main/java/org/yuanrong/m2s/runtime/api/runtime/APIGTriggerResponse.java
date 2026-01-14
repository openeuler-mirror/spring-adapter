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

import java.util.Map;

/**
 * APIGTriggerResponse
 *
 * @since 2022/11/15
 */
public class APIGTriggerResponse {
    private String body;

    private Map<String, String> headers;

    private int statusCode = 200;

    private boolean isBase64Encoded;

    /**
     * No arguments' constructor.
     */
    public APIGTriggerResponse() {
    }

    /**
     * All arguments' constructor.
     *
     * @param body {@linkplain String body}.
     * @param headers Request headers.
     * @param statusCode Status code.
     * @param isBase64Encoded {@code boolean} is 'base64' encode format.
     */
    public APIGTriggerResponse(String body, Map<String, String> headers, int statusCode, boolean isBase64Encoded) {
        this.body = body;
        this.headers = headers;
        this.statusCode = statusCode;
        this.isBase64Encoded = isBase64Encoded;
    }

    /**
     * Get {@link #body}.
     *
     * @return {@link #body}.
     */
    public String getBody() {
        return body;
    }

    /**
     * Set {@link #body}.
     *
     * @param body {@link #body}.
     */
    public void setBody(String body) {
        this.body = body;
    }

    /**
     * Set {@link #headers}.
     *
     * @param headers {@link #headers}.
     */
    public void setHeaders(Map<String, String> headers) {
        this.headers = headers;
    }

    /**
     * Get {@link #headers}.
     *
     * @return {@link #headers}.
     */
    public Map<String, String> getHeaders() {
        return headers;
    }

    /**
     * Get {@link #statusCode}.
     *
     * @return {@link #statusCode}.
     */
    public int getStatusCode() {
        return statusCode;
    }

    /**
     * Set {@link #statusCode}.
     *
     * @param statusCode {@link #statusCode}.
     */
    public void setStatusCode(int statusCode) {
        this.statusCode = statusCode;
    }

    /**
     * Get {@link #isBase64Encoded}.
     *
     * @return {@link #isBase64Encoded}.
     */
    public boolean isBase64Encoded() {
        return isBase64Encoded;
    }

    /**
     * Set {@link #isBase64Encoded}.
     *
     * @param isBase64Encoded {@link #isBase64Encoded}.
     */
    public void setBase64Encoded(boolean isBase64Encoded) {
        this.isBase64Encoded = isBase64Encoded;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}
