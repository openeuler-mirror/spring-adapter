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

package org.yuanrong.m2s.sdk.util;

import org.yuanrong.m2s.sdk.exception.IllegalTraceStateException;

import java.util.Locale;
import java.util.UUID;

/**
 * ThreadLocal Utils
 *
 * @since 2022/11/18
 */
public class ContextUtils {
    private static final ThreadLocal<String> TRACE_THREAD_LOCAL = new ThreadLocal<>();

    /**
     * Start trace by default
     *
     * @return current traceId
     */
    public static String startTrace() {
        return startTrace(null);
    }

    /**
     * Start trace by given traceId
     *
     * @param traceId the given traceId
     * @return current traceId
     */
    public static String startTrace(String traceId) {
        String traceIdToUse = null;
        String prevTraceId = getTraceId();
        if (prevTraceId == null) {
            if (traceId == null || traceId.isEmpty()) {
                traceIdToUse = UUID.randomUUID().toString();
            } else {
                traceIdToUse = SecurityUtils.removeCrlf(traceId);
            }
        } else {
            if (!(traceId == null || traceId.isEmpty()) && !prevTraceId.equals(traceId)) {
                throw new IllegalTraceStateException(
                        String.format(
                                Locale.ROOT,
                                "failed to start tracing for '%s', the prev tracing '%s' is not ended",
                                traceId,
                                prevTraceId));
            }
        }
        if (traceIdToUse == null) {
            traceIdToUse = prevTraceId;
        } else {
            TRACE_THREAD_LOCAL.set(traceIdToUse);
        }

        return traceIdToUse;
    }

    /**
     * End Trace
     */
    public static void endTrace() {
        String traceId = getTraceId();
        if (traceId == null) {
            return;
        }
        TRACE_THREAD_LOCAL.remove();
    }

    /**
     * Get TraceId
     *
     * @return String
     */
    public static String getTraceId() {
        return TRACE_THREAD_LOCAL.get();
    }
}
