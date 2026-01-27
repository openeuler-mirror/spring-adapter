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

import org.yuanrong.m2s.TestContext;
import org.yuanrong.m2s.runtime.api.FunctionContext;

import org.junit.Test;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Description:
 *
 * @since 2022-08-09
 */
public class YrHttpRequestBuilderTest {
    @Test
    public void testBuilderInit() {
        FunctionContext<?> context = new TestContext();
        YrHttpRequestBuilder builder = new YrHttpRequestBuilder("/test/aa", "GET", context);
        YrHttpRequest request1 = builder.build();
        assertThat(request1.getPath()).isEqualTo("/test/aa");
        assertThat(request1.getHttpMethod()).isEqualTo("GET");
        assertThat(request1.isBase64Encoded()).isEqualTo(false);
        builder.toString();
        builder = new YrHttpRequestBuilder("/test/bb", "POST", context);
        builder.json().body("{\"name\":\"Jack\"}");
        YrHttpRequest request2 = builder.build();
        assertThat(request2.getMultiValueHeaders().getFirst("Content-Type")).isEqualTo("application/json");
        assertThat(request2.getBody()).isEqualTo("{\"name\":\"Jack\"}");
    }

    private static class ClassThatJacksonCannotSerialize {
        private final ClassThatJacksonCannotSerialize self = this;

        @Override
        public String toString() {
            return self.getClass().getName();
        }
    }

    @Test
    public void testBuilderWithHeader() {
        YrHttpRequestBuilder builder = new YrHttpRequestBuilder(new TestContext());

        // header(String key, String value)
        builder.header("key-1", "value-1-1");
        builder.header("key-1", "value-1-1"); // repeat
        builder.header("key-1", "value-1-2");
        Headers multiValueHeaders = builder.build().getMultiValueHeaders();
        assertThat(multiValueHeaders.size()).isEqualTo(1);
        assertThat(multiValueHeaders.get("key-1").size()).isEqualTo(3);
        assertThat(multiValueHeaders.get("key-1")).containsAll(Arrays.asList("value-1-1", "value-1-2"));

        // headers(Map<String, String> headers)
        Map<String, String> headers = new HashMap<>();
        headers.put("key-1", "value-1-2"); // repeat
        headers.put("key-2", "value-2-1");
        builder.headers(headers);
        multiValueHeaders = builder.build().getMultiValueHeaders();
        assertThat(multiValueHeaders.size()).isEqualTo(2);
        assertThat(multiValueHeaders.get("key-1").size()).isEqualTo(4);
        assertThat(multiValueHeaders.get("key-1")).containsAll(Arrays.asList("value-1-1", "value-1-2"));
        assertThat(multiValueHeaders.get("key-2").size()).isEqualTo(1);
        assertThat(multiValueHeaders.get("key-2")).containsAll(Arrays.asList("value-2-1"));

        Map<String, List<String>> multiHeaders = new HashMap<>();
        multiHeaders.put("key-1", Arrays.asList("value-1-2", "value-1-3")); // repeat: value-1-2
        multiHeaders.put("key-2", Arrays.asList("value-2-1", "value-2-2")); // repeat: value-2-1
        builder.multiValueHeaders(multiHeaders);
        multiValueHeaders = builder.build().getMultiValueHeaders();
        assertThat(multiValueHeaders.size()).isEqualTo(2);
        assertThat(multiValueHeaders.get("key-1").size()).isEqualTo(6);
        assertThat(multiValueHeaders.get("key-1")).containsAll(Arrays.asList("value-1-1", "value-1-2", "value-1-3"));
        assertThat(multiValueHeaders.get("key-2").size()).isEqualTo(3);
        assertThat(multiValueHeaders.get("key-2")).containsAll(Arrays.asList("value-2-1", "value-2-2"));
    }

    @Test
    public void testBuilderWithFunctionRequest() {
        YrHttpRequestBuilder builder1 = new YrHttpRequestBuilder(new TestContext());
        assertThat(builder1.build().isFunctionRequest()).isTrue();

        YrHttpRequestBuilder builder2 = new YrHttpRequestBuilder("/path", "GET", new TestContext());
        assertThat(builder2.build().isFunctionRequest()).isFalse();
    }

    @Test
    public void testQueryStringParameters() {
        YrHttpRequestBuilder builder = new YrHttpRequestBuilder("/path", "GET", new TestContext());
        builder.queryStringParameters("foo=bar");
        assertThat(builder.build().getPath()).endsWith("foo=bar");
    }
}
