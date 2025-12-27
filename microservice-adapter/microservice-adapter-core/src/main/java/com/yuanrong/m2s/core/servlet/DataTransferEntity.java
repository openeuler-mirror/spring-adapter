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

package com.yuanrong.m2s.core.servlet;

import com.yuanrong.m2s.model.Headers;

/**
 * struct used to interact with frontend
 *
 * @since 2024/7/16
 */
public class DataTransferEntity {
    private final String requestID;
    private final String responseStreamName;
    private final Headers responseHeaders;
    private final int statusCode;
    private final String tenantID;

    public DataTransferEntity(String requestID, String responseStreamName, Headers responseHeaders,
                              int statusCode, String tenantID) {
        this.requestID = requestID;
        this.responseStreamName = responseStreamName;
        this.responseHeaders = responseHeaders;
        this.statusCode = statusCode;
        this.tenantID = tenantID;
    }

    public String getRequestID() {
        return requestID;
    }

    public String getResponseStreamName() {
        return responseStreamName;
    }

    public Headers getResponseHeaders() {
        return responseHeaders;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getTenantID() {
        return tenantID;
    }
}
