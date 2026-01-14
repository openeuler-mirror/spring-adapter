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

package org.yuanrong.m2s.core.servlet;

import lombok.ToString;

import javax.servlet.http.HttpServletMapping;

/**
 * Application mapping.
 *
 * @since 2023/8/21
 */
@ToString
public class YrApplicationMapping {
    private final YrMappingData mappingData;

    private volatile HttpServletMapping mapping;

    public YrApplicationMapping(YrMappingData mappingData) {
        this.mappingData = mappingData;
    }

    /**
     * Get {@link HttpServletMapping}.
     *
     * @return {@link HttpServletMapping}.
     */
    public HttpServletMapping getHttpServletMapping() {
        if (this.mapping != null) {
            return this.mapping;
        }
        this.mapping = mappingData.createMapping();
        return this.mapping;
    }
}

