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

package com.yuanrong.m2s.utils;

import org.yuanrong.datasystem.DataSystemException;
import org.yuanrong.datasystem.stream.Consumer;
import org.yuanrong.datasystem.stream.Element;
import org.yuanrong.datasystem.stream.Producer;
import org.yuanrong.datasystem.stream.StreamClient;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

/**
 * stream util
 *
 * @since 2024/7/13
 */
public class StreamUtil {
    private static final Logger LOGGER = LoggerFactory.getLogger(StreamUtil.class);

    /**
     * stream content type whitelist
     */
    public static final String STREAM_CONTENT_TYPE_WHITELIST = System.getenv("STREAM_CONTENT_TYPE_WHITELIST");

    /**
     * producer send stream page size
     */
    public static final int STREAM_PAGE_SIZE = 1024 * 1024;

    /**
     * out of memory error code
     */
    public static final int K_OUT_OF_MEMORY = 6;

    /**
     * try again
     */
    public static final int TRY_AGAIN = 19;

    /**
     * stream delete in progress
     */
    public static final int K_SC_STREAM_DELETE_IN_PROGRESS = 3007;

    /**
     * max retry count
     */
    public static final int MAX_RETRY_COUNT = 4;

    /**
     * zero sleep time
     */
    public static final long ZERO_SLEEP_TIME = 10L;

    /**
     * max query consumer sleep time
     */
    public static final int MAX_QUERY_CONSUMER_SLEEP_TIME = 3000;

    private static final String STREAM_END_TAG = "EOF";

    private static Set<String> streamContentTypeSet;

    static {
        streamContentTypeSet = resolveStreamContentTypeWhiteList();
    }

    /**
     * resolve StreamContentTypeWhiteList
     *
     * @return whiteSet
     */
    public static Set<String> resolveStreamContentTypeWhiteList() {
        Set<String> whiteSet = new HashSet<>();
        JsonObject contentTypeWhiteList;
        try {
            contentTypeWhiteList = new Gson().fromJson(STREAM_CONTENT_TYPE_WHITELIST, JsonObject.class);
        } catch (JsonSyntaxException e) {
            LOGGER.warn("failed to parse json string", e);
            return whiteSet;
        }
        if (contentTypeWhiteList != null) {
            for (Map.Entry<String, JsonElement> entry : contentTypeWhiteList.entrySet()) {
                whiteSet.add(entry.getKey());
            }
        }
        return whiteSet;
    }

    /**
     * Get stream client
     *
     * @return the ds stream client
     */
    public static StreamClient getStreamClient() {
        return StreamClientWrapper.getStreamClient();
    }

    /**
     * Retry execute function for three times when exception error code is K_OUT_OF_MEMORY
     *
     * @param retryCount retry count
     * @param consumer consumer
     * @param id id
     * @param streamID streamID
     * @throws DataSystemException DataSystemException
     */
    public static void retryAck(int retryCount, Consumer consumer, long id, String streamID)
            throws DataSystemException {
        DataSystemException lastException = null;
        boolean isNormalExit = false;
        for (int attempt = 0; attempt < retryCount; attempt++) {
            try {
                Thread.sleep((long) (attempt + 1) * 100);
                consumer.ack(id);
            } catch (DataSystemException e) {
                LOGGER.error("DataSystemException of streamID {} occurs: ", streamID, e);
                if (isErrorNeedRetry(e.getErrorCode())) {
                    LOGGER.error("Retry attempt {} failed, exception occurs", (attempt + 1));
                    lastException = e;
                    continue;
                }
                throw e;
            } catch (InterruptedException e) {
                LOGGER.warn("Thread sleep exception: ", e);
                continue;
            }
            isNormalExit = true;
            break;
        }

        if (!isNormalExit && lastException != null) {
            throw lastException;
        }
    }

    /**
     * isErrorNeedRetry to judge whether the error need to retry
     *
     * @param errorCode errorCode
     * @return boolean identify whether you need to retry
     */
    public static boolean isErrorNeedRetry(int errorCode) {
        return errorCode == K_OUT_OF_MEMORY || errorCode == TRY_AGAIN || errorCode == K_SC_STREAM_DELETE_IN_PROGRESS;
    }

    /**
     * Retry execute function for three times when exception error code is K_OUT_OF_MEMORY
     *
     * @param retryCount retry count
     * @param consumer consumer
     * @param streamID streamID
     * @return List<Element> the data received from data system
     * @throws DataSystemException DataSystemException
     */
    public static List<Element> retryReceive(int retryCount, Consumer consumer,
                                             String streamID)
            throws DataSystemException {
        List<Element> elements = retryOperation(retryCount, () -> consumer.receive(10, 10), streamID);
        return elements == null ? new ArrayList<>(0) : elements;
    }

