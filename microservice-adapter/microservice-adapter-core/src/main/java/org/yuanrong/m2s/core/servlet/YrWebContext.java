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

import org.yuanrong.m2s.exception.FunctionRuntimeException;
import org.yuanrong.m2s.utils.SecurityUtils;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.servlet.ServletException;

/**
 * All request processions are based on the {@link YrWebContext}.
 *
 * @since 2023/1/30
 */
public class YrWebContext {
    private static final Logger LOGGER = LoggerFactory.getLogger(YrWebContext.class);

    private final Map<String, String> env = new HashMap<>();

    private FilterChainManager filterChainManager;

    private YrServletContext servletContext;

    private String contextPath;

    /**
     * Initialize all servlets that loaded on application startup.
     */
    public void initServlets() {
        List<YrServletRegistration> registrations = new ArrayList<>(
            this.servletContext.getServletRegistrations().values());
        registrations.sort(YrServletRegistration::compareTo);

        LOGGER.info("Found ServletRegistration size: {}", registrations.size());
        for (YrServletRegistration registration : registrations) {
            if (registration.getLoadOnStartup() == -1) {
                continue;
            }
            try {
                if (registration.getServlet() != null) {
                    registration.getServlet().init(registration.getServletConfig());
                }
            } catch (ServletException e) {
                String registrationName = registration.getName();
                LOGGER.error("Could not initialize servlet: {}", SecurityUtils.replaceCrlf(registrationName));
                throw new FunctionRuntimeException(
                    String.format(Locale.ROOT, "'%s' servlet initialize failed. Error message is: %s.",
                        registrationName, e.getMessage()), e);
            }
        }
    }

    /**
     * Get {@link FilterChainManager} that related to this {@link #servletContext}.
     *
     * @return {@link FilterChainManager}.
     */
    public FilterChainManagerFacade getFilterChainManager() {
        return this.filterChainManager;
    }

    /**
     * Set {@link FilterChainManager} that related to this {@link #servletContext}.
     *
     * @param filterChainManager {@link FilterChainManager}.
     * @return {@link YrWebContext}.
     */
    public YrWebContext setFilterChainManager(FilterChainManager filterChainManager) {
        this.filterChainManager = filterChainManager;
        return this;
    }

    /**
     * Get {@link YrServletContext}.
     *
     * @return {@link YrServletContext}.
     */
    public YrServletContext getServletContext() {
        return this.servletContext;
    }

    /**
     * Set {@link YrServletContext}.
     *
     * @param servletContext {@link YrServletContext}.
     * @return {@link YrWebContext}.
     */
    public YrWebContext setServletContext(YrServletContext servletContext) {
        this.servletContext = servletContext;
        return this;
    }

    /**
     * Return the property value associated with the given key, or
     * {@code defaultValue} if the key cannot be resolved.
     *
     * @param key the property name to resolve
     * @param defaultValue the default value to return if no value is found
     * @return {@linkplain String property}.
     */
    public String getProperty(String key, String defaultValue) {
        return this.env.getOrDefault(key, defaultValue);
    }

    /**
     * Get application environment map.
     *
     * @return {@linkplain Map environment}.
     */
    public Map<String, String> getEnv() {
        return this.env;
    }

    /**
     * Get application context path.
     *
     * @return {@linkplain String context path}.
     */
    public String getContextPath() {
        return this.contextPath;
    }

    /**
     * Set application context path.
     *
     * @param contextPath {@linkplain String context path}.
     */
    public void setContextPath(String contextPath) {
        this.contextPath = contextPath;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}