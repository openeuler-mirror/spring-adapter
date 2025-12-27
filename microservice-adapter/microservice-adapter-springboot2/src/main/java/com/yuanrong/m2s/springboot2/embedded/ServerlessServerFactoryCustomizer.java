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

package com.yuanrong.m2s.springboot2.embedded;

import com.yuanrong.m2s.springboot2.handler.SpringBootHandler;

import org.springframework.boot.autoconfigure.web.ServerProperties;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;

/**
 * Customization for ServerlessServerFactory
 *
 * @since 2022/5/20
 */
public class ServerlessServerFactoryCustomizer
    implements WebServerFactoryCustomizer<ServerlessServletEmbeddedServerFactory> {
    private static final String REQUEST_PATH_SEPARATOR = "/";

    private final ServerProperties serverProperties;

    public ServerlessServerFactoryCustomizer(ServerProperties serverProperties) {
        this.serverProperties = serverProperties;
    }

    @Override
    public void customize(ServerlessServletEmbeddedServerFactory factory) {
        String contextPath = serverProperties.getServlet().getContextPath();
        // Nothing to do when contextPath is null or empty
        if (contextPath == null || contextPath.isEmpty()) {
            return;
        }
        // Keep the same rule as spring boot,
        // see details: org.springframework.boot.web.servlet.server.AbstractServletWebServerFactory
        if (!contextPath.startsWith(REQUEST_PATH_SEPARATOR) || contextPath.endsWith(REQUEST_PATH_SEPARATOR)) {
            throw new IllegalArgumentException(
                "ContextPath must start with '" + REQUEST_PATH_SEPARATOR + "' and not end with '"
                    + REQUEST_PATH_SEPARATOR + "', but was:" + contextPath);
        }
        // Set application context path.
        factory.setContextPath(contextPath);
        SpringBootHandler.getInstance().getYrContextHolder().setContextPath(contextPath);
    }
}