    /**
     * Retry execute function for three times when exception error code is K_OUT_OF_MEMORY
     *
     * @param retryCount retry count
     * @param operation operation
     * @param streamID streamID
     * @return T the data
     * @throws DataSystemException DataSystemException
     */
    public static <T> T retryOperation(int retryCount, Supplier<T> operation, String streamID)
            throws DataSystemException {
        DataSystemException lastException = null;
        boolean isNormalExit = false;
        T result = null;

        for (int attempt = 0; attempt < retryCount; attempt++) {
            try {
                Thread.sleep((long) attempt * 1000);
                result = operation.get();
                isNormalExit = true;
                break;  // Exit retry loop on successful execution
            } catch (DataSystemException e) {
                LOGGER.error("e.getErrorCode is {}, DataSystemException of streamID {} occurs: ", e.getErrorCode(),
                        streamID, e);
                if (isErrorNeedRetry(e.getErrorCode())) {
                    LOGGER.error("Retry attempt {} of streamID {} failed, exception occurs", (attempt + 1), streamID);
                    lastException = e;
                } else {
                    throw e;  // Throw if exception is not retryable
                }
            } catch (InterruptedException ex) {
                LOGGER.warn("Thread sleep exception: ", ex);
            }
        }

        if (!isNormalExit && lastException != null) {
            throw lastException;  // Throw the last captured exception if retries are exhausted
        }

        return result;  // Return the result of the operation if successful
    }

    /**
     * isStream to judge by contentType whether is stream
     *
     * @param contentType content type
     * @return boolean true or false
     */
    public static boolean isStream(String contentType) {
        if (StringUtils.isEmpty(contentType)) {
            LOGGER.warn("contentType is empty");
            return false;
        }
        if (StringUtils.isEmpty(STREAM_CONTENT_TYPE_WHITELIST)) {
            LOGGER.warn("env STREAM_CONTENT_TYPE_WHITELIST is empty");
            return false;
        }
        if (streamContentTypeSet == null || streamContentTypeSet.isEmpty()) {
            LOGGER.warn("streamContentTypeSet is empty");
            return false;
        }
        // response contentType is like "application/octet-stream; charset=UTF-8"
        String[] contentTypeArray = contentType.split(";");
        if (contentTypeArray.length < 1) {
            LOGGER.warn("response content type format is not correct");
            return false;
        }
        return streamContentTypeSet.contains(contentTypeArray[0].trim());
    }

    /**
     * sendStreamEndContent send stream end content to datasystem
     *
     * @param respProducer producer
     * @param streamID streamID
     * @throws DataSystemException DataSystemException
     */
    public static void sendStreamEndContent(Producer respProducer, String streamID) throws DataSystemException {
        byte[] eof = STREAM_END_TAG.getBytes(StandardCharsets.UTF_8);
        ByteBuffer endBuffer = ByteBuffer.allocate(eof.length);
        endBuffer.put(eof, 0, eof.length);
        endBuffer.position(eof.length);
        endBuffer.flip();
        sendWithRetry(respProducer, endBuffer, streamID);
    }

    /**
     * Send data to datasystem, if occurs out of memory exception, retry three times
     *
     * @param respProducer producer
     * @param slicedBuffer slice buffer
     * @param streamID streamID
     * @throws DataSystemException dataSystemException
     */
    public static void sendWithRetry(Producer respProducer, ByteBuffer slicedBuffer, String streamID)
            throws DataSystemException {
        try {
            respProducer.send(slicedBuffer, 60000);
        } catch (DataSystemException e) {
            LOGGER.error("e.getErrorCode is {}, DataSystemException of streamID {} occurs: ", e.getErrorCode(),
                    streamID, e);
            if (isErrorNeedRetry(e.getErrorCode())) {
                retry(MAX_RETRY_COUNT, respProducer::send, slicedBuffer, streamID);
            }
            throw e;
        }
    }

    /**
     * Retry execute function for three times when exception error code is K_OUT_OF_MEMORY
     *
     * @param retryCount retry count
     * @param operation the function to be executed
     * @param param function param
     * @param streamID streamID
     * @throws DataSystemException DataSystemException
     */
    public static <T> void retry(int retryCount, java.util.function.Consumer<T> operation, T param, String streamID)
            throws DataSystemException {
        retryOperation(retryCount, () -> {
            operation.accept(param);
            return null;  // Return null because Consumer doesn't return a value
        }, streamID);
    }

    /**
     * closeConsumer close consumer
     *
     * @param consumer consumer
     * @param streamID streamID
     */
    public static void closeConsumerWithRetry(Consumer consumer, String streamID) {
        LOGGER.debug("start to close consumer of streamID {}", SecurityUtils.replaceCrlf(streamID));
        try {
            if (consumer != null) {
                consumer.close();
            }
        } catch (DataSystemException ex) {
            LOGGER.error("failed to close resource of streamID {}, {}", SecurityUtils.replaceCrlf(streamID),
                    SecurityUtils.removeCrlf(Arrays.toString(ex.getStackTrace())));
            if (isErrorNeedRetry(ex.getErrorCode())) {
                retryOperation(MAX_RETRY_COUNT, () -> {
                    consumer.close();
                    return null;
                }, streamID);
            }
        }
    }

    /**
     * closeProducer close producer
     *
     * @param producer producer
     * @param streamID streamID
     */
    public static void closeProducerWithRetry(Producer producer, String streamID) {
        LOGGER.debug("start to close producer of streamID {}", SecurityUtils.replaceCrlf(streamID));
        try {
            if (producer != null) {
                producer.close();
            }
        } catch (DataSystemException ex) {
            LOGGER.error("failed to close resource of streamID {}, {}", SecurityUtils.replaceCrlf(streamID),
                    SecurityUtils.removeCrlf(Arrays.toString(ex.getStackTrace())));
            if (isErrorNeedRetry(ex.getErrorCode())) {
                retryOperation(MAX_RETRY_COUNT, () -> {
                    producer.close();
                    return null;
                }, streamID);
            }
            throw ex;
        }
    }
}
