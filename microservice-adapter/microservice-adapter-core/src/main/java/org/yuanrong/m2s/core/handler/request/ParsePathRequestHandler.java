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

package org.yuanrong.m2s.core.handler.request;

import org.yuanrong.m2s.core.servlet.YrHttpServletRequest;
import org.yuanrong.m2s.core.servlet.YrHttpServletResponse;
import org.yuanrong.m2s.core.servlet.YrWebContext;
import org.yuanrong.m2s.exception.FunctionRuntimeException;
import org.yuanrong.m2s.model.YrHttpRequest;
import org.yuanrong.m2s.utils.SecurityUtils;

import org.yuanrong.m2s.model.YrHttpRequestType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Implementation of {@link RequestHandler}.
 * <p>This handler will reset request path and parse query parameters
 * if the request type is {@link YrHttpRequestType#FUNCTION}.
 *
 * @since 2023/1/30
 */
public class ParsePathRequestHandler extends AbstractRequestHandler {
    private static final int ORDER = 100;

    private static final Pattern QUERY_PATTERN = Pattern.compile("([^&=]+)(=?)([^&]+)?");

    private static final Logger LOGGER = LoggerFactory.getLogger(ParsePathRequestHandler.class);

    @Override
    public void doHandle(YrHttpServletRequest request, YrHttpServletResponse response, YrWebContext yrWebContext) {
        if (request.getYrHttpRequest().isFunctionRequest()) {
            return;
        }
        try {
            parseRequestPath(request, yrWebContext);
        } catch (UnsupportedEncodingException | URISyntaxException e) {
            String path = SecurityUtils.replaceCrlf(request.getYrHttpRequest().getPath());
            LOGGER.error("Parse failed for path: {}", path);
            throw new FunctionRuntimeException("Parse failed for path: " + path, e);
        }
    }

    @Override
    public int getOrder() {
        return ORDER;
    }

    private void parseRequestPath(YrHttpServletRequest servletRequest, YrWebContext yrWebContext)
        throws URISyntaxException, UnsupportedEncodingException {
        YrHttpRequest request = servletRequest.getYrHttpRequest();

        // Remove the context path if present
        String fullPath = removeContextPath(request.getPath(), yrWebContext.getContextPath());

        String pathSection;
        int index = fullPath.indexOf('?');
        if (index != -1) {
            // Extract query section, and add to QueryParameters
            String querySection = fullPath.substring(index + 1);
            initQueryParams(request, querySection);

            // Path remove query section
            pathSection = fullPath.substring(0, index);
        } else {
            // Path without query section
            pathSection = fullPath;
        }

        // Use the URL encrypted path to reset the request path
        request.setPath(new URI(null, decode(pathSection), null).toASCIIString());
    }

    private void initQueryParams(YrHttpRequest request, String query) throws UnsupportedEncodingException {
        if (query.length() == 0) {
            return;
        }
        Map<String, List<String>> queryParams = request.getQueryStringParameters();
        Matcher matcher = QUERY_PATTERN.matcher(query);
        while (matcher.find()) {
            String name = decode(matcher.group(1));
            String eq = matcher.group(2);
            String value = matcher.group(3);
            value = (value != null ? decode(value) : ((eq != null && !eq.isEmpty()) ? "" : null));
            List<String> valueList = queryParams.computeIfAbsent(name, k -> new ArrayList<>(1));
            valueList.add(value);
        }
    }

    private String decode(String value) throws UnsupportedEncodingException {
        if (value == null) {
            return null;
        }
        return URLDecoder.decode(value, StandardCharsets.UTF_8.name());
    }

    private String removeContextPath(String path, String contextPath) {
        if (contextPath == null) {
            return path;
        }
        if (!path.startsWith(contextPath)) {
            return path;
        }
        return path.substring(contextPath.length());
    }
}
