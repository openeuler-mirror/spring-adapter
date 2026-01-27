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

package org.yuanrong.m2s.springboot2;

import java.lang.reflect.Method;

/**
 * The ServiceMethodLookup defines the interfaces for looking up services and methods.
 *
 * @since 2023/2/3
 */
public interface ServiceMethodLookup {
    /**
     * Looking up a service by service name.
     *
     * @param serviceName service name
     * @return the target service, or null if not found
     */
    Object lookupService(String serviceName);

    /**
     * Looking up a service by service name and method name.
     *
     * @param serviceName service name
     * @param methodName method name
     * @return the target method, or null if not found
     */
    Method lookupMethod(String serviceName, String methodName);

    /**
     * Looking up method args.
     *
     * @param method target method
     * @param jsonStringArray JSON string array
     * @return the target method's Invoking parameters
     */
    Object[] lookupMethodArgs(Method method, String[] jsonStringArray);
}
