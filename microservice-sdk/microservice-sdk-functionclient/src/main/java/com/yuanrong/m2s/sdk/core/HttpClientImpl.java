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

package com.yuanrong.m2s.sdk.core;

import com.yuanrong.m2s.sdk.auth.AppCredential;
import com.yuanrong.m2s.sdk.entity.InvokeEvent;
import com.yuanrong.m2s.sdk.exception.ClientRequestException;
import com.yuanrong.m2s.sdk.exception.SdkException;
import com.yuanrong.m2s.sdk.exception.ServerResponseException;
import com.yuanrong.m2s.sdk.util.ContextUtils;
import com.yuanrong.m2s.sdk.util.JSONUtils;

import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.classic.methods.HttpUriRequest;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.client5.http.io.HttpClientConnectionManager;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.ParseException;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.apache.hc.core5.util.Timeout;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * HttpClientImpl implements RpcClient as a REST call.
 *
 * @since 2022/10/13
 */
public class HttpClientImpl implements RpcClient {
    // X_HW_ID of appCode auth
    private static final String X_HW_ID = "X-HW-ID";

    // X_HW_APPKEY of appCode auth
    private static final String X_HW_APPKEY = "X-HW-APPKEY";

    // FunctionClient TraceId
    private static final String FUNCTION_CLIENT_TRACE_ID = "X-YR-Sdk-Trace-Id";

    private final CloseableHttpClient httpClient;

    private String apiEndpoint;

    private AppCredential appCredential;

    /**
     * HttpClientImpl constructor with specified params
     *
     * @param timeoutSecond Determines the timeout until a new connection is fully established
     * @param maxConnPerRoute Assigns maximum connection per route value
     * @param maxConnTotal Assigns maximum total connection value
     */
    public HttpClientImpl(int timeoutSecond, int maxConnPerRoute, int maxConnTotal) {
        RequestConfig config = RequestConfig.custom()
            .setConnectTimeout(Timeout.ofMilliseconds(timeoutSecond * 1000L))
            .setConnectionRequestTimeout(Timeout.ofMilliseconds(timeoutSecond * 1000L))
            .setResponseTimeout(timeoutSecond * 1000L, TimeUnit.MILLISECONDS)
            .build();
        HttpClientConnectionManager connManager = PoolingHttpClientConnectionManagerBuilder
            .create().setMaxConnPerRoute(maxConnPerRoute).setMaxConnTotal(maxConnTotal).build();
        httpClient = HttpClients.custom()
            .setDefaultRequestConfig(config)
            .setConnectionManagerShared(true)
            .setConnectionManager(connManager)
            .build();
    }

    /**
     * Set an appCredential to HttpClientImpl.
     *
     * @param appCredential appCredential
     * @return HttpClientImpl
     */
    public HttpClientImpl withAppCredential(AppCredential appCredential) {
        this.appCredential = appCredential;
        return this;
    }

    /**
     * Set an apiEndpoint to HttpClientImpl.
     *
     * @param apiEndpoint apiEndpoint
     * @return HttpClientImpl
     */
    public HttpClientImpl withApiEndpoint(String apiEndpoint) {
        Objects.requireNonNull(apiEndpoint, "apiEndpoint can not be null");
        this.apiEndpoint = apiEndpoint;
        return this;
    }

    @Override
    public <T> T invoke(FunctionRequest<T> functionRequest) {
        prepareForInvoke();
        String function = functionRequest.getFunction();
        String service = functionRequest.getService();
        String method = functionRequest.getMethod();
        Object[] args = functionRequest.getArgs();
        Class<T> resultType = functionRequest.getResultType();
        Map<String, String> extraParams = functionRequest.getExtraParams();

        String url = this.apiEndpoint + function;
        String json = buildRequestBody(service, method, args);
        HttpUriRequest request = buildRequest(url, json, extraParams);

        try (CloseableHttpResponse httpResponse = httpClient.execute(request)) {
            String body = EntityUtils.toString(httpResponse.getEntity());
            int statusCode = httpResponse.getCode();
            if (statusCode >= 500) {
                throw new ServerResponseException(
                    String.format(Locale.ROOT, "invoke with server error, status code: %s, message: %s", statusCode,
                        body));
            } else if (statusCode >= 400) {
                throw new ClientRequestException(
                    String.format(Locale.ROOT, "bad invoke request, status code: %s, message: %s", statusCode, body));
            } else {
                return JSONUtils.fromJson(body, resultType);
            }
        } catch (IOException | ParseException e) {
            throw new SdkException("an exception occurred when invoking the function: " + e.getMessage(), e);
        }
    }

    private void prepareForInvoke() {
        if (this.apiEndpoint == null || "".equals(this.apiEndpoint)) {
            throw new SdkException("apiEndpoint is invalid:" + this.apiEndpoint);
        }
    }

    private HttpUriRequest buildRequest(String url, String json, Map<String, String> extraParams) {
        HttpUriRequest request = new HttpPost(url);
        request.setEntity(new StringEntity(json, ContentType.APPLICATION_JSON));

        // Add extraParams first, to prevent it from overwriting the context request header
        if (extraParams != null) {
            extraParams.forEach(request::addHeader);
        }

        if (this.appCredential != null) {
            request.addHeader(X_HW_ID, this.appCredential.getId());
            request.addHeader(X_HW_APPKEY, this.appCredential.getAppKey());
        }
        request.addHeader(FUNCTION_CLIENT_TRACE_ID, ContextUtils.getTraceId());

        return request;
    }

    private String buildRequestBody(String service, String method, Object[] args) {
        List<String> argList = new ArrayList<>();
        if (args != null) {
            for (Object arg : args) {
                argList.add(JSONUtils.toJson(arg));
            }
        }
        InvokeEvent invokeEvent = new InvokeEvent(service, method);
        invokeEvent.setArgs(argList);
        return JSONUtils.toJson(invokeEvent);
    }

    @Override
    public String toString() {
        return "HttpClientImpl{"
                + "httpClient="
                + httpClient
                + ", apiEndpoint='"
                + apiEndpoint
                + '\''
                + ", appCredential="
                + appCredential
                + '}';
    }
}
