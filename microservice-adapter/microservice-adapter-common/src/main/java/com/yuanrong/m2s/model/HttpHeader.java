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

package com.yuanrong.m2s.model;

import lombok.Data;

import org.apache.commons.lang3.StringUtils;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Http header info
 *
 * @since 2025-09-01
 */
@Data
public class HttpHeader {
    private static final String HEADER_KEY_VALUE_SEPARATOR = "=";

    private String headerKey;          // 头部名称，例如 "Content-Type"

    private String headerValue;        // 当前已解析/修正后的值

    private String originalValue;      // 原始字符串值（可选保留）

    private float priority = 1.0f;           // 优先级（越大越优先）

    private final Map<String, String> attributes = new HashMap<>(); // 其他参数

    /**
     * Construct HttpHeader object
     *
     * @param headerValue value in http header
     * @param separator separator character of header value
     */
    public HttpHeader(String headerValue, String separator) {
        this.originalValue = headerValue;
        for (String qValue : headerValue.split(separator)) {
            qValue = qValue.trim();
            if (StringUtils.isBlank(qValue)) {
                continue;
            }
            String key = null;
            String val;
            int eq = qValue.indexOf('=');
            if (eq <= 0) {
                // 没有=作为分隔或者=value形式，说明只有value
                val = qValue;
            } else {
                // 只看第一个=，后续的忽略为value
                key = qValue.substring(0, eq).trim();
                val = qValue.substring(eq + 1).trim();
                if (StringUtils.isBlank(val)) {
                    val = null;
                }
                if (HEADER_KEY_VALUE_SEPARATOR.equals(val)) {
                    val = "";
                }
            }
            if (this.headerValue != null) {
                // 已经设置过，追加即可
                if ("q".equalsIgnoreCase(key)) {
                    this.priority = parseQ(val);
                } else {
                    this.attributes.put(key, val);
                }
            } else {
                this.headerKey = key;
                this.headerValue = val;
            }
        }
    }

    /**
     * Get the attribute value associated with the specified key.
     *
     * @param key The key of the attribute to retrieve
     * @return The attribute value associated with the specified key,
     * or null if the key does not exist
     */
    public String getAttribute(String key) {
        return attributes.get(key);
    }

    /**
     * Get an unmodifiable view of the attribute map.
     *
     * @return Returns an unmodifiable attribute map of type Map<String, String>.
     */
    public Map<String, String> getAttributes() {
        return Collections.unmodifiableMap(attributes);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof HttpHeader)) {
            return false;
        }
        HttpHeader that = (HttpHeader) o;
        return priority == that.priority && Objects.equals(headerKey, that.headerKey) && Objects.equals(headerValue,
            that.headerValue) && Objects.equals(originalValue, that.originalValue) && Objects.equals(attributes,
            that.attributes);
    }

    @Override
    public int hashCode() {
        return Objects.hash(headerKey, headerValue, originalValue, priority, attributes);
    }

    @Override
    public String toString() {
        return "HeaderValue{" + "headerKey='" + headerKey + '\'' + ", headerValue='" + headerValue + '\''
            + ", originalValue='" + originalValue + '\'' + ", priority=" + priority + ", attributes=" + attributes
            + '}';
    }

    private float parseQ(String qStr) {
        try {
            float q = Float.parseFloat(qStr);
            return Math.max(0f, Math.min(1f, q));   // RFC 要求 0-1
        } catch (NumberFormatException ex) {
            return 1.0f;
        }
    }
}
