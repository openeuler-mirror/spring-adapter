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

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.core.io.ResourceLoader;

import java.util.ServiceLoader;
import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * ServerlessSpringApplicationBuilder
 *
 * @since 2023/3/31
 */
public class ServerlessSpringApplicationBuilder extends SpringApplicationBuilder {
    private static final Logger LOGGER = LoggerFactory.getLogger(ServerlessSpringApplicationBuilder.class);

    public ServerlessSpringApplicationBuilder(Class<?>... sources) {
        super(sources);
    }

    @Override
    protected SpringApplication createSpringApplication(Class<?>... sources) {
        ServiceLoader<SpringApplicationFactory> factories = ServiceLoader.load(SpringApplicationFactory.class);
        for (SpringApplicationFactory factory : factories) {
            Function<Class<?>[], SpringApplication> function = factory::getInstance;
            LOGGER.info("Build application by: {}", factory.getClass().getName());
            return function.apply(sources);
        }
        LOGGER.info("Build default application");
        return new SpringApplication(sources);
    }

    @Override
    protected SpringApplication createSpringApplication(ResourceLoader resourceLoader, Class<?>... sources) {
        ServiceLoader<SpringApplicationFactory> factories = ServiceLoader.load(SpringApplicationFactory.class);
        for (SpringApplicationFactory factory : factories) {
            BiFunction<ResourceLoader, Class<?>[], SpringApplication> function = factory::getInstance;
            LOGGER.info("Build application by: {}", factory.getClass().getName());
            return function.apply(resourceLoader, sources);
        }
        LOGGER.info("Build default application");
        return new SpringApplication(resourceLoader, sources);
    }
}
