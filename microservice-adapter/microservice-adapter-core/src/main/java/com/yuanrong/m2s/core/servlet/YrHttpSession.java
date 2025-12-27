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

import com.yuanrong.m2s.exception.FunctionRuntimeException;

import java.time.Instant;
import java.util.Collections;
import java.util.Enumeration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.servlet.ServletContext;
import javax.servlet.http.HttpSession;
import javax.servlet.http.HttpSessionContext;

/**
 * YuanRong HttpSession
 *
 * @since 2021/12/21
 */
public class YrHttpSession implements HttpSession {
    private static final int SESSION_TTL_SEC = 60 * 30;

    private final Map<String, Object> attributes;

    private final String id;

    private final ServletContext servletContext;

    private final long creationTime;

    private int maxInactiveInterval = SESSION_TTL_SEC;

    private long lastAccessedTime;

    private boolean isValid = true;

    /**
     * init YrHttpSession.
     *
     * @param id session id
     * @param servletContext {@link ServletContext}.
     */
    public YrHttpSession(String id, ServletContext servletContext) {
        if (id == null) {
            throw new FunctionRuntimeException("Http sessionID cannot be null");
        }
        this.id = id;
        this.servletContext = servletContext;
        this.attributes = new ConcurrentHashMap<>();
        this.creationTime = Instant.now().getEpochSecond();
        this.lastAccessedTime = creationTime;
    }

    public YrHttpSession(String id, YrHttpSession session) {
        if (id == null) {
            throw new FunctionRuntimeException("HTTP session id (from request ID) cannot be null");
        }
        this.id = id;
        this.servletContext = session.getServletContext();
        this.attributes = new ConcurrentHashMap<>(session.attributes);
        this.creationTime = session.getCreationTime();
        this.maxInactiveInterval = session.getMaxInactiveInterval();
        this.lastAccessedTime = session.getLastAccessedTime();
        this.isValid = true;
    }

    @Override
    public long getCreationTime() {
        return this.creationTime;
    }

    @Override
    public String getId() {
        return this.id;
    }

    @Override
    public long getLastAccessedTime() {
        return this.lastAccessedTime;
    }

    @Override
    public ServletContext getServletContext() {
        return this.servletContext;
    }

    @Override
    public int getMaxInactiveInterval() {
        return this.maxInactiveInterval;
    }

    @Override
    public void setMaxInactiveInterval(int maxInactiveInterval) {
        this.maxInactiveInterval = maxInactiveInterval;
    }

    @Override
    public HttpSessionContext getSessionContext() {
        throw new UnsupportedOperationException("Session context has been obsoleted and is unsupported");
    }

    @Override
    public Object getAttribute(String name) {
        updateLastAccessedTime();
        return this.attributes.get(name);
    }

    @Override
    public Object getValue(String name) {
        updateLastAccessedTime();
        return attributes.get(name);
    }

    @Override
    public Enumeration<String> getAttributeNames() {
        updateLastAccessedTime();
        return Collections.enumeration(attributes.keySet());
    }

    @Override
    public String[] getValueNames() {
        updateLastAccessedTime();
        return this.attributes.keySet().toArray(new String[0]);
    }

    @Override
    public void setAttribute(String name, Object value) {
        updateLastAccessedTime();
        attributes.put(name, value);
    }

    @Override
    public void putValue(String name, Object value) {
        updateLastAccessedTime();
        this.attributes.put(name, value);
    }

    @Override
    public void removeAttribute(String name) {
        updateLastAccessedTime();
        attributes.remove(name);
    }

    @Override
    public void removeValue(String name) {
        updateLastAccessedTime();
        this.attributes.remove(name);
    }

    @Override
    public void invalidate() {
        isValid = false;
        attributes.clear();
    }

    @Override
    public boolean isNew() {
        return lastAccessedTime == creationTime;
    }

    private void updateLastAccessedTime() {
        lastAccessedTime = Instant.now().getEpochSecond();
    }

    boolean isValid() {
        if (lastAccessedTime < creationTime + maxInactiveInterval) {
            return isValid;
        } else {
            return false;
        }
    }

    @Override
    public String toString() {
        return "YrHttpSession{" + "attrs=" + attributes + ", sessionID='" + id + '\'' + ", servletContext="
            + servletContext + ", creationTime=" + creationTime + ", maxInactiveInterval=" + maxInactiveInterval
            + ", lastAccessedTime=" + lastAccessedTime + ", isValid=" + isValid + '}';
    }
}
