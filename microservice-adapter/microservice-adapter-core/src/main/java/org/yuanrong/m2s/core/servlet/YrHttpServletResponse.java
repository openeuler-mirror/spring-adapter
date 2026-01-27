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

import org.yuanrong.services.runtime.Context;
import org.yuanrong.services.runtime.ContextHolder;
import org.yuanrong.m2s.core.constants.HttpHeaderConstant;
import org.yuanrong.m2s.core.util.AutoCloseableUtil;
import org.yuanrong.m2s.core.util.HttpHeaderParseUtil;
import org.yuanrong.m2s.exception.FunctionRuntimeException;
import org.yuanrong.m2s.model.Headers;
import org.yuanrong.m2s.runtime.api.FunctionContext;
import org.yuanrong.m2s.utils.SecurityUtils;
import org.yuanrong.m2s.utils.StreamUtil;

import org.yuanrong.datasystem.DataSystemException;
import org.yuanrong.datasystem.stream.Producer;
import org.yuanrong.datasystem.stream.StreamClient;
import com.google.gson.Gson;

import lombok.Getter;
import lombok.Setter;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.UnsupportedEncodingException;
import java.io.Writer;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;

import javax.servlet.DispatcherType;
import javax.servlet.ServletOutputStream;
import javax.servlet.WriteListener;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * YuanRong HttpServletResponse
 *
 * @since 2021/12/21
 */
public class YrHttpServletResponse implements HttpServletResponse {
    private static final Logger LOGGER = LoggerFactory.getLogger(YrHttpServletResponse.class);

    private static final int MAX_STREAM_SIZE = 100 * 1024 * 1024;

    private final YrServletOutputStream servletOutputStream = new YrServletOutputStream();

    private Headers headers = new Headers();

    private int statusCode;

    @Getter
    private String statusMsg;

    @Setter
    @Getter
    private String body;

    private String encoding;

    private YrPrintWriter writer;

    private ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

    private final CountDownLatch latch;

    private final HttpServletRequest req;

    private boolean isCommitted = false;

    private Producer producer;

    private FunctionContext<?> context;

    private DataSystemOutputStream dataSystemOutputStream;

    private String streamID;

    /**
     * Constructor with HttpServletRequest and CountDownLatch
     *
     * @param req HttpServletRequest
     * @param latch CountDownLatch
     */
    public YrHttpServletResponse(HttpServletRequest req, CountDownLatch latch) {
        this(req, latch, null);
    }

    /**
     * Constructor with HttpServletRequest, CountDownLatch and FunctionContext
     *
     * @param req HttpServletRequest
     * @param latch CountDownLatch
     * @param context FunctionContext
     */
    public YrHttpServletResponse(HttpServletRequest req, CountDownLatch latch, FunctionContext<?> context) {
        this.latch = latch;
        encoding = StandardCharsets.UTF_8.name();
        this.req = req;
        statusCode = 0;
        // Content-Language should have a default value
        setHeader(HttpHeaderConstant.CONTENT_LANGUAGE, Locale.getDefault().getLanguage(), false);
        this.context = context;
    }

    /**
     * Release all object references.
     */
    public void recycle() {
        List<AutoCloseable> closeableList = new ArrayList<>();
        closeableList.add(this.outputStream);
        closeableList.add(this.getOutputStream());
        closeableList.add(this.getWriter());
        AutoCloseableUtil.close(closeableList);
    }

    @Override
    public void addCookie(Cookie cookie) {
        if (req != null && req.getDispatcherType() == DispatcherType.INCLUDE && isCommitted()) {
            throw new IllegalStateException("Cannot add cookies for include request when response is committed");
        }

        String cookieValue = HttpHeaderParseUtil.buildHeaderCookieValue(cookie);
        addHeader(HttpHeaderConstant.SET_COOKIE, cookieValue);
    }

    @Override
    public boolean containsHeader(String name) {
        return headers.containsKey(name);
    }

    @Override
    public String encodeURL(String url) {
        return url;
    }

    @Override
    public String encodeRedirectURL(String url) {
        return url;
    }

    @Override
    @Deprecated
    public String encodeUrl(String url) {
        return encodeURL(url);
    }

