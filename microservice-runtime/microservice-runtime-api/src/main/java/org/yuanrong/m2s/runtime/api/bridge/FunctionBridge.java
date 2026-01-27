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

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URL;
import java.util.Enumeration;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

/**
 * The unified serverless function invocation entry.
 *
 * @see FunctionInvoker
 * @since 2022/9/29
 */
public class FunctionBridge<T> {
    private static final Logger LOGGER = LoggerFactory.getLogger(FunctionBridge.class);

    // org.yuanrong.m2s.runtime.api.binder.FunctionInvokerImpl.
    private static final String FUNCTION_INVOKER_IMPL_PATH =
            "org/yuanrong/m2s/runtime/api/binder/FunctionInvokerImpl.class";

    static {
        checkMultiImplementation();
    }

    /**
     * Invoke a serverless function.
     *
     * @param context the function context of adapter
     * @param functionName the function name
     * @param payload the invoking payload
     * @return the return value of function invoking
     */
    public T invoke(FunctionContext<?> context, String functionName, String payload) {
        FunctionInvoker<T> caller = new FunctionInvokerImpl<>();
        return caller.invoke(context, functionName, payload);
    }

    /**
     * To avoid conflicts, a specific implementation of a function call can only
     * introduce one type of.
     */
    private static void checkMultiImplementation() {
        ClassLoader classLoader = FunctionBridge.class.getClassLoader();
        Enumeration<URL> paths;
        try {
            if (classLoader == null) {
                paths = ClassLoader.getSystemResources(FUNCTION_INVOKER_IMPL_PATH);
            } else {
                paths = classLoader.getResources(FUNCTION_INVOKER_IMPL_PATH);
            }
        } catch (IOException e) {
            throw new IllegalStateException(String.format(Locale.ROOT, "Load %s failed", FUNCTION_INVOKER_IMPL_PATH),
                e);
        }

        Set<URL> pathSet = new LinkedHashSet<>();
        while (paths.hasMoreElements()) {
            pathSet.add(paths.nextElement());
        }
        if (pathSet.size() != 1) {
            for (URL path : pathSet) {
                LOGGER.error("Found FunctionInvokerImpl in [{}]", path);
            }
            throw new IllegalStateException("Expected only 1 FunctionInvokerImpl, but found " + pathSet.size());
        }
    }
}
