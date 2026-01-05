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

package com.yuanrong.m2s.springboot2.handler.mqs;

import com.yuanrong.m2s.core.util.Constants;
import com.yuanrong.m2s.model.mqs.ConsumeStatus;
import com.yuanrong.m2s.model.mqs.Message;
import com.yuanrong.m2s.springboot2.servlet.YrContextHolder;
import com.yuanrong.m2s.utils.ConvertUtil;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/**
 * Mqs Handler.
 *
 * @since 2023/5/17
 */
public class MqsHandler {
    /**
     * Handle message.
     *
     * @param msg {@link Message}.
     * @param yrContextHolder {@link YrContextHolder}.
     * @return {@linkplain ConsumeStatus consume status}.
     * @throws Exception {@link Exception}.
     */
    public ConsumeStatus handle(Message msg, YrContextHolder yrContextHolder) throws Exception {
        Object consumer = getConsumer(yrContextHolder);
        Method consume = getMethod(consumer);
        Object response = consume.invoke(consumer,
            ConvertUtil.GSON.fromJson(ConvertUtil.GSON.toJson(msg), consume.getParameterTypes()[0]));
        return ConvertUtil.GSON.fromJson(ConvertUtil.GSON.toJson(response), ConsumeStatus.class);
    }

    private static Method getMethod(Object consumer) {
        Method[] methods = consumer.getClass().getMethods();
        Method consume = null;
        for (Method method : methods) {
            if ("consume".equals(method.getName())) {
                consume = method;
                break;
            }
        }
        if (consume == null || consume.getParameterCount() != 1) {
            throw new IllegalArgumentException("Consumer object doesn't have a standard consume method.");
        }
        return consume;
    }

    private Object getConsumer(YrContextHolder yrContextHolder) throws Exception {
        String className = System.getProperty(Constants.X_YR_MQS_CONSUMER_CLASS_NAME);
        if (className != null) {
            return getConsumerByClassName(className);
        }

        String beanName = System.getProperty(Constants.X_YR_MQS_CONSUMER_BEAN_NAME);
        if (beanName != null) {
            return yrContextHolder.getBean(beanName);
        }

        throw new IllegalArgumentException("Get consumer object failed, please check your configuration.");
    }

    private static Object getConsumerByClassName(String className) throws Exception {
        Constructor<?>[] constructors = Class.forName(className).getConstructors();
        Constructor<?> targetConstructor = null;
        for (Constructor<?> constructor : constructors) {
            // Only supports no-argument constructor.
            if (constructor.getParameterCount() == 0) {
                targetConstructor = constructor;
            }
        }
        if (targetConstructor == null) {
            throw new IllegalArgumentException(
                "The fully qualified class name form only supports no-argument construction scenarios.");
        }
        return targetConstructor.newInstance();
    }
}