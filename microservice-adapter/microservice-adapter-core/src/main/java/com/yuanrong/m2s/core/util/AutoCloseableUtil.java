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

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Close objects that implement {@link AutoCloseable}.
 *
 * @since 2023/3/1
 */
public class AutoCloseableUtil {
    private static final Logger LOGGER = LoggerFactory.getLogger(AutoCloseableUtil.class);

    /**
     * Close objects that implement {@link AutoCloseable}.
     *
     * @param closeableList {@link List}{@code <}{@link AutoCloseable}{@code >}.
     */
    public static void close(List<AutoCloseable> closeableList) {
        for (AutoCloseable closeable : closeableList) {
            if (closeable != null) {
                try {
                    closeable.close();
                } catch (Exception ex) {
                    LOGGER.error("Error occurred when try to close closeable object.", ex);
                }
            }
        }
    }
}