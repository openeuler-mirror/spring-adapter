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

package org.yuanrong.m2s.core.servlet.upload;

import org.yuanrong.m2s.core.constants.HttpHeaderConstant;
import org.yuanrong.m2s.model.Headers;
import org.yuanrong.m2s.model.YrHttpRequest;

import java.util.Locale;

/**
 * YuanRong servlet file upload
 *
 * @since 2023/7/25
 */
public class YrServletFileUpload {
    /**
     * Part of HTTP content type header.
     */
    public static final String MULTIPART = "multipart/";

    /**
     * http post method constant
     */
    private static final String POST_METHOD = "POST";

    /**
     * Check whether the request contains the multipart operation.
     *
     * @param request Request body used to determine whether the multipart operation is included.
     * The request body cannot be null.
     * @return {@code true} include multipart; {@code false} otherwise.
     */
    public static final boolean isMultipartContent(final YrHttpRequest request) {
        if (request == null || !POST_METHOD.equalsIgnoreCase(request.getHttpMethod())) {
            return false;
        }

        Headers headers = request.getMultiValueHeaders();
        if (headers == null) {
            return false;
        }
        String contentType = headers.getFirst(HttpHeaderConstant.CONTENT_TYPE);
        if (contentType == null) {
            return false;
        }

        return contentType.toLowerCase(Locale.ENGLISH).startsWith(MULTIPART);
    }
}
