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

package com.yuanrong.m2s.model;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

/**
 * Description:
 *
 * @since 2022-08-09
 */
public class HeadersTest {
    @Test
    public void testHeaderAdd() {
        Headers headers = new Headers();
        List<String> vals = new ArrayList<>();
        vals.add("AAA");
        vals.add("BBB");
        vals.add("CCC");
        headers.addAll("Header1", vals);
        assertThat(headers.get("Header1").size()).isEqualTo(3);
        assertThat(headers.getFirst("Header1")).isEqualTo("AAA");
        headers.putSingle("Header1", "DDD");
        assertThat(headers.get("Header1").size()).isEqualTo(1);
        assertThat(headers.getFirst("Header1")).isEqualTo("DDD");
        assertThat(headers.getFirst("Header2")).isNull();
    }
}
