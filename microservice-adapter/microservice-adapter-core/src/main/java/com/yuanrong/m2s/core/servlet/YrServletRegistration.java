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

package com.yuanrong.m2s.core.servlet;

import lombok.Getter;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import javax.servlet.MultipartConfigElement;
import javax.servlet.Servlet;
import javax.servlet.ServletConfig;
import javax.servlet.ServletContext;
import javax.servlet.ServletRegistration;
import javax.servlet.ServletSecurityElement;

/**
 * YuanRong ServletRegistration
 *
 * @since 2021/12/21
 */
public class YrServletRegistration extends AbstractRegistration
    implements ServletRegistration.Dynamic, Comparable<YrServletRegistration> {
    private final String servletName;

    @Getter
    private Servlet servlet;

    private final YrServletContext ctx;

    @Getter
    private int loadOnStartup = -1;

    private String runAsRole;

    private final Map<String, YrServletRegistration> servletPathMappings = new HashMap<>();

    @Getter
    private boolean isSupportAsync = false;

    @Getter
    private MultipartConfigElement multipartConfigElement;

    public YrServletRegistration(String name, Servlet servlet, YrServletContext context) {
        this.servletName = name;
        this.servlet = servlet;
        this.ctx = context;
    }

    @Override
    public int compareTo(YrServletRegistration servletRegistration) {
        return Integer.compare(loadOnStartup, servletRegistration.getLoadOnStartup());
    }

    @Override
    public void setLoadOnStartup(int loadOnStartup) {
        this.loadOnStartup = loadOnStartup;
    }

    @Override
    public Set<String> setServletSecurity(ServletSecurityElement servletSecurityElement) {
        return null;
    }

    @Override
    public void setMultipartConfig(MultipartConfigElement multipartConfigElement) {
        this.multipartConfigElement = multipartConfigElement;
    }

    @Override
    public void setAsyncSupported(boolean isAsyncSupported) {
        this.isSupportAsync = isAsyncSupported;
    }

    @Override
    public Set<String> addMapping(String... urlPatterns) {
        return Arrays.stream(urlPatterns).filter(p -> {
            if (servletPathMappings.containsKey(p)) {
                return true;
            }
            servletPathMappings.put(p, this);
            return false;
        }).collect(Collectors.toSet());
    }

    @Override
    public Collection<String> getMappings() {
        return servletPathMappings.keySet();
    }

    @Override
    public String getRunAsRole() {
        return runAsRole;
    }

    @Override
    public void setRunAsRole(String runAsRole) {
        this.runAsRole = runAsRole;
    }

    @Override
    public String getName() {
        return servletName;
    }

    @Override
    public String getClassName() {
        return servlet.getClass().getName();
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof YrServletRegistration)) {
            return false;
        }
        YrServletRegistration other = ((YrServletRegistration) obj);
        return other.getName().equals(getName()) && other.getServlet() == getServlet();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder().append(this.getName()).append(this.getServlet()).toHashCode();
    }

    /**
     * Get servlet path that related to the specified request.
     * <p>This method will return an empty string ("") if the servlet used to process
     * this request was matched using the "/*" pattern.
     *
     * @param request {@linkplain YrHttpServletRequest request}.
     *
     * @return {@linkplain String servlet path}.
     */
    public String getServletPath(YrHttpServletRequest request) {
        return this.getMappings().stream().map(this::removeEndWildChars).filter(url -> {
            String path = request.getYrHttpRequest().getPath();
            int urlLength = url.length();
            return StringUtils.startsWith(path, url) && path.length() > urlLength && path.charAt(urlLength) == '/';
        }).max(Comparator.naturalOrder()).orElse("");
    }

    private String removeEndWildChars(String url) {
        char[] sourceChars = url.toCharArray();
        int index = sourceChars.length - 1;
        while (index >= 0) {
            if (sourceChars[index] == '*' || sourceChars[index] == '/') {
                index--;
                continue;
            }
            break;
        }
        char[] chars = new char[index + 1];
        System.arraycopy(sourceChars, 0, chars, 0, index + 1);
        return new String(chars);
    }

    /**
     * Get Servlet config
     *
     * @return ServletConfig object
     */
    ServletConfig getServletConfig() {
        return new YrServletConfig();
    }

    private class YrServletConfig implements ServletConfig {
        @Override
        public String getServletName() {
            return servletName;
        }

        @Override
        public ServletContext getServletContext() {
            return ctx;
        }

        @Override
        public String getInitParameter(String name) {
            return initParameters.get(name);
        }

        @Override
        public Enumeration<String> getInitParameterNames() {
            return Collections.enumeration(initParameters.keySet());
        }
    }
}
