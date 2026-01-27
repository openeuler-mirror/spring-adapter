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

package org.yuanrong.m2s.sdk.util;

import org.yuanrong.m2s.sdk.exception.SdkException;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Objects;

/**
 * JSON Utils
 *
 * @since 2022/11/16
 */
public class JSONUtils {
    private static ObjectMapper objectMapper;

    static {
        objectMapper = new ObjectMapper();
    }

    /**
     * Register the custom ObjectMapper.
     *
     * @param mapper the custom ObjectMapper
     */
    public static void registerObjectMapper(ObjectMapper mapper) {
        Objects.requireNonNull(mapper, "objectMapper can not be null");
        objectMapper = mapper;
    }

    /**
     * Cast object to JSON string.
     *
     * @param object object
     * @return JSON string
     */
    public static String toJson(Object object) {
        try {
            return objectMapper.writeValueAsString(object);
        } catch (JsonProcessingException e) {
            throw new SdkException("write json failed: " + e.getMessage(), e);
        }
    }

    /**
     * Cast JSON string to object.
     *
     * @param json JSON string
     * @param clazz target object type
     * @param <T> target object type
     * @return object
     */
    public static <T> T fromJson(String json, Class<T> clazz) {
        try {
            return objectMapper.readValue(json, clazz);
        } catch (JsonProcessingException e) {
            throw new SdkException("read json failed: " + e.getMessage(), e);
        }
    }
}
