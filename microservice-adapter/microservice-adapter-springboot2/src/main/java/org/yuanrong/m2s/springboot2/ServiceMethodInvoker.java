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

import org.yuanrong.m2s.exception.FunctionRuntimeException;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Locale;

/**
 * ServiceMethodInvoker
 *
 * @since 2022/10/20
 */
@Component
public class ServiceMethodInvoker {
    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ServiceMethodLookup serviceMethodLookup;

    /**
     * Invoke the target method and return the JSON character string of the actual return value object of the method.
     *
     * @param serviceName the name of target service
     * @param methodName the name of target method
     * @param args the arguments of target method
     * @return the JSON character string of the actual return value object of the method
     */
    public String invokeForJson(String serviceName, String methodName, String[] args) {
        Object object = this.invokeForObject(serviceName, methodName, args);
        try {
            return this.objectMapper.writeValueAsString(object);
        } catch (JsonProcessingException e) {
            throw new FunctionRuntimeException(
                "An exception occurred when converting the return value of the method to JSON: " + e.getMessage(), e);
        }
    }

    /**
     * Invoke the target method and return the actual return value object of the method.
     *
     * @param serviceName the name of target service
     * @param methodName the name of target method
     * @param args the arguments of target method
     * @return the actual return value object of the method
     */
    public Object invokeForObject(String serviceName, String methodName, String[] args) {
        Object bean = getTargetService(serviceName);
        Method method = getTargetMethod(serviceName, methodName);
        Object[] targetParameters = buildParameters(method, args);
        try {
            return method.invoke(bean, targetParameters);
        } catch (InvocationTargetException e) {
            throw new FunctionRuntimeException(
                String.format(Locale.ROOT, "An exception occurred when invoking the method '%s' of service '%s': %s",
                    methodName, serviceName, e.getTargetException().toString()), e);
        } catch (IllegalAccessException e) {
            throw new FunctionRuntimeException(
                String.format(Locale.ROOT, "Can not access the method '%s' of service '%s': %s", methodName,
                    serviceName, e.getMessage()), e);
        }
    }

    private Object getTargetService(String serviceName) {
        Object bean = serviceMethodLookup.lookupService(serviceName);
        if (bean == null) {
            throw new IllegalArgumentException(
                "Failed to find the target service based on service '" + serviceName + "'");
        }
        return bean;
    }

    private Method getTargetMethod(String serviceName, String methodName) {
        Method method = serviceMethodLookup.lookupMethod(serviceName, methodName);
        if (method == null) {
            throw new IllegalArgumentException(
                "Failed to find the target method based on service '" + serviceName + "' and method '" + methodName
                    + "'");
        }
        return method;
    }

    private Object[] buildParameters(Method method, String[] args) {
        return serviceMethodLookup.lookupMethodArgs(method, args);
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}