    @Override
    @Deprecated
    public String encodeRedirectUrl(String url) {
        return encodeRedirectURL(url);
    }

    @Override
    public void sendError(int sc, String msg) throws IOException {
        setStatus(sc, msg);
        flushBuffer();
    }

    @Override
    public void sendError(int sc) throws IOException {
        setStatus(sc);
        flushBuffer();
    }

    @Override
    public void sendRedirect(String location) throws IOException {
        setStatus(SC_MOVED_TEMPORARILY);
        addHeader(HttpHeaderConstant.LOCATION, SecurityUtils.removeCrlf(location));
        flushBuffer();
    }

    @Override
    public void setDateHeader(String name, long date) {
        if (canNotSetHeader()) {
            return;
        }
        Date respDate = new Date();
        respDate.setTime(date);
        SimpleDateFormat sdf = new SimpleDateFormat(HttpHeaderConstant.DATE_PATTERN_HEADER);
        setHeader(name, sdf.format(respDate));
    }

    @Override
    public void addDateHeader(String name, long date) {
        if (canNotSetHeader()) {
            return;
        }
        Date respDate = new Date();
        respDate.setTime(date);
        SimpleDateFormat sdf = new SimpleDateFormat(HttpHeaderConstant.DATE_PATTERN_HEADER);
        addHeader(name, sdf.format(respDate));
    }

    @Override
    public void setHeader(String name, String value) {
        setHeader(name, value, true);
    }

    @Override
    public void addHeader(String name, String value) {
        if (HttpHeaderConstant.CONTENT_TYPE.equalsIgnoreCase(name)) {
            setContentType(value);
        } else {
            setHeader(name, value, false);
        }
    }

    @Override
    public void setIntHeader(String name, int value) {
        setHeader(name, String.valueOf(value));
    }

    @Override
    public void addIntHeader(String name, int value) {
        addHeader(name, String.valueOf(value));
    }

    @Override
    public void setStatus(int sc, String sm) {
        if (canNotSetHeader()) {
            return;
        }
        statusCode = sc;
        statusMsg = sm;
    }

    @Override
    public int getStatus() {
        return (statusCode <= 0 ? SC_OK : statusCode);
    }

    @Override
    public void setStatus(int sc) {
        setStatus(sc, "");
    }

    @Override
    public String getHeader(String name) {
        return headers.getFirst(name);
    }

    @Override
    public Collection<String> getHeaders(String name) {
        if (headers.get(name) == null) {
            return new ArrayList<>();
        }
        return headers.get(name);
    }

    @Override
    public Collection<String> getHeaderNames() {
        return headers.keySet();
    }

    @Override
    public String getCharacterEncoding() {
        if (this.encoding != null) {
            return this.encoding;
        }
        return HttpHeaderParseUtil.getCharsetOfContentType(getContentType()).orElseGet(StandardCharsets.UTF_8::name);
    }

    @Override
    public void setCharacterEncoding(String charset) {
        if (canNotSetHeader()) {
            return;
        }
        this.encoding = charset.toUpperCase(Locale.getDefault());
        String contentType = headers.getFirst(HttpHeaderConstant.CONTENT_TYPE);
        if (contentType != null) {
            setContentType(contentType);
        }
    }

    @Override
    public String getContentType() {
        return getHeader(HttpHeaderConstant.CONTENT_TYPE);
    }

    @Override
    public void setContentType(String type) {
        if (canNotSetHeader() || type == null) {
            return;
        }
        String contentType = type;
        int charsetPos = HttpHeaderParseUtil.getCharsetIdx(contentType);
        if (charsetPos > -1) {
            int start = charsetPos + HttpHeaderConstant.CHARSET_CONSTANT.length() + 1;
            // type/subtype *( ; parameter=value ), split character not space
            int end = contentType.indexOf(';', start);
            if (end == -1) {
                end = type.length();
            }
            encoding = contentType.substring(start, end).toUpperCase(Locale.getDefault());
            contentType = contentType.split(HttpHeaderConstant.HEADER_SEPARATOR_SEMICOLON)[0];
        }
        setHeader(HttpHeaderConstant.CONTENT_TYPE, contentType);
    }

