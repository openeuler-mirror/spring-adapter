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

import org.yuanrong.m2s.core.util.AppStateChecker;

import java.util.Locale;

import javax.servlet.ServletContext;
import javax.servlet.SessionCookieConfig;

/**
 * Configures the session cookies used by the web application associated with
 * the ServletContext from which this SessionCookieConfig was obtained.
 *
 * @since 2023-7-17
 */
public class YrSessionCookieConfig implements SessionCookieConfig {
    private boolean isHttpOnly;

    private boolean isSecure;

    private int maxAge = -1;

    private String comment;

    private String domain;

    private String name;

    private String path;

    private final ServletContext context;

    public YrSessionCookieConfig(ServletContext context) {
        this.context = context;
    }

    @Override
    public String getComment() {
        return comment;
    }

    @Override
    public String getDomain() {
        return domain;
    }

    @Override
    public int getMaxAge() {
        return maxAge;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getPath() {
        return path;
    }

    @Override
    public boolean isHttpOnly() {
        return isHttpOnly;
    }

    @Override
    public boolean isSecure() {
        return isSecure;
    }

    @Override
    public void setComment(String comment) {
        checkStatus("CookieComment");
        this.comment = comment;
    }

    @Override
    public void setDomain(String domain) {
        checkStatus("CookieDomain");
        this.domain = domain;
    }

    @Override
    public void setHttpOnly(boolean isHttpOnly) {
        checkStatus("CookieHttpOnly");
        this.isHttpOnly = isHttpOnly;
    }

    @Override
    public void setMaxAge(int maxAge) {
        checkStatus("CookieMaxAge");
        this.maxAge = maxAge;
    }

    @Override
    public void setName(String name) {
        checkStatus("CookieName");
        this.name = name;
    }

    @Override
    public void setPath(String path) {
        checkStatus("CookiePath");
        this.path = path;
    }

    @Override
    public void setSecure(boolean isSecure) {
        checkStatus("CookieSecure");
        this.isSecure = isSecure;
    }

    private void checkStatus(String methodName) throws IllegalStateException {
        if (AppStateChecker.isStatusWrong(context)) {
            throw new IllegalStateException(
                String.format(Locale.ROOT, "servlet context status wrong, can't set %s",
                    methodName));
        }
    }

    @Override
    public String toString() {
        return "YrSessionCookieConfig{" + "isHttpOnly=" + isHttpOnly + ", isSecure=" + isSecure + ", maxAge=" + maxAge
            + ", comment='" + comment + '\'' + ", domain='" + domain + '\'' + ", name='" + name + '\'' + ", path='"
            + path + '\'' + '}';
    }
}
