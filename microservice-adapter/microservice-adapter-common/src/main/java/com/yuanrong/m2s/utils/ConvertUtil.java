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

package com.yuanrong.m2s.utils;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.ToNumberPolicy;
import com.google.gson.reflect.TypeToken;

import org.apache.commons.lang3.StringUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * Type conversion tool.
 *
 * @since 2023/5/17
 */
public class ConvertUtil {
    /**
     * Gson instance.
     */
    public static final Gson GSON = new GsonBuilder().setObjectToNumberStrategy(ToNumberPolicy.LAZILY_PARSED_NUMBER)
        .disableHtmlEscaping()
        .setPrettyPrinting()
        .create();

    /**
     * Convert a map json {@link String} to a {@link Map}.
     *
     * @param str {@linkplain String source string}.
     * @return {@link Map}. Key and value are {@link String}。
     */
    public static Map<String, String> stringToMap(String str) {
        if (StringUtils.isEmpty(str)) {
            return new HashMap<>();
        }
        return GSON.fromJson(str, new TypeToken<Map<String, String>>() {}.getType());
    }

    /**
     * Parse {@link String} to {@code long}.
     * <p>Return <b>the given default value</b> when an exception occurs.
     *
     * @param str {@linkplain String source string}.
     * @param defaultValue {@code long} default value.
     * @return {@code long}.
     */
    public static long parseLongWoExp(String str, long defaultValue) {
        if (str == null || str.length() == 0) {
            return defaultValue;
        }
        try {
            return Long.parseLong(str);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /**
     * Parse {@link String} to {@code int}.
     * <p>Return <b>0</b> when an exception occurs.
     *
     * @param str {@linkplain String source string}.
     * @param defaultValue {@code int} default value.
     * @return {@code int}.
     */
    public static int parseIntWoExp(String str, int defaultValue) {
        if (str == null || str.length() == 0) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(str);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}