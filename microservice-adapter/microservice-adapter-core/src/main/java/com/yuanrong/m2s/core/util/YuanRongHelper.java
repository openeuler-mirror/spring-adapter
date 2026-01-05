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

package com.yuanrong.m2s.core.util;

import com.yuanrong.m2s.model.ServerlessContext;
import com.yuanrong.m2s.model.ServerlessFunctionContext;
import com.yuanrong.m2s.runtime.api.FunctionContext;

/**
 * YuanRong helper
 *
 * @since 2021-12-20
 */
public class YuanRongHelper {
    private static final ThreadLocal<FunctionContext<?>> THREADLOCAL = new InheritableThreadLocal<>();

    /**
     * Save FunctionContext
     *
     * @param context FunctionContext
     */
    public static void saveContext(FunctionContext<?> context) {
        THREADLOCAL.set(context);
    }

    /**
     * Remove FunctionContext
     */
    public static void removeContext() {
        THREADLOCAL.remove();
    }

    /**
     * Get FunctionContext
     *
     * @return FunctionContext
     */
    public static FunctionContext<?> getContext() {
        return THREADLOCAL.get();
    }

    /**
     * Retrieves the function context from a thread-local storage.
     * If the context exists, it returns the existing context.
     * If not, it creates a new ServerlessContext and wraps it in a FunctionContext object
     *
     * @return FunctionContext containing the context
     */
    public static FunctionContext<?> getOrCreateContext() {
        FunctionContext<?> functionContext = THREADLOCAL.get();
        if (functionContext != null) {
            return functionContext;
        }
        // not save in THREADLOCAL as it cannot be removed
        return new ServerlessFunctionContext(new ServerlessContext());
    }
}
