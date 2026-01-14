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

package org.yuanrong.m2s.runtime.api.bridge;

import org.yuanrong.m2s.runtime.api.FunctionContext;
import org.yuanrong.m2s.runtime.api.binder.FunctionInvokerImpl;

/**
 * <p>
 * Unified interface for invoking serverless functions.
 * </p>
 * <p>
 * Note: This interface abstracts the implementation of different platforms,
 * {@link FunctionInvokerImpl} in microservice-runtime-api will be removed
 * when built. Therefore, this class must be provided in the runtime implementation.
 * </p>
 *
 * @since 2022/9/29
 */
public interface FunctionInvoker<T> {
    /**
     * Invoke a serverless function.
     *
     * @param context the function context of adapter
     * @param functionName the function name
     * @param payload the invoking payload
     * @return the return value of function invoking
     */
    T invoke(FunctionContext<?> context, String functionName, String payload);
}

