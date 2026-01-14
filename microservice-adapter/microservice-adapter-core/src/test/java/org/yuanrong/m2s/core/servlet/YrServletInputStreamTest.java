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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.yuanrong.m2s.exception.FunctionRuntimeException;

import org.junit.Test;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.concurrent.atomic.AtomicBoolean;

import javax.servlet.ReadListener;

/**
 * YrServletInputStreamTest
 *
 * @since 2022/8/4
 */
public class YrServletInputStreamTest {
    @Test
    public void testRead() throws IOException {
        String testFilePath = this.getClass().getResource("/helloworld.txt").getPath();
        try (YrServletInputStream in = new YrServletInputStream(new FileInputStream(testFilePath))) {
            assertThat(in.isReady()).isTrue();
            assertThat(in.isFinished()).isFalse();
            byte[] buf = readAllData(in);
            assertThat(new String(buf, Charset.defaultCharset())).isEqualTo("hello world");
            assertThat(in.isReady()).isFalse();
            assertThat(in.isFinished()).isTrue();
        }
    }

    @Test
    public void testReadWithReadListener() throws IOException {
        AtomicBoolean hasRead = new AtomicBoolean(false);
        ReadListener listener = new ReadListener() {
            @Override
            public void onDataAvailable() throws IOException {
            }

            @Override
            public void onAllDataRead() throws IOException {
                hasRead.set(true);
            }

            @Override
            public void onError(Throwable throwable) {
            }
        };
        String testFilePath = this.getClass().getResource("/helloworld.txt").getPath();
        try (YrServletInputStream in = new YrServletInputStream(new FileInputStream(testFilePath))) {
            in.setReadListener(listener);
            assertThat(in.isReady()).isTrue();
            assertThat(in.isFinished()).isFalse();
            byte[] buf = readAllData(in);
            assertThat(new String(buf, Charset.defaultCharset())).isEqualTo("hello world");
            assertThat(in.isReady()).isFalse();
            assertThat(in.isFinished()).isTrue();

            // when all data has been read and isReady() invoked
            assertThat(hasRead).isTrue();
        }
    }

    @Test
    public void testReadWithReadListenerThrowIOException() throws IOException {
        ReadListener listener1 = new ReadListener() {
            @Override
            public void onDataAvailable() throws IOException {
                throw new IOException("bad");
            }

            @Override
            public void onAllDataRead() throws IOException {
            }

            @Override
            public void onError(Throwable throwable) {
            }
        };
        String testFilePath = this.getClass().getResource("/helloworld.txt").getPath();
        try (YrServletInputStream in = new YrServletInputStream(new FileInputStream(testFilePath))) {
            assertThatThrownBy(() -> in.setReadListener(listener1)).isInstanceOf(FunctionRuntimeException.class);
        }

        ReadListener listener2 = new ReadListener() {
            @Override
            public void onDataAvailable() throws IOException {
            }

            @Override
            public void onAllDataRead() throws IOException {
                throw new IOException("bad");
            }

            @Override
            public void onError(Throwable throwable) {
            }
        };
        try (YrServletInputStream in = new YrServletInputStream(new FileInputStream(testFilePath))) {
            in.setReadListener(listener2);
            readAllData(in);
            assertThatThrownBy(in::isReady).isInstanceOf(FunctionRuntimeException.class);
        }
    }

    private byte[] readAllData(YrServletInputStream in) throws IOException {
        byte[] buf = new byte[11];
        int index = 0;
        int ch;
        while ((ch = in.read()) != -1) {
            buf[index] = (byte) ch;
            index++;
        }
        return buf;
    }
}