    /**
     * Handle write back to dataSystem when in stream scene
     *
     * @throws DataSystemException dataSystemException
     * @throws FunctionRuntimeException functionRuntimeException
     */
    private void handleStreamWhenResponse() throws DataSystemException, FunctionRuntimeException {
        try {
            writeDataToDataSystem();
        } catch (DataSystemException | FunctionRuntimeException e) {
            LOGGER.error("DataSystemException occurs: {}", SecurityUtils.replaceCrlf(e.getMessage()));
            throw e;
        }
    }

    private void writeDataToDataSystem() throws DataSystemException, FunctionRuntimeException {
        Producer streamProducer = null;
        Producer respProducer = null;
        StreamClient client = null;
        String respStreamName = null;
        try {
            LOGGER.debug("start to create stream client");
            client = StreamUtil.getStreamClient();
            LOGGER.debug("end to create stream client");

            // first time write to dataSystem, send info about requestID, nextStreamName, responseHeader
            String frontendStreamName = context.getFrontendResponseStreamName();
            respStreamName = context.getRespStreamName();
            LOGGER.debug("start to create producer of streamID {}", SecurityUtils.replaceCrlf(frontendStreamName));
            streamProducer = client.createProducer(frontendStreamName, 0, StreamUtil.STREAM_PAGE_SIZE, MAX_STREAM_SIZE,
                true);
            LOGGER.debug("end to create producer of streamID {}", SecurityUtils.replaceCrlf(frontendStreamName));

            checkConsumerCount(client, frontendStreamName);

            DataTransferEntity dataTransferEntity = new DataTransferEntity(context.getTraceID(), respStreamName,
                this.getResponseHeaders(), this.getStatus(), getTenantID());
            String writeBackContent = new Gson().toJson(dataTransferEntity);
            ByteBuffer buffer = ByteBuffer.wrap(writeBackContent.getBytes(StandardCharsets.UTF_8));
            StreamUtil.sendWithRetry(streamProducer, buffer, streamID);

            // second time write to dataSystem
            respProducer = client.createProducer(respStreamName, 0, StreamUtil.STREAM_PAGE_SIZE, MAX_STREAM_SIZE, true);
            checkConsumerCount(client, respStreamName);
        } finally {
            this.setProducer(respProducer);
            this.setStreamID(respStreamName);
            // close streamProducer after use because streamProducer will not be used again
            StreamUtil.closeProducerWithRetry(streamProducer, streamID);
        }
    }

    private String getTenantID() {
        Context ctx = ContextHolder.getContext();
        if (ctx != null) {
            return ctx.getProjectID();
        }
        return "";
    }

    /**
     * check consumer count
     *
     * @param streamClient stream client to interaction with datasystem
     * @param streamName stream name
     * @throws DataSystemException DataSystemException
     */
    private void checkConsumerCount(StreamClient streamClient, String streamName) throws DataSystemException {
        long consumerCount = streamClient.queryGlobalConsumerNum(streamName);
        int i = 0;
        while (i * StreamUtil.ZERO_SLEEP_TIME < StreamUtil.MAX_QUERY_CONSUMER_SLEEP_TIME) {
            try {
                Thread.sleep(StreamUtil.ZERO_SLEEP_TIME);
            } catch (InterruptedException e) {
                LOGGER.warn("Thread sleep exception: ", e);
            }
            LOGGER.debug("start to query consumer count of streamID {}", streamName);
            consumerCount = streamClient.queryGlobalConsumerNum(streamName);
            LOGGER.debug("end to query consumer count of streamID {}", streamName);
            if (consumerCount > 0) {
                break;
            }
            i++;
        }

        if (consumerCount == 0) {
            throw new DataSystemException(
                "query timeout 3000 ms, consumer count of stream " + streamName + " is still zero");
        }
    }

    @Override
    public ServletOutputStream getOutputStream() {
        return this.servletOutputStream;
    }

    private DataSystemOutputStream getDataSystemOutputStream() {
        if (dataSystemOutputStream != null) {
            return dataSystemOutputStream;
        }

        handleStreamWhenResponse();
        dataSystemOutputStream = new DataSystemOutputStream(producer, streamID);
        return dataSystemOutputStream;
    }

