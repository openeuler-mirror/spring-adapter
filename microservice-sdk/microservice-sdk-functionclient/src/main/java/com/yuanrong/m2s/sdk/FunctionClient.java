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

import com.yuanrong.m2s.sdk.core.FunctionRequest;
import com.yuanrong.m2s.sdk.core.RpcClient;
import com.yuanrong.m2s.sdk.util.ContextUtils;
import com.yuanrong.m2s.sdk.util.SecurityUtils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The function client for invoking microservice serverless function.
 *
 * @since 2022/10/13
 */
public class FunctionClient {
    private static final Logger LOGGER = LoggerFactory.getLogger(FunctionClient.class);
    private final RpcClient rpcClient;

    /**
     * Constructor with rpcClient
     *
     * @param rpcClient RpcClient
     */
    public FunctionClient(RpcClient rpcClient) {
        this.rpcClient = rpcClient;
    }

    /**
     * New FunctionClientBuilder
     *
     * @return FunctionClientBuilder
     */
    public static FunctionClientBuilder newBuilder() {
        return new FunctionClientBuilder();
    }

    /**
     * Invoke serverless function.
     *
     * @param request the function request
     * @param <T> the return type
     * @return the object of T
     */
    public <T> T invoke(FunctionRequest<T> request) {
        long time = System.currentTimeMillis();
        String traceId = ContextUtils.startTrace();
        T value = rpcClient.invoke(request);
        ContextUtils.endTrace();
        LOGGER.info(
                "functionClient invoke cost: {} ms, traceId: {}",
                (System.currentTimeMillis() - time),
                SecurityUtils.replaceCrlf(traceId));
        return value;
    }
}
