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

package org.yuanrong.m2s.springboot2.servlet;

import org.yuanrong.m2s.core.handler.HandlersChain;
import org.yuanrong.m2s.core.servlet.YrWebContext;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.context.ApplicationContext;

import java.util.Map;

/**
 * This is an object that holds all {@linkplain YrWebContext web contexts} and
 * do some initialization operations on application startup.
 *
 * @since 2023/1/30
 */
public class YrContextHolder {
    /**
     * Root {@link YrWebContext}, others are children {@link YrWebContext}.
     */
    private YrWebContext rootYrWebContext;

    /**
     * This map contains all {@link YrWebContext}.
     * <p>Key is {@linkplain String application id}. Value is {@link YrWebContext}.
     */
    private final Map<String, YrWebContext> yrWebContextMap;

    private HandlersChain handlersChain;

    /**
     * Context path of the application.
     * It is different with {@linkplain javax.servlet.ServletContext servlet context's} path.
     */
    private String contextPath = "";

    private ApplicationContext applicationContext;

    public YrContextHolder(YrWebContext rootYrWebContext, Map<String, YrWebContext> yrWebContextMap) {
        this.rootYrWebContext = rootYrWebContext;
        this.yrWebContextMap = yrWebContextMap;
    }

    /**
     * Initialize all servlets that loaded on startup.
     *
     */
    public void initServlets() {
        for (YrWebContext yrWebContext : this.yrWebContextMap.values()) {
            yrWebContext.initServlets();
        }
    }

    /**
     * Return an instance, which may be shared or independent, of the specified bean.
     *
     * @param name {@linkplain String bean name}.
     * @return {@linkplain Object an instance of the bean}.
     */
    public Object getBean(String name) {
        return this.applicationContext.getBean(name);
    }

    /**
     * Get root {@link YrWebContext}.
     *
     * @return {@linkplain YrWebContext Root web context}.
     */
    public YrWebContext getRootYrWebContext() {
        return this.rootYrWebContext;
    }

    /**
     * Set root {@link YrWebContext}.
     *
     * @param rootYrWebContext {@linkplain YrWebContext Root web context}.
     */
    public void setRootYrWebContext(YrWebContext rootYrWebContext) {
        this.rootYrWebContext = rootYrWebContext;
    }

    /**
     * Get map that contains all {@link YrWebContext}.
     *
     * @return {@link Map}{@code <}{@link String}{@code ,}{@link YrWebContext}{@code >}.
     * {@linkplain String key} is application id,
     * {@linkplain YrWebContext value} is web application context encapsulation object.
     */
    public Map<String, YrWebContext> getYrWebContextMap() {
        return this.yrWebContextMap;
    }

    /**
     * Get application context path.
     *
     * @return {@linkplain String application context path}.
     */
    public String getContextPath() {
        return this.contextPath;
    }

    /**
     * Set application context path.
     *
     * @param contextPath {@linkplain String application context path}.
     */
    public void setContextPath(String contextPath) {
        this.contextPath = contextPath;
    }

    /**
     * Get {@link #handlersChain}.
     *
     * @return {@link HandlersChain}.
     */
    public HandlersChain getHandlersChain() {
        return this.handlersChain;
    }

    /**
     * Set {@link #handlersChain}.
     *
     * @param handlersChain {@link HandlersChain}.
     */
    public void setHandlersChain(HandlersChain handlersChain) {
        this.handlersChain = handlersChain;
    }

    /**
     * Get web application context.
     *
     * @return {@link ApplicationContext}.
     */
    public ApplicationContext getApplicationContext() {
        return this.applicationContext;
    }

    /**
     * Set web application context.
     *
     * @param applicationContext {@link ApplicationContext}.
     */
    public void setApplicationContext(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}