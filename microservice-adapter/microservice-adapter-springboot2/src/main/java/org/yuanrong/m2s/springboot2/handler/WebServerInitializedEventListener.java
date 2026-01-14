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

package org.yuanrong.m2s.springboot2.handler;

import org.yuanrong.m2s.core.State;
import org.yuanrong.m2s.core.servlet.FilterChainManager;
import org.yuanrong.m2s.core.servlet.YrServletContext;
import org.yuanrong.m2s.core.servlet.YrWebContext;
import org.yuanrong.m2s.springboot2.embedded.YrEmbeddedReactiveWebServer;
import org.yuanrong.m2s.springboot2.embedded.YrEmbeddedWebServer;
import org.yuanrong.m2s.utils.SecurityUtils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.web.context.WebServerApplicationContext;
import org.springframework.boot.web.context.WebServerInitializedEvent;
import org.springframework.boot.web.reactive.context.ReactiveWebServerApplicationContext;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;
import org.springframework.web.context.WebApplicationContext;

/**
 * This listener is to save web application context and related servlet contexts.
 *
 * @since 2022/12/21
 */
@Component
class WebServerInitializedEventListener implements ApplicationListener<WebServerInitializedEvent> {
    private static final Logger LOGGER = LoggerFactory.getLogger(WebServerInitializedEventListener.class);

    @Override
    public void onApplicationEvent(WebServerInitializedEvent event) {
        WebServerApplicationContext applicationContext = event.getApplicationContext();
        ApplicationContext parent = applicationContext.getParent();

        LOGGER.info("Handle event, applicationContext: [id: {}, name: {}, parent: {}], webServer is instance of: {}",
            SecurityUtils.replaceCrlf(applicationContext.getId()),
            SecurityUtils.replaceCrlf(applicationContext.getDisplayName()),
            parent == null ? "null" : SecurityUtils.replaceCrlf(parent.toString()),
            SecurityUtils.replaceCrlf(event.getWebServer().getClass().getName()));

        YrEmbeddedWebServer yrEmbeddedWebServer;
        if (applicationContext.getWebServer() instanceof YrEmbeddedWebServer) {
            yrEmbeddedWebServer = ((YrEmbeddedWebServer) applicationContext.getWebServer());
            addYrWebContext(applicationContext, yrEmbeddedWebServer);
        }
        if (applicationContext.getWebServer() instanceof YrEmbeddedReactiveWebServer) {
            YrEmbeddedReactiveWebServer yrEmbeddedReactiveWebServer
                = ((YrEmbeddedReactiveWebServer) applicationContext.getWebServer());
            addYrWebContext(applicationContext, yrEmbeddedReactiveWebServer);
        }
    }

    private static void addYrWebContext(WebServerApplicationContext applicationContext,
        YrEmbeddedWebServer yrEmbeddedWebServer) {
        if (applicationContext instanceof WebApplicationContext) {
            constructWebContextMap(yrEmbeddedWebServer.getServletContext(), applicationContext);
        } else {
            LOGGER.warn("applicationContext is not instance of WebApplicationContext, className: {}",
                applicationContext.getClass().getName());
        }
    }

    private static void addYrWebContext(WebServerApplicationContext applicationContext,
        YrEmbeddedReactiveWebServer yrEmbeddedReactiveWebServer) {
        if (applicationContext instanceof ReactiveWebServerApplicationContext) {
            constructWebContextMap(yrEmbeddedReactiveWebServer.getServletContext(), applicationContext);
        } else {
            LOGGER.warn("applicationContext is not instance of ReactiveWebServerApplicationContext, className: {}",
                applicationContext.getClass().getName());
        }
    }

    private static void constructWebContextMap(YrServletContext servletContext,
        WebServerApplicationContext applicationContext) {
        YrWebContext yrWebContext = new YrWebContext().setServletContext(servletContext)
            .setFilterChainManager(new FilterChainManager(servletContext));
        servletContext.setYrWebContext(yrWebContext);
        servletContext.state.set(State.READY);
        SpringBootHandler.getInstance()
            .getYrContextHolder()
            .getYrWebContextMap()
            .put(applicationContext.getId(), yrWebContext);
    }
}