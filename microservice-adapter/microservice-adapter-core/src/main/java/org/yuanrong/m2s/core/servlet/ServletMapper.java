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

import org.yuanrong.m2s.core.util.MappingUtil;
import org.yuanrong.m2s.core.util.PairElement;
import org.yuanrong.m2s.model.YrHttpRequest;
import org.yuanrong.m2s.utils.SecurityUtils;

import lombok.Getter;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import javax.servlet.Servlet;

/**
 * Map the specified {@linkplain YrHttpRequest request} to its {@linkplain YrServletRegistration registration}
 * that holds the {@linkplain Servlet servlet}.
 *
 * @since 2022/12/26
 */
public class ServletMapper {
    private static final Logger LOGGER = LoggerFactory.getLogger(ServletMapper.class);

    @Getter
    private final Map<String, YrServletRegistration> servletRegistrations = new LinkedHashMap<>();

    void addMapping(String servletName, YrServletRegistration servletRegistration) {
        servletRegistrations.put(servletName, servletRegistration);
    }

    /**
     * Map the specified URI relative to the {@link Servlet}.
     *
     * @param request {@linkplain YrHttpRequest request}.
     * @return {@link Optional}{@code <}{@link Servlet}{@code >}, the result of the mapping operation.
     */
    public Optional<YrServletRegistration> map(YrHttpRequest request) {
        Collection<YrServletRegistration> registrations = this.servletRegistrations.values();
        boolean isFunctionRequest = request.isFunctionRequest();

        if (isFunctionRequest) {
            return Optional.empty();
        }
        Optional<YrServletRegistration> registration = findServletRegByPath(request.getPath(), registrations);
        if (registration.isPresent()) {
            LOGGER.debug("Found servlet {} for path: {}",
                SecurityUtils.replaceCrlf(registration.get().getServlet().toString()),
                SecurityUtils.replaceCrlf(request.getPath()));
            return registration;
        }
        LOGGER.warn("No servlet found for path: {}", SecurityUtils.replaceCrlf(request.getPath()));
        return Optional.empty();
    }

    private Optional<YrServletRegistration> findServletRegByPath(String path,
        Collection<YrServletRegistration> registrations) {
        PairElement<YrServletRegistration>[] servletRegs = getSortedRegs(registrations);

        int index = MappingUtil.find(servletRegs, path);
        // Due to some too short uri can not get the right index, result should check again.
        if (index != -1 && StringUtils.startsWith(path, StringUtils.removeEnd(servletRegs[index].getName(), "*"))) {
            return Optional.ofNullable(servletRegs[index].getObject());
        }

        LOGGER.info("Can not find servlet for path [{}] by exact search.", SecurityUtils.replaceCrlf(path));

        PairElement<YrServletRegistration> pairElement = sequentialFind(servletRegs, path);
        if (pairElement == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(pairElement.getObject());
    }

    /**
     * Find servlet registration by servlet mapping path
     *
     * @param path servlet mapping path
     * @return servlet registration
     */
    public Optional<YrServletRegistration> findServletRegByPath(String path) {
        return findServletRegByPath(path, this.servletRegistrations.values());
    }

    /**
     * Find servlet registration by servlet name
     *
     * @param name servlet name
     * @return servlet registration
     */
    public Optional<YrServletRegistration> findServletRegByName(String name) {
        return Optional.ofNullable(this.servletRegistrations.get(name));
    }

    private static PairElement<YrServletRegistration>[] getSortedRegs(Collection<YrServletRegistration> registrations) {
        PairElement<YrServletRegistration>[] servletRegs = new PairElement[0];
        for (YrServletRegistration registration : registrations) {
            for (String mapping : registration.getMappings()) {
                PairElement<YrServletRegistration>[] newServletRegs = new PairElement[servletRegs.length + 1];
                if (insertMap(servletRegs, newServletRegs, new PairElement<>(mapping, registration))) {
                    servletRegs = newServletRegs;
                }
            }
        }
        Arrays.sort(servletRegs);
        return servletRegs;
    }

    private static PairElement<YrServletRegistration> sequentialFind(PairElement<YrServletRegistration>[] servletRegs,
        String path) {
        PairElement<YrServletRegistration> element = null;
        for (PairElement<YrServletRegistration> reg : servletRegs) {
            if (StringUtils.startsWith(path, StringUtils.removeEnd(reg.getName(), "*")) && (element == null
                || element.getName().length() < reg.getName().length())) {
                element = reg;
            }
        }
        return element;
    }

    private static <T> boolean insertMap(PairElement<T>[] oldMap, PairElement<T>[] newMap, PairElement<T> newElement) {
        int pos = MappingUtil.find(oldMap, newElement.getName());
        if ((pos != -1) && (newElement.getName().equals(oldMap[pos].getName()))) {
            return false;
        }
        System.arraycopy(oldMap, 0, newMap, 0, pos + 1);
        newMap[pos + 1] = newElement;
        System.arraycopy(oldMap, pos + 1, newMap, pos + 2, oldMap.length - pos - 1);
        return true;
    }
}