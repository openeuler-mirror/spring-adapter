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
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static com.yuanrong.m2s.utils.StreamUtil.*;

@RunWith(PowerMockRunner.class)
@PrepareForTest({System.class})
@SuppressStaticInitializationFor("org.yuanrong.datasystemstreamcache.StreamClient")
public class StreamUtilTest {
    @Test
    public void testRetryAck() throws Exception {
        // case1, throw DataSystemException
        Consumer consumerMock = ComsumerMock.getMockConsumer();
        StreamClient streamClientMock = Mockito.mock(StreamClient.class);
        PowerMockito.when(streamClientMock.subscribe(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(consumerMock);
        int retryCount = 3;
        DataSystemException ex = Assert.assertThrows(DataSystemException.class, ()-> retryAck(retryCount, consumerMock, 1, "111"));
        Assert.assertTrue(ex.getMessage().contains("error"));
    }

    @Test
    public void testReceiveDataWithRetry() throws Exception {
        // case1, no exception, no need retry
        // consumerMock receive got content 123456
        Consumer consumerMock = ComsumerMock.getMockConsumer();
        List<Element> list = retryReceive(3, consumerMock, "111");
        byte[] byteArray = new byte[6];
        list.get(0).getBuffer().get(byteArray);
        Assert.assertArrayEquals(byteArray, "123456".getBytes());
    }

    @Test
    public void testIsStream() throws Exception {
        // case1, contentType is empty
        String contentType = "";
        boolean result = isStream(contentType);
        Assert.assertFalse(result);

        // case2, env STREAM_CONTENT_TYPE_WHITELIST is empty
        contentType = "application/json";
        result = isStream(contentType);
        Assert.assertFalse(result);

        // case3, streamContentTypeSet is empty
        Field envContentTypeWhiteList = StreamUtil.class.getDeclaredField("STREAM_CONTENT_TYPE_WHITELIST");
        envContentTypeWhiteList.setAccessible(true);
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(envContentTypeWhiteList, envContentTypeWhiteList.getModifiers() & ~java.lang.reflect.Modifier.FINAL);
        envContentTypeWhiteList.set("STREAM_CONTENT_TYPE_WHITELIST", "{\"application/octet-stream\":true,\"application/x-www-form-urlencoded\":true}");
        contentType = "application/json";
        result = isStream(contentType);
        Assert.assertFalse(result);

        // case4, application/json is not stream
        contentType = "application/json";
        Field streamContentTypeSetFile = StreamUtil.class.getDeclaredField("streamContentTypeSet");
        streamContentTypeSetFile.setAccessible(true);
        Set<String> streamContentTypeSetMock = new HashSet<>();
        streamContentTypeSetMock.add("application/octet-stream");
        streamContentTypeSetFile.set("streamContentTypeSet", streamContentTypeSetMock);
        result = StreamUtil.isStream(contentType);
        Assert.assertFalse(result);

        // case5, application/octet-stream is not stream
        contentType = "application/octet-stream";
        result = StreamUtil.isStream(contentType);
        Assert.assertTrue(result);
    }

    @Test
    public void testResolveStreamContentTypeWhiteList() throws Exception {
        Field envContentTypeWhiteList = StreamUtil.class.getDeclaredField("STREAM_CONTENT_TYPE_WHITELIST");
        envContentTypeWhiteList.setAccessible(true);
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(envContentTypeWhiteList, envContentTypeWhiteList.getModifiers() & ~java.lang.reflect.Modifier.FINAL);
        envContentTypeWhiteList.set("STREAM_CONTENT_TYPE_WHITELIST", "{\"application/octet-stream\":true,\"application/x-www-form-urlencoded\":true}");
        Set<String> result = resolveStreamContentTypeWhiteList();
        assert result != null;
        Assert.assertEquals(2, result.size());
        Assert.assertTrue(result.contains("application/octet-stream"));
        Assert.assertTrue(result.contains("application/x-www-form-urlencoded"));
    }

    @Test
    public void testSendWithRetry() throws Exception {
        // case1, no exception, no need retry
        // consumerMock receive got content 123456
        Producer producer = PowerMockito.mock(Producer.class);
        sendWithRetry(producer, ByteBuffer.wrap("test".getBytes()), "111");
        Mockito.verify(producer, Mockito.times(1)).send(Mockito.any(), Mockito.anyInt());


        // case2, retry three times
        // consumerMock receive got content 123456
        ProducerMock producerMock = new ProducerMock();
        DataSystemException e = (DataSystemException) Assert.assertThrows(DataSystemException.class, () ->sendWithRetry(producerMock, ByteBuffer.wrap("test".getBytes()), "111"));
        Assert.assertEquals(5, producerMock.invokeCount);
        Assert.assertEquals("error", e.getMessage());
    }

    @Test
    public void testRetry() throws Exception {
        // case1, retry three times
        // consumerMock receive got content 123456
        ProducerMock producerMock = new ProducerMock();
        DataSystemException e = (DataSystemException) Assert.assertThrows(DataSystemException.class, () ->retry(3, producerMock::send, ByteBuffer.wrap("test".getBytes()), "111"));
        Assert.assertEquals(3, producerMock.invokeCount);
        Assert.assertEquals("error", e.getMessage());
    }

    @Test
    public void testIsErrorNeedRetry() throws Exception {
        // case1, func return true
        DataSystemException e = new DataSystemException(6, "error");
        boolean result = StreamUtil.isErrorNeedRetry(e.getErrorCode());
        Assert.assertTrue(result);

        // case2, func return false
        e = new DataSystemException(20, "error");
        result = StreamUtil.isErrorNeedRetry(e.getErrorCode());
        Assert.assertFalse(result);

        // case2, errorCode is 19
        e = new DataSystemException(19, "error");
        result = StreamUtil.isErrorNeedRetry(e.getErrorCode());
        Assert.assertTrue(result);
    }
}
