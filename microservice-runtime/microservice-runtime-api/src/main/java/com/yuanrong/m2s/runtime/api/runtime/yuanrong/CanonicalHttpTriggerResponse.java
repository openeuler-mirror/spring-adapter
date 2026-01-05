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

package com.yuanrong.m2s.runtime.api.runtime.yuanrong;

import java.util.HashMap;
import java.util.Map;

/**
 * Canonical HttpTrigger Response
 *
 * @since 2019/9/24
 */
public class CanonicalHttpTriggerResponse {
    private String body;

    private Map<String, String> headers;

    private String contentType;

    private int statusCode;

    /**
     * Instantiates a new Canonical response.
     *
     * @param builder the builder
     */
    public CanonicalHttpTriggerResponse(Builder builder) {
        body = builder.body;
        contentType = builder.contentType;
        headers = builder.headers;
        statusCode = builder.statusCode;
    }

    /**
     * Gets body.
     *
     * @return the body
     */
    public String getBody() {
        return body;
    }

    /**
     * Sets body.
     *
     * @param body the body
     */
    public void setBody(String body) {
        this.body = body;
    }

    /**
     * Gets headers.
     *
     * @return the headers
     */
    public Map<String, String> getHeaders() {
        return headers;
    }

    /**
     * Sets headers.
     *
     * @param headers the headers
     */
    public void setHeaders(Map<String, String> headers) {
        this.headers.putAll(headers);
    }

    /**
     * Gets content type.
     *
     * @return the content type
     */
    public String getContentType() {
        return contentType;
    }

    /**
     * Sets content type.
     *
     * @param contentType the content type
     */
    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    /**
     * Gets status code.
     *
     * @return the status code
     */
    public int getStatusCode() {
        return statusCode;
    }

    /**
     * Sets status code.
     *
     * @param statusCode the status code
     */
    public void setStatusCode(int statusCode) {
        this.statusCode = statusCode;
    }

    /**
     * The type Builder.
     */
    public static final class Builder {
        private String body;

        private Map<String, String> headers;

        private String contentType;

        private int statusCode = 200;

        {
            headers = new HashMap<>(0);
        }

        /**
         * Response body, which must be a string. If body is binary, Base64 encoding is required first.
         *
         * @param body the body
         * @return the builder
         */
        public Builder withBody(String body) {
            this.body = body;
            return this;
        }

        /**
         * Set Response headers
         *
         * @param headers the headers
         * @return the builder
         */
        public Builder withHeaders(Map<String, String> headers) {
            this.headers.putAll(headers);
            return this;
        }

        /**
         * Set content-type.
         *
         * @param contentType the content type
         * @return the builder
         */
        public Builder withContentType(String contentType) {
            this.contentType = contentType;
            return this;
        }

        /**
         * Set http status code.
         *
         * @param statusCode the status code
         * @return the builder
         */
        public Builder withStatusCode(int statusCode) {
            this.statusCode = statusCode;
            return this;
        }

        /**
         * Build canonical response.
         *
         * @return the canonical response
         */
        public CanonicalHttpTriggerResponse build() {
            return new CanonicalHttpTriggerResponse(this);
        }
    }

    @Override
    public String toString() {
        return "CanonicalHttpTriggerResponse{"
                + "body='"
                + body
                + '\''
                + ", headers="
                + headers
                + ", contentType='"
                + contentType
                + '\''
                + ", statusCode="
                + statusCode
                + '}';
    }
}
