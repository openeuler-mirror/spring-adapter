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

package org.yuanrong.m2s.runtime.api;

/**
 * The unified function context, it abstracts the runtime context of different function platforms.
 * It provides a unified interface for the runtime context of different function platforms.
 * <p>
 * You can use the getOrigin method to obtain the actual context object of FunctionGraph at runtime.
 * For example, on FunctionGraph, it is an object of {@link org.yuanrong.services.runtime.Context}.
 *
 * @since 2022/9/29
 */
public interface FunctionContext<T> {
    /**
     * Get origin context, this is the actual function context at runtime.
     *
     * @return origin context object
     */
    T getOrigin();

    /**
     * Get the user data by key.
     *
     * @param key key
     * @return user data
     */
    String getUserData(String key);

    /**
     * Get the logger for user to log out in standard output.
     *
     * @return logger
     */
    FunctionLogger getLogger();

    /**
     * Get the traceID
     *
     * @return traceID
     */
    String getTraceID();

    /**
     * Get the invokeID
     *
     * @return invokeID
     */
    String getInvokeID();

    /**
     * Get the request streamName
     *
     * @return request streamName
     */
    String getReqStreamName();

    /**
     * Get the response streamName
     *
     * @return response streamName
     */
    String getRespStreamName();

    /**
     * Get frontend response streamName
     *
     * @return response streamName
     */
    String getFrontendResponseStreamName();

    /**
     * Get the time distributed to the running of the function, when exceed the
     * specified time, the running of the function would be stopped by force
     *
     * @return running time in seconds
     */
    int getRunningTimeInSeconds();
}
