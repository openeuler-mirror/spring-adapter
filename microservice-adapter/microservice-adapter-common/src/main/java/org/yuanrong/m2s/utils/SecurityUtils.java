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

package org.yuanrong.m2s.utils;

/**
 * A Security Utils
 *
 * @since 2021/12/21
 */
public final class SecurityUtils {
    /**
     * Replace crlf to white space.
     *
     * @param str content
     * @return the content after replace crlf
     */
    public static String replaceCrlf(String str) {
        if (str == null) {
            return null;
        }
        return str.replaceAll("[\r\n]", " ");
    }

    /**
     * Remove crlf.
     *
     * @param str content
     * @return the content after remove crlf
     */
    public static String removeCrlf(String str) {
        if (str == null) {
            return null;
        }
        return str.replaceAll("[\r\n]", "");
    }
}
