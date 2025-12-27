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

package com.yuanrong.m2s.sdk;

import com.yuanrong.m2s.sdk.auth.AppCredential;
import com.yuanrong.m2s.sdk.core.HttpClientImpl;

/**
 * HttpClientBuilder
 *
 * @since 2022/11/17
 */
public class FunctionClientBuilder {
    private String apiEndpoint;

    private AppCredential appCredential;

    private int timeoutSecond = 30;

    private int maxConn = 500;

    private int maxConnPerRoute = 500;

    /**
     * Set an apiEndpoint to builder.
     *
     * @param apiEndpoint apiEndpoint
     * @return FunctionClientBuilder
     */
    public FunctionClientBuilder withApiEndpoint(String apiEndpoint) {
        this.apiEndpoint = apiEndpoint;
        return this;
    }

    /**
     * Set an appCredential to builder.
     *
     * @param appCredential AppCredential
     * @return FunctionClientBuilder
     */
    public FunctionClientBuilder withAppCredential(AppCredential appCredential) {
        this.appCredential = appCredential;
        return this;
    }

    /**
     * Set timeout of http client in second
     *
     * @param timeoutSecond timeout of http client in second
     *
     * @return FunctionClientBuilder
     */
    public FunctionClientBuilder withTimeoutSecond(int timeoutSecond) {
        this.timeoutSecond = timeoutSecond;
        return this;
    }

    /**
     * Set max connection of http client
     *
     * @param maxConn max connection of http client
     *
     * @return FunctionClientBuilder
     */
    public FunctionClientBuilder withMaxConnection(int maxConn) {
        this.maxConn = maxConn;
        return this;
    }

    /**
     * Set max connection per route
     *
     * @param maxConnPerRoute max connection per route
     *
     * @return FunctionClientBuilder
     */
    public FunctionClientBuilder withMaxConnPerRoute(int maxConnPerRoute) {
        this.maxConnPerRoute = maxConnPerRoute;
        return this;
    }

    /**
     * Build a FunctionClient.
     *
     * @return FunctionClient
     */
    public FunctionClient build() {
        HttpClientImpl rpcClient = new HttpClientImpl(timeoutSecond, maxConnPerRoute, maxConn);
        if (apiEndpoint != null) {
            rpcClient.withApiEndpoint(apiEndpoint);
        }
        if (appCredential != null) {
            rpcClient.withAppCredential(appCredential);
        }
        return new FunctionClient(rpcClient);
    }
}
