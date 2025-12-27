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

package com.yuanrong.m2s.core.util;

import org.apache.commons.lang3.StringUtils;

import java.util.Optional;

/**
 * Request Util.
 *
 * @since 2023/7/21
 */
public class RequestUtil {
    /**
     * Normalize a relative URI path that may have relative values ("/./",
     * "/../", and so on ) it it.  <strong>WARNING</strong> - This method is
     * useful only for normalizing application-generated paths.  It does not
     * try to perform security checks for malicious input.
     *
     * @param path Relative path to be normalized.
     * @param shouldReplaceBackSlash Should '\\' be replaced with '/'.
     * @return {@link java.util.Optional} The normalized path or <code>null</code> if the path cannot be
     * normalized.
     */
    public static Optional<String> normalize(String path, boolean shouldReplaceBackSlash) {
        if (path == null) {
            return Optional.empty();
        }

        // Create a place for the normalized path
        String normalized = path;

        if (shouldReplaceBackSlash && StringUtils.indexOf(normalized, '\\') >= 0) {
            normalized = normalized.replace('\\', '/');
        }

        // Add a leading "/" if necessary
        if (!StringUtils.startsWith(normalized, "/")) {
            normalized = StringUtils.join("/", normalized);
        }

        boolean isAddedTrailingSlash = false;
        if (normalized.endsWith("/.") || normalized.endsWith("/..")) {
            normalized = normalized + "/";
            isAddedTrailingSlash = true;
        }

        // Resolve occurrences of "/./" in the normalized path
        normalized = normalized.replaceAll("/\\./", "/");
        // Resolve occurrences of "//" in the normalized path
        normalized = normalized.replaceAll("//", "/");

        // Resolve occurrences of "/../" in the normalized path
        while (true) {
            int index = StringUtils.indexOf(normalized, "/../");
            if (index < 0) {
                break;
            }
            if (index == 0) {
                return Optional.empty();  // Trying to go outside our context
            }
            int index2 = StringUtils.lastIndexOf(normalized, '/', index - 1);
            normalized = StringUtils.join(normalized.substring(0, index2), normalized.substring(index + 3));
        }

        int normalizedLength = normalized.length();
        if (isAddedTrailingSlash && normalizedLength > 1) {
            // Remove the trailing '/' we added to that input and output are
            // consistent w.r.t. to the presence of the trailing '/'.
            normalized = StringUtils.substring(normalized, 0, normalizedLength - 1);
        }

        // Return the normalized path that we have completed
        return Optional.of(normalized);
    }
}