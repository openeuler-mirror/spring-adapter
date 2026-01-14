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

import org.yuanrong.m2s.utils.StreamUtil;

import org.yuanrong.datasystem.DataSystemException;
import org.yuanrong.datasystem.stream.Producer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.ByteBuffer;

import javax.servlet.ServletOutputStream;
import javax.servlet.WriteListener;

/**
 * DataSystemOutputStream write date to data system
 *
 * @since 2024/7/16
 */
public class DataSystemOutputStream extends ServletOutputStream {
    private static final Logger LOGGER = LoggerFactory.getLogger(DataSystemOutputStream.class);
    private static final int SEND_SLICE_SIZE = 10 * 1024;

    private final Producer producer;
    private int dateSendLen;
    private final String streamID;
    private volatile boolean isClosed = false;

    DataSystemOutputStream(Producer producer, String streamID) {
        this.producer = producer;
        this.dateSendLen = 0;
        this.streamID = streamID;
    }

    @Override
    public void write(int b) throws IOException {
        ByteBuffer slicedBuffer = ByteBuffer.wrap(new byte[]{(byte) b});
        slicedBuffer.position(1);
        slicedBuffer.flip();
        try {
            LOGGER.debug("begin to send data of streamID {}", streamID);
            StreamUtil.sendWithRetry(producer, slicedBuffer, streamID);
        } catch (DataSystemException e) {
            LOGGER.error("send data to dataSystem exception of streamID {}", streamID, e);
            throw e;
        }
    }

    @Override
    public void write(byte[] b, int off, int len) throws IOException {
        int position = off;
        while (position < len) {
            int readLen = Math.min(len - position, SEND_SLICE_SIZE);
            ByteBuffer slicedBuffer = ByteBuffer.allocate(readLen);
            slicedBuffer.put(b, position, readLen);
            slicedBuffer.position(readLen);
            dateSendLen += readLen;
            slicedBuffer.flip();
            try {
                StreamUtil.sendWithRetry(producer, slicedBuffer, streamID);
            } catch (DataSystemException e) {
                LOGGER.error("send data to dataSystem exception of streamID {}", streamID, e);
                throw e;
            }
            position += SEND_SLICE_SIZE;
        }
    }

    @Override
    public void write(byte[] b) throws IOException {
        write(b, 0, b.length);
    }

    @Override
    public boolean isReady() {
        return false;
    }

    @Override
    public void setWriteListener(WriteListener writeListener) {

    }

    @Override
    public void close() throws IOException {
        // user code may execute response.getOutputStream().close(), m2s also close outputStream in recycle() function,
        // this may lead to outputStream close twice, we should avoid this happen
        if (!isClosed) {
            LOGGER.debug("dateSendLen is {} of streamID {}", this.dateSendLen, streamID);
            super.close();
            LOGGER.debug("begin to send eof of streamID {}", streamID);
            StreamUtil.sendStreamEndContent(producer, streamID);
            LOGGER.debug("end to send eof of streamID {}", streamID);
            closeResource();
            isClosed = true;
        }
    }

    /**
     * Close resource
     */
    private void closeResource() {
        StreamUtil.closeProducerWithRetry(producer, streamID);
    }
}
