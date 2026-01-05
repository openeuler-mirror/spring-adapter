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

package com.yuanrong.m2s.core.servlet;

import com.yuanrong.m2s.exception.FunctionRuntimeException;
import com.yuanrong.m2s.utils.SecurityUtils;

import lombok.Getter;

import org.apache.commons.io.input.NullInputStream;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import javax.servlet.ReadListener;
import javax.servlet.ServletInputStream;

/**
 * YuanRong ServletInputStream
 *
 * @since 2021/12/21
 */
public class YrServletInputStream extends ServletInputStream {
    private static final Logger LOGGER = LoggerFactory.getLogger(YrServletInputStream.class);

    @Getter
    private final InputStream bodyStream;

    private ReadListener listener;

    private boolean finished;

    public YrServletInputStream(InputStream stream) {
        finished = false;
        this.bodyStream = stream;
    }

    public YrServletInputStream(String body, boolean isBase64Encoded, String characterEncoding) {
        if (body == null) {
            this.bodyStream = new NullInputStream(0, false, false);
            return;
        }
        byte[] bodyBytes;
        if (isBase64Encoded) {
            bodyBytes = Base64.getMimeDecoder().decode(body);
        } else {
            if (StringUtils.isBlank(characterEncoding)) {
                LOGGER.debug("getCharacterEncoding is null, use default");
                bodyBytes = stringToBytes(body, StandardCharsets.UTF_8.name());
            } else {
                bodyBytes = stringToBytes(body, characterEncoding);
            }
        }
        this.bodyStream = new ByteArrayInputStream(bodyBytes);
    }

    private byte[] stringToBytes(String body, String characterEncoding) {
        try {
            return body.getBytes(characterEncoding);
        } catch (UnsupportedEncodingException e) {
            LOGGER.error("Could not read request with character encoding: {}",
                SecurityUtils.replaceCrlf(characterEncoding), e);
            return body.getBytes(StandardCharsets.UTF_8);
        }
    }

    @Override
    public boolean isFinished() {
        return finished;
    }

    @Override
    public boolean isReady() {
        if (listener == null) {
            return !isFinished();
        }
        if (isFinished()) {
            try {
                listener.onAllDataRead();
            } catch (IOException e) {
                LOGGER.error("Failed to notify listeners that input stream data is ready", e);
                throw new FunctionRuntimeException(e);
            }
        }
        return !finished;
    }

    @Override
    public void setReadListener(ReadListener readListener) {
        if (readListener == null) {
            throw new NullPointerException("readListener is null");
        }
        listener = readListener;
        try {
            listener.onDataAvailable();
        } catch (IOException e) {
            LOGGER.error("Failed to notify listeners that data is available", e);
            throw new FunctionRuntimeException(e);
        }
    }

    @Override
    public int read() throws IOException {
        if (!isStreamReadable()) {
            return -1;
        }
        int readByte = bodyStream.read();
        if (readByte == -1) {
            finished = true;
        }
        return readByte;
    }

    @Override
    public int read(byte[] bytes) throws IOException {
        if (!isStreamReadable()) {
            return -1;
        }
        int readByte = bodyStream.read(bytes);
        if (readByte == -1) {
            finished = true;
        }
        return readByte;
    }

    @Override
    public int read(byte[] bytes, int off, int len) throws IOException {
        if (!isStreamReadable()) {
            return -1;
        }
        int readByte = bodyStream.read(bytes, off, len);
        if (readByte == -1) {
            finished = true;
        }
        return readByte;
    }

    @Override
    public void close() throws IOException {
        super.close();
        if (isStreamReadable()) {
            bodyStream.close();
        }
    }

    private boolean isStreamReadable() {
        return bodyStream != null && !(bodyStream instanceof NullInputStream);
    }
}
