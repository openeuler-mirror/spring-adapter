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

package com.yuanrong.m2s.util;

import static org.assertj.core.api.Assertions.assertThat;

import com.yuanrong.m2s.utils.SecurityUtils;

import org.junit.Test;

/**
 * SecurityUtilsTest
 *
 * @since 2022/8/2
 */
public class SecurityUtilsTest {
    @Test
    public void testRemoveCrlf() {
        assertThat(SecurityUtils.removeCrlf(null)).isEqualTo(null);
        assertThat(SecurityUtils.removeCrlf(" ")).isEqualTo(" ");
        assertThat(SecurityUtils.removeCrlf("nr")).isEqualTo("nr");
        assertThat(SecurityUtils.removeCrlf("a\r\nb")).isEqualTo("ab");
        assertThat(SecurityUtils.removeCrlf("a\n\rb")).isEqualTo("ab");
        assertThat(SecurityUtils.removeCrlf("\ra\nb")).isEqualTo("ab");
        assertThat(SecurityUtils.removeCrlf("a\rb\n")).isEqualTo("ab");
        assertThat(SecurityUtils.removeCrlf("\rab\n")).isEqualTo("ab");
        assertThat(SecurityUtils.removeCrlf("\\rab\\n")).isEqualTo("\\rab\\n");
    }

    @Test
    public void testReplaceCrlf() {
        assertThat(SecurityUtils.replaceCrlf(null)).isEqualTo(null);
        assertThat(SecurityUtils.replaceCrlf(" ")).isEqualTo(" ");
        assertThat(SecurityUtils.replaceCrlf("nr")).isEqualTo("nr");
        assertThat(SecurityUtils.replaceCrlf("a\r\nb")).isEqualTo("a  b");
        assertThat(SecurityUtils.replaceCrlf("a\n\rb")).isEqualTo("a  b");
        assertThat(SecurityUtils.replaceCrlf("\ra\nb")).isEqualTo(" a b");
        assertThat(SecurityUtils.replaceCrlf("a\rb\n")).isEqualTo("a b ");
        assertThat(SecurityUtils.replaceCrlf("\rab\n")).isEqualTo(" ab ");
        assertThat(SecurityUtils.replaceCrlf("\\rab\\n")).isEqualTo("\\rab\\n");
    }
}