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

package org.yuanrong.m2s.springboot2.spring;

import org.springframework.boot.SpringApplication;
import org.springframework.core.io.ResourceLoader;

/**
 * SpringApplicationFactory is used to create the SpringApplication.
 *
 * @since 2023/3/31
 */
public interface SpringApplicationFactory {
    /**
     * Get SpringApplication instance.
     *
     * @param sources Class<?>[]
     * @return SpringApplication instance
     * @deprecated since spring-boot 2.6.0 for removal in 2.8.0 in favor of
     * {@link #getInstance(ResourceLoader, Class[])}
     */
    @Deprecated
    SpringApplication getInstance(Class<?>[] sources);

    /**
     * Get SpringApplication instance.
     *
     * @param resourceLoader ResourceLoader
     * @param sources Class<?>[]
     * @return SpringApplication instance
     * @since spring-boot 2.6.0
     */
    SpringApplication getInstance(ResourceLoader resourceLoader, Class<?>[] sources);
}
