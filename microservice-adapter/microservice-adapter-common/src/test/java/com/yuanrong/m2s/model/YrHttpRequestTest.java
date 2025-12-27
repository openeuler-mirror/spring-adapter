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

import java.util.HashMap;
import java.util.Map;

/**
 * Description:
 *
 * @since 2022-08-09
 */
public class YrHttpRequestTest {
    @Test
    public void testInitialRequest() {
        YrHttpRequest request = new YrHttpRequest();
        request.setBase64Encoded(true);
        Map<String, String> pathMap = new HashMap<>();
        pathMap.put("test", "aa");
        request.setPathParameters(pathMap);
        assertThat(request.getPathParameters().get("test")).isEqualTo("aa");
        Headers headers = new Headers();
        headers.add("X-HEADER", "aa");
        headers.add("X-HEADER", "bb");
        request.setMultiValueHeaders(headers);
        assertThat(request.getMultiValueHeaders().get("X-HEADER").size()).isEqualTo(2);
    }
}
