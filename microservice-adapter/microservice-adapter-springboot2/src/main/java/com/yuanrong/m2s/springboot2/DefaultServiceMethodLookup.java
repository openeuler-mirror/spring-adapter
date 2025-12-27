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

package com.yuanrong.m2s.springboot2;

import com.yuanrong.m2s.annotation.FunctionHandler;
import com.yuanrong.m2s.annotation.FunctionService;
import com.yuanrong.m2s.core.exception.ConflictingFunctionDefinitionException;
import com.yuanrong.m2s.utils.SecurityUtils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.stereotype.Component;
import org.springframework.util.ClassUtils;
import org.springframework.util.ReflectionUtils;

import java.beans.Introspector;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * The default implement of ServiceMethodLookup.
 *
 * @since 2023/2/3
 */
@Component
public class DefaultServiceMethodLookup implements ServiceMethodLookup, ApplicationListener<ContextRefreshedEvent> {
    private static final Logger LOGGER = LoggerFactory.getLogger(DefaultServiceMethodLookup.class);

    private static final String SEPARATOR = ".";

    private final Map<String, Method> methodMap = new HashMap<>();

    private final Map<String, Object> beanMap = new HashMap<>();

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public Object lookupService(String serviceName) {
        return beanMap.get(serviceName);
    }

    @Override
    public Method lookupMethod(String serviceName, String methodName) {
        String key = getKey(serviceName, methodName);
        return methodMap.get(key);
    }

    @Override
    public Object[] lookupMethodArgs(Method method, String[] jsonStringArray) {
        Class<?>[] parameterTypes = method.getParameterTypes();
        if (parameterTypes.length == 0) {
            return new Object[0];
        }
        int argSize = (jsonStringArray == null) ? 0 : jsonStringArray.length;
        if (argSize != parameterTypes.length) {
            throw new IllegalArgumentException(
                "The length of the parameter is incorrect, expected length is " + parameterTypes.length + " but "
                    + argSize);
        }
        ObjectMapper mapper = this.objectMapper;
        Object[] targetParameters = new Object[parameterTypes.length];
        try {
            for (int i = 0; i < parameterTypes.length; i++) {
                targetParameters[i] = mapper.readValue(jsonStringArray[i], parameterTypes[i]);
            }
            return targetParameters;
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException(
                "An exception occurred when converting method parameter by given input: " + e.getMessage(), e);
        }
    }

    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        ApplicationContext context = event.getApplicationContext();
        LOGGER.info("Start to register function services and handlers, context id: {}, context display name: {}",
            SecurityUtils.replaceCrlf(context.getId()), SecurityUtils.replaceCrlf(context.getDisplayName()));

        Collection<Object> beans = context.getBeansWithAnnotation(FunctionService.class).values();
        for (Object bean : beans) {
            Class<?> beanClass = AopUtils.getTargetClass(bean);
            FunctionService service = beanClass.getDeclaredAnnotation(FunctionService.class);
            if (service == null) {
                continue;
            }
            String shortClassName = ClassUtils.getShortName(beanClass.getName());
            String serviceName = getOrDefault(service.value(), Introspector.decapitalize(shortClassName));
            ReflectionUtils.doWithMethods(beanClass, method -> {
                FunctionHandler handler = method.getDeclaredAnnotation(FunctionHandler.class);
                if (handler != null) {
                    String methodName = getOrDefault(handler.value(), method.getName());
                    registerFunctionService(serviceName, bean);
                    registerFunctionMethod(serviceName, methodName, method);
                }
            });
        }
        LOGGER.info("End to register function services and handlers");
    }

    private void registerFunctionMethod(String serviceName, String methodName, Method method) {
        String serviceNameToUse = SecurityUtils.removeCrlf(serviceName);
        String methodNameToUse = SecurityUtils.removeCrlf(methodName);
        String key = getKey(serviceNameToUse, methodNameToUse);
        Method existMethod = methodMap.get(key);
        if (existMethod == null) {
            methodMap.put(key, method);
            LOGGER.info("Success to register function handler: {}.{}", serviceNameToUse, methodNameToUse);
        } else if (!existMethod.equals(method)) {
            throw new ConflictingFunctionDefinitionException(
                String.format(Locale.ROOT, "The defined FunctionHandler name '%s' conflicts between '%s' and '%s'",
                    methodNameToUse, existMethod, method));
        } else {
            // Already exists, do nothing
        }
    }

    private void registerFunctionService(String serviceName, Object bean) {
        String serviceNameToUse = SecurityUtils.removeCrlf(serviceName);
        Object existBean = beanMap.get(serviceNameToUse);
        if (existBean == null) {
            beanMap.put(serviceNameToUse, bean);
            LOGGER.info("Success to register function service: {}", serviceNameToUse);
        } else if (!existBean.equals(bean)) {
            throw new ConflictingFunctionDefinitionException(
                String.format(Locale.ROOT, "The defined FunctionService name '%s' conflicts between '%s' and '%s'",
                    serviceNameToUse, AopUtils.getTargetClass(existBean).getName(),
                    AopUtils.getTargetClass(bean).getName()));
        } else {
            // Already exists, do nothing
        }
    }

    private String getOrDefault(String value, String defaultName) {
        return value == null || "".equals(value) ? defaultName : value;
    }

    private static String getKey(String serviceName, String methodName) {
        return serviceName + SEPARATOR + methodName;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}
