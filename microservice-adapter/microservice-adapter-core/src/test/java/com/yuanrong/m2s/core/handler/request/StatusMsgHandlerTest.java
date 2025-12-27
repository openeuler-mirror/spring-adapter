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

import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.concurrent.CountDownLatch;

import javax.servlet.http.HttpServletResponse;

/**
 * {@link StatusMsgHandler} test class.
 *
 * @since 2023/2/9
 */
@RunWith(PowerMockRunner.class)
public class StatusMsgHandlerTest {
    /**
     * Should return 'Not Found.' when response status code is {@code 404}.
     *
     * @throws Exception {@link Exception}.
     */
    @Test
    public void should_return_not_found_when_status_is_404() throws Exception {
        YrHttpServletRequest request = PowerMockito.mock(YrHttpServletRequest.class);
        YrHttpServletResponse response = new YrHttpServletResponse(request, new CountDownLatch(0));
        response.setStatus(HttpServletResponse.SC_NOT_FOUND);
        YrWebContext yrWebContext = PowerMockito.mock(YrWebContext.class);

        RequestHandler requestHandler = new StatusMsgHandler();
        requestHandler.handle(request, response, yrWebContext);
        assertThat(response.getBody()).isEqualTo("Not Found.");
    }

    /**
     * Should return status message when response status code is {@code 405}.
     *
     * @throws Exception {@link Exception}.
     */
    @Test
    public void should_return_status_msg_when_status_is_405() throws Exception {
        YrHttpServletRequest request = PowerMockito.mock(YrHttpServletRequest.class);
        YrHttpServletResponse response = new YrHttpServletResponse(request, new CountDownLatch(0));
        response.setStatus(HttpServletResponse.SC_METHOD_NOT_ALLOWED, "Request method 'GET' not supported");
        YrWebContext yrWebContext = PowerMockito.mock(YrWebContext.class);

        RequestHandler requestHandler = new StatusMsgHandler();
        requestHandler.handle(request, response, yrWebContext);
        assertThat(response.getBody()).isEqualTo("Request method 'GET' not supported");
    }

    /**
     * Should return user response body when response status code is {@code 404} but user response body not null.
     *
     * @throws Exception {@link Exception}.
     */
    @Test
    public void should_return_user_response_body_when_exit_and_status_is_404() throws Exception {
        YrHttpServletRequest request = PowerMockito.mock(YrHttpServletRequest.class);
        YrHttpServletResponse response = new YrHttpServletResponse(request, new CountDownLatch(0));
        response.setStatus(HttpServletResponse.SC_NOT_FOUND);
        response.setBody("user not found error");
        YrWebContext yrWebContext = PowerMockito.mock(YrWebContext.class);

        RequestHandler requestHandler = new StatusMsgHandler();
        requestHandler.handle(request, response, yrWebContext);
        assertThat(response.getBody()).isEqualTo("user not found error");
    }
}