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

package org.yuanrong.m2s.core.servlet;

import org.yuanrong.m2s.model.Headers;
import org.yuanrong.m2s.model.YrHttpRequest;

import org.apache.commons.io.IOUtils;
import org.apache.hc.client5.http.entity.mime.MultipartEntityBuilder;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.HttpEntity;
import org.junit.Test;

import javax.servlet.ServletException;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.Base64;
import java.util.Random;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;

public class YrServletFileUploadTest {
    private static final String CONTENT_TYPE = "Content-Type";
    private static final String CONTENT_LENGTH = "Content-Length";
    @Test
    public void testMultipartFormData() {
        HttpEntity multipartFormData = MultipartEntityBuilder.create()
                .addTextBody("test1", "value1")
                .addTextBody("test2", "value2")
                .build();
        try {
            YrHttpRequest request = new YrHttpRequest();
            request.setPath("/form");
            request.setHttpMethod("POST");
            Headers multiValueHeaders = new Headers();
            multiValueHeaders.add(CONTENT_TYPE, multipartFormData.getContentType());
            request.setMultiValueHeaders(multiValueHeaders);
            request.setBody(IOUtils.toString(multipartFormData.getContent(), Charset.defaultCharset()));

            YrHttpServletRequest servletRequest = new YrHttpServletRequest(request);
            assertNotNull(servletRequest.getParts());
        } catch (IOException | ServletException e) {
            fail(e.getMessage());
        }
    }

    @Test
    public void testMultipartBinaryData() {
        byte[] FILE_BYTES = new byte[512];
        new Random().nextBytes(FILE_BYTES);
        HttpEntity multipartBinary = MultipartEntityBuilder.create()
                .addTextBody("test1", "value1")
                .addTextBody("test2", "value2")
                .addBinaryBody("file_upload", FILE_BYTES, ContentType.IMAGE_JPEG, "testImage.jpg")
                .build();
        try {
            YrHttpRequest request = new YrHttpRequest();
            request.setPath("/form");
            request.setHttpMethod("POST");
            Headers multiValueHeaders = new Headers();
            multiValueHeaders.add(CONTENT_TYPE, multipartBinary.getContentType());
            multiValueHeaders.add(CONTENT_LENGTH, multipartBinary.getContentLength() + "");
            request.setMultiValueHeaders(multiValueHeaders);
            request.setBase64Encoded(true);
            request.setBody(Base64.getMimeEncoder().encodeToString(IOUtils.toByteArray(multipartBinary.getContent())));

            YrHttpServletRequest servletRequest = new YrHttpServletRequest(request);

            assertNotNull(servletRequest.getParts());
        } catch (IOException | ServletException e) {
            fail(e.getMessage());
        }
    }
}
