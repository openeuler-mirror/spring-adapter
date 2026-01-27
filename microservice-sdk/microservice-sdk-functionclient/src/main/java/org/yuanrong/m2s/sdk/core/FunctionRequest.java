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

package org.yuanrong.m2s.sdk.core;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * FunctionRequest
 *
 * @since 2022/12/7
 */
public class FunctionRequest<T> {
    private final String function;
    private final String service;
    private final String method;
    private final Class<T> resultType;
    private final Object[] args;
    private final Map<String, String> extraParams;

    /**
     * The constructor of FunctionRequest
     *
     * @param function function name
     * @param service service name
     * @param method function method
     * @param resultType result type
     * @param args request args
     */
    public FunctionRequest(String function, String service, String method, Class<T> resultType, Object[] args) {
        this.function = Objects.requireNonNull(function, "function can not be null");
        this.service = Objects.requireNonNull(service, "service can not be null");
        this.method = Objects.requireNonNull(method, "method can not be null");
        this.resultType = Objects.requireNonNull(resultType, "resultType can not be null");
        if (args != null) {
            this.args = Arrays.copyOf(args, args.length);
        } else {
            this.args = new Object[0];
        }
        this.extraParams = new HashMap<>();
    }

    /**
     * Add extra parameters.
     *
     * @param extraParams extra parameters
     */
    public void addExtraParams(Map<String, String> extraParams) {
        if (extraParams == null || extraParams.isEmpty()) {
            return;
        }
        this.extraParams.putAll(extraParams);
    }

    Map<String, String> getExtraParams() {
        return extraParams;
    }

    String getFunction() {
        return function;
    }

    String getService() {
        return service;
    }

    String getMethod() {
        return method;
    }

    Class<T> getResultType() {
        return resultType;
    }

    Object[] getArgs() {
        return args;
    }

    @Override
    public String toString() {
        return "FunctionRequest{"
                + "function='"
                + function
                + '\''
                + ", service='"
                + service
                + '\''
                + ", method='"
                + method
                + '\''
                + ", resultType="
                + resultType
                + ", args="
                + Arrays.toString(args)
                + ", extraParams="
                + extraParams
                + '}';
    }
}
