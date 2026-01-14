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

import static org.assertj.core.api.Assertions.assertThat;

import org.yuanrong.m2s.sdk.exception.IllegalTraceStateException;

import org.assertj.core.api.Assertions;
import org.junit.After;
import org.junit.Test;

/**
 * ContextUtilsTest
 *
 * @since 2022/11/18
 */
public class ContextUtilsTest {
    @Test
    public void testStartTraceWithSameId() {
        String traceId1 = ContextUtils.startTrace();
        String traceId2 = ContextUtils.startTrace();
        assertThat(traceId1).isEqualTo(traceId2);

        String traceId3 = ContextUtils.startTrace(traceId1);
        assertThat(traceId3).isEqualTo(traceId2);
    }

    @Test
    public void testStartTraceWithDifferentId() {
        String traceId1 = ContextUtils.startTrace();
        Assertions.assertThatThrownBy(() -> ContextUtils.startTrace(traceId1 + "-make-diff"))
                .isInstanceOf(IllegalTraceStateException.class);
    }

    @After
    public void after() {
        ContextUtils.endTrace();
    }
}
