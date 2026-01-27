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

package org.yuanrong.m2s.runtime.api.binder;

import org.yuanrong.m2s.runtime.api.FunctionContext;
import org.yuanrong.m2s.runtime.api.bridge.FunctionInvoker;

/**
 * The fake function call implementation, the class will be removed when built.
 *
 * @since 2022/9/29
 */
public class FunctionInvokerImpl<T> implements FunctionInvoker<T> {
    @Override
    public T invoke(FunctionContext<?> context, String functionName, String payload) {
        throw new UnsupportedOperationException(
                "This code should have never made it into microservice-runtime-api.jar");
    }
}
