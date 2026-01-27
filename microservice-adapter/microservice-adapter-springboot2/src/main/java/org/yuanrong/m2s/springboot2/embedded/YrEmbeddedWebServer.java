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

import org.yuanrong.m2s.core.servlet.YrServletContext;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.boot.web.server.WebServer;
import org.springframework.boot.web.server.WebServerException;

/**
 * Custom {@link WebServer}. This can be used to get the related {@link YrServletContext}.
 *
 * @since 2023/1/30
 */
public class YrEmbeddedWebServer implements WebServer {
    private final YrServletContext servletContext;

    public YrEmbeddedWebServer(YrServletContext servletContext) {
        this.servletContext = servletContext;
    }

    /**
     * Get this {@linkplain WebServer web server} associated {@linkplain YrServletContext servlet context}.
     *
     * @return {@link YrServletContext}.
     */
    public YrServletContext getServletContext() {
        return this.servletContext;
    }

    @Override
    public void start() throws WebServerException {

    }

    @Override
    public void stop() throws WebServerException {

    }

    @Override
    public int getPort() {
        return 0;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}