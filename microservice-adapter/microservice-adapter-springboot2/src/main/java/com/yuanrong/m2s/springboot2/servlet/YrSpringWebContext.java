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

package com.yuanrong.m2s.springboot2.servlet;

import com.yuanrong.m2s.core.servlet.YrWebContext;

import org.springframework.core.env.ConfigurableEnvironment;

/**
 * Web context based on spring boot.
 *
 * @since 2023/7/14
 */
public class YrSpringWebContext extends YrWebContext {
    private final ConfigurableEnvironment environment;

    /**
     * Construct.
     *
     * @param environment {@link ConfigurableEnvironment}.
     */
    public YrSpringWebContext(ConfigurableEnvironment environment) {
        this.environment = environment;
    }

    @Override
    public String getProperty(String key, String defaultValue) {
        return this.environment.getProperty(key, defaultValue);
    }
}