    /**
     * Get response body bytes
     *
     * @return response body bytes
     */
    public byte[] getResponseBodyBytes() {
        if (outputStream != null) {
            return outputStream.toByteArray();
        }
        return new byte[0];
    }

    /**
     * Get response headers
     *
     * @return response headers
     */
    public Headers getResponseHeaders() {
        return headers;
    }

    @Override
    public PrintWriter getWriter() {
        if (this.writer == null) {
            if (StringUtils.isBlank(this.getCharacterEncoding())) {
                this.writer = new YrPrintWriter(new OutputStreamWriter(outputStream, StandardCharsets.UTF_8));
            } else {
                try {
                    this.writer = new YrPrintWriter(new OutputStreamWriter(outputStream, getCharacterEncoding()));
                } catch (UnsupportedEncodingException e) {
                    throw new FunctionRuntimeException(e.getMessage(), e);
                }
            }
        }
        return this.writer;
    }

    /**
     * Mark the writer doesn't accept any character more
     */
    public void finish() {
        PrintWriter printWriter = this.getWriter();
        if (printWriter instanceof YrPrintWriter) {
            ((YrPrintWriter) printWriter).setHasSuspended(true);
        }
    }

    @Override
    public void setContentLength(int contentLength) {
        setHeader(HttpHeaderConstant.CONTENT_LENGTH, String.valueOf(contentLength));
    }

    @Override
    public void setContentLengthLong(long contentLengthLong) {
        setHeader(HttpHeaderConstant.CONTENT_LENGTH, String.valueOf(contentLengthLong));
    }

    @Override
    public int getBufferSize() {
        return outputStream.size();
    }

    @Override
    public void setBufferSize(int bufferSize) {
        outputStream = new ByteArrayOutputStream(bufferSize);
    }

    @Override
    public void flushBuffer() throws IOException {
        if (writer != null) {
            writer.flush();
        }
        String charset = this.encoding;
        if (charset == null) {
            charset = HttpHeaderParseUtil.getCharsetOfContentType(getContentType()).orElseGet(
                StandardCharsets.UTF_8::name);
        }
        body = outputStream.toString(charset);
        LOGGER.debug("Response buffer flushed with {} bytes, latch={}", body.length(), latch.getCount());
        isCommitted = true;
        latch.countDown();
    }

    @Override
    public void resetBuffer() {
        outputStream = new ByteArrayOutputStream();
        writer = null;
    }

    @Override
    public boolean isCommitted() {
        return isCommitted;
    }

    @Override
    public void reset() {
        headers = new Headers();
        body = null;
        writer = null;
        outputStream = new ByteArrayOutputStream();
    }

    @Override
    public Locale getLocale() {
        return new Locale(getHeader(HttpHeaderConstant.CONTENT_LANGUAGE));
    }

    @Override
    public void setLocale(Locale locale) {
        setHeader(HttpHeaderConstant.CONTENT_LANGUAGE, locale.getLanguage());
    }

    private void setHeader(String key, String value, boolean isOverwrite) {
        if (canNotSetHeader()) {
            return;
        }
        List<String> values = headers.get(key);
        if (isOverwrite || values == null) {
            values = new ArrayList<>();
        }
        values.add(value);
        headers.put(key, values);
    }

    private boolean canNotSetHeader() {
        return req != null && req.getDispatcherType() == DispatcherType.INCLUDE;
    }

    @Override
    public String toString() {
        return "YrHttpServletResponse{" + "headers=" + headers + ", statusCode=" + statusCode + ", statusMsg='"
            + statusMsg + '\'' + ", respBody='" + body + '\'' + ", encoding='" + encoding + '\'' + ", isCommitted="
            + isCommitted + '}';
    }

    private class YrServletOutputStream extends ServletOutputStream {
        private WriteListener listener;

        private boolean streamEnable = true;

        @Override
        public boolean isReady() {
            return true;
        }

        @Override
        public void setWriteListener(WriteListener writeListener) {
            if (writeListener == null) {
                return;
            }
            try {
                writeListener.onWritePossible();
            } catch (IOException e) {
                LOGGER.error("Failed to notify listener writable", e);
            }
            listener = writeListener;
        }

