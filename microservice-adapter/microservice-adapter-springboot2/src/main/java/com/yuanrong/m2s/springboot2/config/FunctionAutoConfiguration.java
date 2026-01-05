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

package com.yuanrong.m2s.springboot2.config;

import com.yuanrong.m2s.springboot2.embedded.ServerlessServerFactoryCustomizer;

import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.autoconfigure.web.ServerProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * YuanRong function adapter auto configuration
 *
 * @since 2022/5/20
 */
@Configuration
@ConditionalOnWebApplication
@ComponentScan(basePackages = {"com.yuanrong.m2s.springboot2"})
@EnableConfigurationProperties(ServerProperties.class)
public class FunctionAutoConfiguration {
    /**
     * ServerlessServerFactoryCustomizer initialization
     *
     * @param serverProperties config properties
     * @return ServerlessServerFactoryCustomizer
     */
    @Bean
    public ServerlessServerFactoryCustomizer serverlessServerFactoryCustomizer(ServerProperties serverProperties) {
        return new ServerlessServerFactoryCustomizer(serverProperties);
    }
}
