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

package com.yuanrong.m2s.springboot2.inputstream;

import com.yuanrong.m2s.runtime.api.FunctionContext;
import com.yuanrong.m2s.utils.StreamUtil;

import org.yuanrong.datasystem.DataSystemException;
import org.yuanrong.datasystem.stream.Consumer;
import org.yuanrong.datasystem.stream.Element;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * stream operation about data system
 *
 * @since 2024/7/16
 */
public class DataSystemInputStream extends InputStream {
    private static final Logger LOGGER = LoggerFactory.getLogger(DataSystemInputStream.class);
    private int position;
    private int limit;
    private byte[] byteArrayBuffer;
    private final Consumer consumer;
    private int readLength;
    private final int contentLength;
    private long lastReadTime = System.currentTimeMillis();
    private final String streamID;
    private final FunctionContext<?> context;

    private volatile boolean isClosed = false;

    public DataSystemInputStream(Consumer consumer, int contentLength,
                                 String streamID, FunctionContext<?> context) {
        this.consumer = consumer;
        this.contentLength = contentLength;
        this.readLength = 0;
        this.position = 0;
        this.limit = 0;
        this.streamID = streamID;
        this.context = context;
    }

    @Override
    public int read(byte[] b, int off, int len) throws IOException {
        if (isReadEnd()) {
            Arrays.fill(byteArrayBuffer, (byte) 0);
            return -1;
        }

        int bytesToRead = Math.min(len, limit - position);
        System.arraycopy(byteArrayBuffer, position, b, off, bytesToRead);
        position += bytesToRead;
        this.readLength += bytesToRead;
        return bytesToRead;
    }

    private boolean isReadEnd() throws IOException {
        if (this.readLength == this.contentLength) {
            return true;
        }

        if (lastReadTime != 0 && System.currentTimeMillis() - lastReadTime
                > context.getRunningTimeInSeconds() * 1000L) {
            throw new IOException(String.format(Locale.ROOT, "can not read data last %s second",
                    context.getRunningTimeInSeconds()));
        }

        if (position >= limit) {
            fetchDataIntoBuffer();
        }
        return false;
    }

    @Override
    public int read() throws IOException {
        if (isReadEnd()) {
            Arrays.fill(byteArrayBuffer, (byte) 0);
            return -1;
        }

        this.readLength += 1;
        return byteArrayBuffer[position++];
    }

    @Override
    public int read(byte[] b) throws IOException {
        return this.read(b, 0, b.length);
    }

    private void fetchDataIntoBuffer() {
        LOGGER.debug("start to execute receive of streamID {}", streamID);
        List<Element> elements = StreamUtil.retryReceive(StreamUtil.MAX_RETRY_COUNT, consumer, streamID);
        if (elements.size() != 0) {
            lastReadTime = System.currentTimeMillis();
        }
        LOGGER.debug("end to execute receive of streamID {} , elements.size() is {}", streamID, elements.size());

        int byteLen = 0;
        for (Element ele : elements) {
            byteLen += ele.getBuffer().remaining();
        }
        this.byteArrayBuffer = new byte[byteLen];
        int readByteLength = 0;
        ByteBuffer buffer;
        byte[] receiveBytes;
        for (Element ele : elements) {
            buffer = ele.getBuffer();
            int readSize = buffer.remaining();
            receiveBytes = new byte[readSize];
            buffer.get(receiveBytes);
            System.arraycopy(receiveBytes, 0, byteArrayBuffer, readByteLength, readSize);
            Arrays.fill(receiveBytes, (byte) 0);
            readByteLength += readSize;
            consumerAck(consumer, ele, streamID);
        }

        this.position = 0;
        this.limit = readByteLength;
    }

    /**
     * Use dataSystem api to send ack to dataSystem
     *
     * @param consumer subscribe consumer
     * @param ele the element has been consumed
     * @param streamID streamID
     * @throws DataSystemException DataSystemException
     */
    private void consumerAck(Consumer consumer, Element ele, String streamID)
            throws DataSystemException {
        try {
            LOGGER.debug("start to send ack of element id {}  streamID {}", ele.getId(), streamID);
            consumer.ack(ele.getId());
            LOGGER.debug("end to send ack of element id {}  streamID {}", ele.getId(), streamID);
        } catch (DataSystemException e) {
            if (!StreamUtil.isErrorNeedRetry(e.getErrorCode())) {
                throw e;
            }
            StreamUtil.retryAck(3, consumer, ele.getId(), streamID);
        }
    }

    @Override
    public void close() throws IOException {
        if (!isClosed) {
            super.close();
            StreamUtil.closeConsumerWithRetry(consumer, streamID);
            isClosed = true;
        }
    }
}
