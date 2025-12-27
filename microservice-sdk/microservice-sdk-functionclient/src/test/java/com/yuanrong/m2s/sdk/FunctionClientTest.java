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

package com.yuanrong.m2s.sdk;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.Assert.assertTrue;

import com.yuanrong.m2s.sdk.auth.AppCredential;
import com.yuanrong.m2s.sdk.core.FunctionRequest;
import com.yuanrong.m2s.sdk.core.HttpClientImpl;
import com.yuanrong.m2s.sdk.exception.ClientRequestException;
import com.yuanrong.m2s.sdk.exception.ServerResponseException;

import org.apache.hc.client5.http.classic.methods.HttpUriRequest;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.core5.http.HttpStatus;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.junit.Test;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.reflect.Whitebox;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * FunctionClientTest
 *
 * @since 2022/11/17
 */
public class FunctionClientTest {
    @Test
    public void testInvoke() throws Exception {
        FunctionClient functionClient = buildFunctionClient();

        // Mock expected return value
        String name = "abc";
        mockHttpClientReturn(functionClient, HttpStatus.SC_OK, name);

        // Build arguments
        Map<String, Object> arg = new HashMap<>();
        arg.put("name", name);

        // Invoke and assert return value
        assertThat(doInvoke(functionClient, arg)).isEqualTo(name);
    }

    @Test
    public void testInvokeWithBadRequest() throws Exception {
        FunctionClient functionClient = buildFunctionClient();

        // Mock expected return value
        mockHttpClientReturn(functionClient, HttpStatus.SC_BAD_REQUEST, "something str");

        Map<String, Object> arg = new HashMap<>();
        arg.put("name", "abc");

        // Invoke and assert client exception
        assertThatThrownBy(() -> doInvoke(functionClient, arg)).isInstanceOf(ClientRequestException.class);
    }

    @Test
    public void testInvokeWithServerException() throws Exception {
        FunctionClient functionClient = buildFunctionClient();

        // Mock expected return value
        mockHttpClientReturn(functionClient, HttpStatus.SC_INTERNAL_SERVER_ERROR, "something str");

        Map<String, Object> arg = new HashMap<>();
        arg.put("name", "abc");

        // Invoke and assert server exception
        assertThatThrownBy(() -> doInvoke(functionClient, arg)).isInstanceOf(ServerResponseException.class);
    }

    private static FunctionClient buildFunctionClient() {
        String endpoint = "https://apigw-beta.apache.com/api";
        String id = "com.apache.demo.app";
        String key = "******";
        AppCredential credential = new AppCredential("", "");
        credential.setId(id);
        credential.setAppKey(key);
        assertTrue(credential.toString().contains(id));
        return FunctionClient.newBuilder()
            .withApiEndpoint(endpoint)
            .withAppCredential(credential)
            .withTimeoutSecond(15)
            .withMaxConnPerRoute(250)
            .withMaxConnection(200)
            .build();
    }

    private static String doInvoke(FunctionClient functionClient, Object... args) {
        HashMap<String, String> parameters = new HashMap<>();
        parameters.put("foo", "bar");

        FunctionRequest<String> req = new FunctionRequest<>("/myFunc", "myService", "myMethod", String.class, args);
        req.addExtraParams(parameters);
        return functionClient.invoke(req);
    }

    private static void mockHttpClientReturn(FunctionClient functionClient, int statusCode, String returnValue)
        throws IOException, NoSuchFieldException, IllegalAccessException {
        CloseableHttpClient httpClientMock = Mockito.mock(CloseableHttpClient.class);
        CloseableHttpResponse responseMock = Mockito.mock(CloseableHttpResponse.class);
        PowerMockito.when(httpClientMock.execute(Mockito.isA(HttpUriRequest.class))).thenReturn(responseMock);
        PowerMockito.when(responseMock.getEntity()).thenReturn(new StringEntity("\"" + returnValue + "\""));
        PowerMockito.when(responseMock.getCode()).thenReturn(statusCode);
        Field rpcClientField = FunctionClient.class.getDeclaredField("rpcClient");
        rpcClientField.setAccessible(true);
        HttpClientImpl rpcClient = (HttpClientImpl) rpcClientField.get(functionClient);
        Whitebox.setInternalState(rpcClient, "httpClient", httpClientMock);
    }
}
