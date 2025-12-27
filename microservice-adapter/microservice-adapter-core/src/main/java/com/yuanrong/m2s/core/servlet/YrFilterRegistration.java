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
import org.apache.logging.log4j.util.Strings;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.servlet.DispatcherType;
import javax.servlet.Filter;
import javax.servlet.FilterRegistration;
import javax.servlet.annotation.WebFilter;
import javax.servlet.annotation.WebInitParam;

/**
 * Further configured of filter
 *
 * @since 2025-08-11
 */
public class YrFilterRegistration extends AbstractRegistration implements FilterRegistration.Dynamic {
    private static final String PATH_PART_SEPARATOR = "/";

    @Getter
    private Set<DispatcherType> dispatcherTypes = new HashSet<>();

    @Getter
    private List<String> urlPatternList = new ArrayList<>();

    // only DispatcherServlet exist
    private List<String> servletNameList = new ArrayList<>();

    @Getter
    private boolean asyncSupported = false;

    private String filterName;

    private String className;

    public YrFilterRegistration(String filterName, Filter filter) {
        this.className = filter.getClass().getName();
        this.filterName = filterName;
    }

    void constructRegistrationWithAnnotation(String filterName, Filter filter) {
        WebFilter regAnnotation = filter.getClass().getAnnotation(WebFilter.class);
        for (WebInitParam param : regAnnotation.initParams()) {
            this.initParameters.put(param.name(), param.value());
        }
        this.filterName = StringUtils.isBlank(regAnnotation.filterName()) ? filterName : regAnnotation.filterName();
        EnumSet<DispatcherType> dispatchers = EnumSet.copyOf(Arrays.asList(regAnnotation.dispatcherTypes()));
        this.dispatcherTypes.addAll(dispatchers);
        // value()和urlPatterns()方法都用于指定过滤器应用的URL模式，都需要添加
        if (regAnnotation.urlPatterns().length > 0) {
            addMappingForUrlPatterns(dispatchers, true, regAnnotation.urlPatterns());
        }
        if (regAnnotation.value().length > 0) {
            addMappingForUrlPatterns(dispatchers, true, regAnnotation.value());
        }
        if (regAnnotation.servletNames() != null) {
            addMappingForServletNames(dispatchers, true, regAnnotation.servletNames());
        }
        this.asyncSupported = regAnnotation.asyncSupported();
    }

    @Override
    public void addMappingForServletNames(EnumSet<DispatcherType> dispatcherTypeSet, boolean isMatchAfter,
        String... servletNames) {
        if (dispatcherTypeSet != null) {
            dispatcherTypes.addAll(dispatcherTypeSet);
        } else {
            dispatcherTypes.add(DispatcherType.REQUEST);
            dispatcherTypes.add(DispatcherType.ASYNC);
        }
        if (servletNames == null) {
            return;
        }
        List<String> newServletNames = new ArrayList<>();
        for (String servletName : servletNames) {
            if (!Strings.isBlank(servletName)) {
                newServletNames.add(servletName);
            }
        }
        if (isMatchAfter) {
            servletNameList.addAll(newServletNames);
        } else {
            newServletNames.addAll(servletNameList);
            servletNameList = newServletNames;
        }
    }

    @Override
    public Collection<String> getServletNameMappings() {
        return servletNameList;
    }

    @Override
    public void addMappingForUrlPatterns(EnumSet<DispatcherType> dispatcherTypeSet, boolean isMatchAfter,
        String... urlPatterns) {
        if (dispatcherTypeSet != null) {
            dispatcherTypes.addAll(dispatcherTypeSet);
        } else {
            dispatcherTypes.add(DispatcherType.REQUEST);
            dispatcherTypes.add(DispatcherType.ASYNC);
        }
        List<String> validPattern = new ArrayList<>();
        if (urlPatterns == null) {
            return;
        }
        for (String pattern : urlPatterns) {
            if (checkPatternValid(pattern)) {
                validPattern.add(pattern);
            }
        }
        if (isMatchAfter) {
            urlPatternList.addAll(validPattern);
        } else {
            List<String> newUrls = new ArrayList<>();
            newUrls.addAll(validPattern);
            newUrls.addAll(urlPatternList);
            urlPatternList = newUrls;
        }
    }

    private boolean checkPatternValid(String mapping) {
        String[] parts = mapping.split("/");
        // 找到第一个 * 的下标；若未找到则为 -1
        int wildcardIndex = -1;
        for (int i = 0; i < parts.length; i++) {
            if ("*".equals(parts[i].trim())) {
                wildcardIndex = i;
                break;          // 找到即可跳出循环
            }
        }
        // 若通配符存在，它必须是最后一个片段
        return wildcardIndex == -1 || wildcardIndex == parts.length - 1;
    }

    @Override
    public Collection<String> getUrlPatternMappings() {
        return urlPatternList;
    }

    @Override
    public void setAsyncSupported(boolean isAsyncSupported) {
        this.asyncSupported = isAsyncSupported;
    }

    @Override
    public String getName() {
        return filterName;
    }

    @Override
    public String getClassName() {
        return className;
    }

    /**
     * Checks if the given dispatcher type is supported.
     *
     * @param dispatcherType The dispatcher type to check
     * @return true if the dispatcher type is supported, false otherwise
     */
    public boolean isSupportedDispatcherType(DispatcherType dispatcherType) {
        return dispatcherTypes.contains(dispatcherType);
    }

    boolean isMappedURL(String urlPattern, String targetURL) {
        // 大小写不敏感精确匹配
        if (urlPattern.equalsIgnoreCase(targetURL)) {
            return true;
        }
        // 统一去掉开头的 /
        String p = urlPattern.startsWith(PATH_PART_SEPARATOR) ? urlPattern.substring(1) : urlPattern;
        String t = targetURL.startsWith(PATH_PART_SEPARATOR) ? targetURL.substring(1) : targetURL;
        String[] pParts = p.split(PATH_PART_SEPARATOR);
        String[] tParts = t.split(PATH_PART_SEPARATOR);
        // 单段通配符 "*"
        if (pParts.length == 1 && "*".equals(pParts[0])) {
            return true;
        }
        // 逐段比对
        for (int i = 0; i < tParts.length; i++) {
            if (i >= pParts.length) {              // 映射比目标短
                return false;
            }
            String pm = pParts[i];
            if ("*".equals(pm)) {                  // 遇到通配符即成功
                return true;
            }
            if (!tParts[i].equals(pm)) {           // 精确不匹配
                return false;
            }
        }
        return true;                               // 完全匹配
    }
}
