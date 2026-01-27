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

package org.yuanrong.m2s.springboot2.embedded;

import org.yuanrong.m2s.core.State;
import org.yuanrong.m2s.core.servlet.YrServletContext;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.AutoConfigureOrder;
import org.springframework.boot.web.server.WebServer;
import org.springframework.boot.web.server.WebServerException;
import org.springframework.boot.web.server.WebServerFactory;
import org.springframework.boot.web.servlet.ServletContextInitializer;
import org.springframework.boot.web.servlet.server.AbstractServletWebServerFactory;
import org.springframework.boot.web.servlet.server.ServletWebServerFactory;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.core.Ordered;

import javax.servlet.ServletException;

/**
 * ServerlessServletEmbeddedServerFactory that can be used to create a CustomWebServer for serverless function.
 * Can be initialized using Spring's ServletContextInitializers.
 *
 * @since 2021/12/21
 */
@AutoConfigureOrder(Ordered.HIGHEST_PRECEDENCE)
@ComponentScan(basePackages = {"org.yuanrong.m2s.core"})
public class ServerlessServletEmbeddedServerFactory extends AbstractServletWebServerFactory
    implements ServletWebServerFactory, WebServerFactory {
    private static final Logger LOGGER = LoggerFactory.getLogger(ServerlessServletEmbeddedServerFactory.class);

    @Override
    public WebServer getWebServer(ServletContextInitializer... initializers) {
        LOGGER.info("Get new WebServer, the size of ServletContextInitializers is: {}", initializers.length);
        YrServletContext context = new YrServletContext();
        context.state.set(State.INITIALIZING);
        context.setContextPath(this.getContextPath());
        for (ServletContextInitializer initializer : initializers) {
            try {
                initializer.onStartup(context);
            } catch (ServletException e) {
                throw new WebServerException("Could not initialize servlet" + initializer, e);
            }
        }
        return new YrEmbeddedWebServer(context);
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}
