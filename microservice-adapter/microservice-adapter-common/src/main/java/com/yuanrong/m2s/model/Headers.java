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

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.TreeMap;

/**
 * The request or response header
 *
 * @since 2021-12-20
 */
public class Headers extends TreeMap<String, List<String>> {
    private static final long serialVersionUID = 6481039865077381141L;

    public Headers() {
        super(String.CASE_INSENSITIVE_ORDER);
    }

    /**
     * Add single key and value to header
     *
     * @param key key
     * @param value value
     */
    public void add(String key, String value) {
        findKey(key).add(value);
    }

    /**
     * Add single key and multiple value to header
     *
     * @param key key
     * @param newValues value
     */
    public void addAll(String key, Collection<String> newValues) {
        findKey(key).addAll(newValues);
    }

    /**
     * Get the first value by key
     *
     * @param key key
     * @return value
     */
    public String getFirst(String key) {
        List<String> values = this.get(key);
        if (values == null || values.isEmpty()) {
            return null;
        }
        return values.get(0);
    }

    private List<String> findKey(String key) {
        return this.computeIfAbsent(key, k -> new ArrayList<>());
    }

    /**
     * Add single key and value to header, if values exist, will be cleared first.
     *
     * @param key key
     * @param value value
     */
    public void putSingle(String key, String value) {
        List<String> values = findKey(key);
        values.clear();
        values.add(value);
    }
}
