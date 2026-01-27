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

package org.yuanrong.m2s.model;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

/**
 * Description:
 *
 * @since 2022-08-09
 */
public class YrHttpResponseTest {
    @Test
    public void testCreateHttpResponse() {
        YrHttpResponse response = new YrHttpResponse();
        assertThat(response.getHeaders()).isNull();
        assertThat(response.getStatusCode()).isEqualTo(0);
        response.setStatusCode(100);
        response.toString();
        assertThat(response.getStatusCode()).isEqualTo(100);
        YrHttpResponse response1 = new YrHttpResponse(200);
        Map<String, String> singleHeader = new HashMap<>();
        singleHeader.put("X-HEADER", "AAA");
        response1.setHeaders(singleHeader);
        Headers headers = new Headers();
        headers.putSingle("HEADER-B", "BBB");
        response1.setBase64Encoded(true);
        response1.setRespBody("body");
        assertThat(response1.getStatusCode()).isEqualTo(200);
        assertThat(response1.getHeaders().get("X-HEADER")).isEqualTo("AAA");
        assertThat(response1.isBase64Encoded()).isEqualTo(true);
        assertThat(response1.getRespBody()).isEqualTo("body");
    }
}
