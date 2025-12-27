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

package com.yuanrong.m2s.core.handler.request;

import static org.assertj.core.api.Assertions.assertThat;

import com.yuanrong.m2s.core.servlet.YrHttpServletRequest;
import com.yuanrong.m2s.core.servlet.YrHttpServletResponse;
import com.yuanrong.m2s.core.servlet.YrWebContext;
import com.yuanrong.m2s.model.YrHttpRequest;

import org.junit.Test;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.util.concurrent.CountDownLatch;

/**
 * {@link ParsePathRequestHandlerTest} test class.
 *
 * @since 2023/1/30
 */
public class ParsePathRequestHandlerTest {
    /**
     * {@link ParsePathRequestHandler#handle(YrHttpServletRequest, YrHttpServletResponse, YrWebContext)} test.
     * <p>It should return parsed query string from a given path.
     */
    @Test
    public void should_return_query_string_when_parsed() throws Exception {
        YrHttpRequest request = new YrHttpRequest();
        request.setBase64Encoded(true);
        assertThat(request.getQueryString()).isEqualTo("");
        request.setPath("/test/abc?name=Jack&age=25&name1====test&name2==%26test2&name3%3Dname=test&name4&name5=test5");
        YrHttpServletRequest yrHttpServletRequest = new YrHttpServletRequest(request);
        new ParsePathRequestHandler().handle(yrHttpServletRequest,
            new YrHttpServletResponse(yrHttpServletRequest, new CountDownLatch(0)), new YrWebContext());
        assertThat(request.getQueryString()).isEqualTo(
            "?name=Jack&age=25&name1=%3D%3D%3Dtest&name2=%3D%26test2&name3=name=test&name4=&name5=test5");
        assertThat(request.getQueryStringParameters().get("name").get(0)).isEqualTo("Jack");
        assertThat(request.getQueryStringParameters().get("name1").get(0)).isEqualTo("===test");
        assertThat(request.getQueryStringParameters().get("name2").get(0)).isEqualTo("=&test2");
        assertThat(request.getQueryStringParameters().get("name3=name").get(0)).isEqualTo("test");
        assertThat(request.getQueryStringParameters().get("name4").get(0)).isNull();
        assertThat(request.getQueryStringParameters().get("name5").get(0)).isEqualTo("test5");
        MultiValueMap<String, String> queryMap = new LinkedMultiValueMap<>();
        queryMap.add("name", "Mary");
        queryMap.add("name", "Jack");
        request.setQueryStringParameters(queryMap);
        assertThat(request.getQueryString()).isEqualTo("?name=Mary&name=Jack");
    }
}