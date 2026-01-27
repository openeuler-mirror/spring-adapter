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

package org.yuanrong.m2s.core.util;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.builder.ToStringBuilder;

/**
 * Encapsulation of an object with a name.<br/>
 * This class has implemented the default comparison method.<br/>
 * {@link #name} can be a tag, identifier or comparison symbol.<br/>
 * {@link #object} is a generic type.
 *
 * @since 2022/12/26
 */
public class PairElement<T> implements Comparable<PairElement<T>> {
    private String name;

    private T object;

    public PairElement(String name, T object) {
        this.name = name;
        this.object = object;
    }

    /**
     * Get name.
     *
     * @return {@link #name}.
     */
    public String getName() {
        return name;
    }

    /**
     * Set name.
     *
     * @param name {@linkplain String name}.
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Get object.
     *
     * @return {@link #object}.
     */
    public T getObject() {
        return object;
    }

    /**
     * Set object.
     *
     * @param object {@code T}.
     */
    public void setObject(T object) {
        this.object = object;
    }

    @Override
    public int compareTo(PairElement<T> element) {
        return this.getName().compareTo(element.getName());
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof PairElement) {
            return StringUtils.equals(this.getName(), ((PairElement<?>) obj).getName());
        }
        return false;
    }

    @Override
    public int hashCode() {
        return this.getName().hashCode();
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}