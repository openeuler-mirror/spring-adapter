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

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import org.apache.commons.lang3.StringUtils;

import javax.servlet.http.HttpServletMapping;
import javax.servlet.http.MappingMatch;

/**
 * Mapping data.
 *
 * @since 2023/8/21
 */
@Getter
@Setter
@ToString
@Accessors(fluent = true)
public class YrMappingData {
    @Getter(AccessLevel.NONE)
    private String requestPath;

    private String wrapperPath;

    private String pathInfo;

    @Getter(AccessLevel.NONE)
    private String redirectPath;

    private String servletName;

    private MappingMatch matchType;

    /**
     * Creates an instance of HttpServletMapping based on the matchType and other attributes.
     *
     * @return an instance of HttpServletMapping configured according to the matchType and other attributes.
     */
    public HttpServletMapping createMapping() {
        String matchValue = "";
        String pattern = "";

        if (this.matchType != null) {
            switch (this.matchType) {
                case DEFAULT:
                    pattern = "/";
                    break;
                case EXACT:
                    matchValue = wrapperPath.substring(1);
                    pattern = wrapperPath;
                    break;
                case EXTENSION:
                    int extIndex = wrapperPath.lastIndexOf('.');
                    matchValue = wrapperPath.substring(1, extIndex);
                    pattern = "*" + wrapperPath.substring(extIndex);
                    break;
                case PATH:
                    matchValue = StringUtils.isBlank(pathInfo) ? null : pathInfo.substring(1);
                    pattern = wrapperPath + "/*";
                    break;
                default:
                    // No need to handle other cases explicitly
                    break;
            }
        }

        return new YrMappingImpl(matchValue, pattern, matchType, servletName);
    }

    private static class YrMappingImpl implements HttpServletMapping {
        private final String matchValue;

        private final String pattern;

        private final MappingMatch matchType;

        private final String servletName;

        private YrMappingImpl(String matchValue, String pattern, MappingMatch matchType, String servletName) {
            this.matchValue = matchValue;
            this.pattern = pattern;
            this.matchType = matchType;
            this.servletName = servletName;
        }

        @Override
        public String getMatchValue() {
            return this.matchValue;
        }

        @Override
        public String getPattern() {
            return this.pattern;
        }

        @Override
        public String getServletName() {
            return this.servletName;
        }

        @Override
        public MappingMatch getMappingMatch() {
            return this.matchType;
        }
    }
}