        @Override
        public void write(int b) {
            try {
                if (!streamEnable) {
                    outputStream.write(b);
                    return;
                }
                if (dataSystemOutputStream != null) {
                    dataSystemOutputStream.write(b);
                    return;
                }
                if (StreamUtil.isStream(getContentType())) {
                    LOGGER.debug("start stream write int");
                    getDataSystemOutputStream();
                    dataSystemOutputStream.write(b);
                    return;
                }
                streamEnable = false;
                outputStream.write(b);
            } catch (Exception ex) {
                LOGGER.error("failed to write to output stream", ex);
                invokeListener(ex);
            }
        }

        @Override
        public void write(byte[] bt) {
            try {
                if (!streamEnable) {
                    outputStream.write(bt);
                    return;
                }
                if (dataSystemOutputStream != null) {
                    dataSystemOutputStream.write(bt);
                    return;
                }
                if (StreamUtil.isStream(getContentType())) {
                    LOGGER.debug("start stream write byte[]");
                    getDataSystemOutputStream();
                    dataSystemOutputStream.write(bt);
                    return;
                }
                streamEnable = false;
                outputStream.write(bt);
            } catch (Exception ex) {
                LOGGER.error("failed to write to output stream", ex);
                invokeListener(ex);
            }
        }

        @Override
        public void write(byte[] bt, int off, int len) {
            try {
                if (!streamEnable) {
                    outputStream.write(bt, off, len);
                    return;
                }
                if (dataSystemOutputStream != null) {
                    dataSystemOutputStream.write(bt, off, len);
                    return;
                }
                if (StreamUtil.isStream(getContentType())) {
                    getDataSystemOutputStream();
                    dataSystemOutputStream.write(bt, off, len);
                    return;
                }
                streamEnable = false;
                outputStream.write(bt, off, len);
            } catch (Exception ex) {
                LOGGER.error("Failed to write output stream", ex);
                invokeListener(ex);
            }
        }

        private void invokeListener(Exception ex) {
            if (listener == null) {
                return;
            }
            listener.onError(ex);
        }

        @Override
        public void close() throws IOException {
            super.close();
            if (dataSystemOutputStream != null) {
                dataSystemOutputStream.close();
                isCommitted = true;
                latch.countDown();
            } else {
                flushBuffer();
            }
        }
    }

    private static class YrPrintWriter extends PrintWriter {
        /**
         * Suspended flag. All output bytes will be dropped if this is true.
         */
        private volatile boolean hasSuspended = false;

        public YrPrintWriter(Writer out) {
            super(out);
        }

        public void setHasSuspended(boolean hasSuspended) {
            this.hasSuspended = hasSuspended;
        }

        /**
         * Writes a single character.
         *
         * @param aChar int specifying a character to be written.
         */
        public void write(int aChar) {
            if (hasSuspended) {
                return;
            }
            super.write(aChar);
        }

        /**
         * Writes A Portion of an array of characters.
         *
         * @param buf Array of characters
         * @param off Offset from which to start writing characters
         * @param len Number of characters to write
         */
        public void write(char[] buf, int off, int len) {
            if (hasSuspended) {
                return;
            }
            super.write(buf, off, len);
        }

        /**
         * Writes an array of characters. This method cannot be inherited from the
         * Writer class because it must suppress I/O exceptions.
         *
         * @param buf Array of characters to be written
         */
        public void write(char[] buf) {
            if (hasSuspended) {
                return;
            }
            super.write(buf);
        }

        /**
         * Writes a portion of a string.
         *
         * @param str A String
         * @param off Offset from which to start writing characters
         * @param len Number of characters to write
         */
        public void write(String str, int off, int len) {
            if (hasSuspended) {
                return;
            }
            super.write(str, off, len);
        }

        /**
         * Writes a string. This method cannot be inherited from the Writer class
         * because it must suppress I/O exceptions.
         *
         * @param str String to be written
         */
        public void write(String str) {
            if (hasSuspended) {
                return;
            }
            super.write(str);
        }
    }

    private void setProducer(Producer producer) {
        this.producer = producer;
    }

    private void setStreamID(String streamID) {
        this.streamID = streamID;
    }
}
