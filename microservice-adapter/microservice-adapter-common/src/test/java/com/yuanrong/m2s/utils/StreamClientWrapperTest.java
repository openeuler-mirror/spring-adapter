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

import com.services.runtime.Context;
import com.services.runtime.ContextHolder;

import org.yuanrong.datasystem.stream.StreamClient;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.Timer;

@RunWith(PowerMockRunner.class)
@PrepareForTest({ContextHolder.class, StreamClientWrapper.class})
@SuppressStaticInitializationFor("com.datasystem.streamcache.StreamClient")
public class StreamClientWrapperTest {
    @Test
    public void testGetStreamClient() throws Exception {
        Field streamClientField = StreamClientWrapper.class.getDeclaredField("streamClient");
        streamClientField.setAccessible(true);
        streamClientField.set(null, null);

        Context contextMock = PowerMockito.mock(Context.class);
        PowerMockito.mockStatic(ContextHolder.class);
        PowerMockito.when(ContextHolder.getContext()).thenReturn(contextMock);

        StreamClient mockStreamClient = PowerMockito.mock(StreamClient.class);
        PowerMockito.whenNew(StreamClient.class).withAnyArguments().thenReturn(mockStreamClient);

        StreamClient streamClient = StreamClientWrapper.getStreamClient();
        Assert.assertNotNull(streamClient);

        streamClient = StreamClientWrapper.getStreamClient();
        Assert.assertNotNull(streamClient);
    }

    @Test
    public void testGetStreamClientWithAkSk() throws Exception {
        Field streamClientField = StreamClientWrapper.class.getDeclaredField("streamClient");
        streamClientField.setAccessible(true);
        streamClientField.set(null, null);

        Context contextMock = PowerMockito.mock(Context.class);
        PowerMockito.when(contextMock.getUserData("WORKER_SYSTEM_ACCESS_KEY")).thenReturn("ak");
        PowerMockito.when(contextMock.getUserData("WORKER_SYSTEM_SECRET_KEY")).thenReturn("ak");
        PowerMockito.mockStatic(ContextHolder.class);
        PowerMockito.when(ContextHolder.getContext()).thenReturn(contextMock);

        StreamClient mockStreamClient = PowerMockito.mock(StreamClient.class);
        PowerMockito.whenNew(StreamClient.class).withAnyArguments().thenReturn(mockStreamClient);

        StreamClient streamClient = StreamClientWrapper.getStreamClient();
        Assert.assertNotNull(streamClient);

        streamClient = StreamClientWrapper.getStreamClient();
        Assert.assertNotNull(streamClient);
    }

    @Test
    public void testGetStreamClientWithIAMToken() throws Exception {
        Field streamClientField = StreamClientWrapper.class.getDeclaredField("streamClient");
        streamClientField.setAccessible(true);
        streamClientField.set(null, null);

        Context contextMock = PowerMockito.mock(Context.class);
        PowerMockito.when(contextMock.getIAMToken()).thenReturn("iamToken");
        PowerMockito.mockStatic(ContextHolder.class);
        PowerMockito.when(ContextHolder.getContext()).thenReturn(contextMock);

        StreamClient mockStreamClient = PowerMockito.mock(StreamClient.class);
        PowerMockito.whenNew(StreamClient.class).withAnyArguments().thenReturn(mockStreamClient);

        StreamClient streamClient = StreamClientWrapper.getStreamClient();
        Assert.assertNotNull(streamClient);
    }

    @Test
    public void testUpdateIAMToken() {
        StreamClient mockStreamClient = PowerMockito.mock(StreamClient.class);
        PowerMockito.mockStatic(StreamClientWrapper.class);
        PowerMockito.when(StreamClientWrapper.getStreamClient()).thenReturn(mockStreamClient);

        Context contextMock = PowerMockito.mock(Context.class);
        PowerMockito.when(contextMock.getIAMToken()).thenReturn("iamToken");
        PowerMockito.mockStatic(ContextHolder.class);
        PowerMockito.when(ContextHolder.getContext()).thenReturn(contextMock);

        IAMTokenUpdater iamTokenUpdater = new IAMTokenUpdater();
        Timer iamTokenTimer = new Timer();
        iamTokenTimer.schedule(iamTokenUpdater, 100L, 100L);

        long startTime = System.currentTimeMillis();
        while (true) {
            long currentTime = System.currentTimeMillis();
            if (currentTime - startTime >= 150) {
                break;
            }
        }
        iamTokenTimer.cancel();
//        Mockito.verify(mockStreamClient, Mockito.times(1)).
//                updateToken("iamToken".getBytes(StandardCharsets.UTF_8));
    }

    @Test
    public void testUpdateWithEmptyIAMToken() {
        StreamClient mockStreamClient = PowerMockito.mock(StreamClient.class);
        PowerMockito.mockStatic(StreamClientWrapper.class);
        PowerMockito.when(StreamClientWrapper.getStreamClient()).thenReturn(mockStreamClient);

        Context contextMock = PowerMockito.mock(Context.class);
        PowerMockito.when(contextMock.getIAMToken()).thenReturn("");
        PowerMockito.mockStatic(ContextHolder.class);
        PowerMockito.when(ContextHolder.getContext()).thenReturn(contextMock);

        IAMTokenUpdater iamTokenUpdater = new IAMTokenUpdater();
        Timer iamTokenTimer = new Timer();
        iamTokenTimer.schedule(iamTokenUpdater, 100L, 100L);

        long startTime = System.currentTimeMillis();
        while (true) {
            long currentTime = System.currentTimeMillis();
            if (currentTime - startTime >= 150) {
                break;
            }
        }
        iamTokenTimer.cancel();
//        Mockito.verify(mockStreamClient, Mockito.times(0)).
//                updateToken(Mockito.any());
    }

    @Test
    public void testUpdateWithNullStreamClient() {
        StreamClient mockStreamClient = PowerMockito.mock(StreamClient.class);
        PowerMockito.mockStatic(StreamClientWrapper.class);
        PowerMockito.when(StreamClientWrapper.getStreamClient()).thenReturn(null);

        Context contextMock = PowerMockito.mock(Context.class);
        PowerMockito.when(contextMock.getIAMToken()).thenReturn("iamToken");
        PowerMockito.mockStatic(ContextHolder.class);
        PowerMockito.when(ContextHolder.getContext()).thenReturn(contextMock);

        IAMTokenUpdater iamTokenUpdater = new IAMTokenUpdater();
        Timer iamTokenTimer = new Timer();
        iamTokenTimer.schedule(iamTokenUpdater, 100L, 100L);

        long startTime = System.currentTimeMillis();
        while (true) {
            long currentTime = System.currentTimeMillis();
            if (currentTime - startTime >= 150) {
                break;
            }
        }
        iamTokenTimer.cancel();
//        Mockito.verify(mockStreamClient, Mockito.times(0)).
//                updateToken(Mockito.any());
    }

    @Test
    public void testUpdateWithNullContext() {
        StreamClient mockStreamClient = PowerMockito.mock(StreamClient.class);
        PowerMockito.mockStatic(StreamClientWrapper.class);
        PowerMockito.when(StreamClientWrapper.getStreamClient()).thenReturn(mockStreamClient);

        PowerMockito.mockStatic(ContextHolder.class);
        PowerMockito.when(ContextHolder.getContext()).thenReturn(null);

        IAMTokenUpdater iamTokenUpdater = new IAMTokenUpdater();
        Timer iamTokenTimer = new Timer();
        iamTokenTimer.schedule(iamTokenUpdater, 100L, 100L);

        long startTime = System.currentTimeMillis();
        while (true) {
            long currentTime = System.currentTimeMillis();
            if (currentTime - startTime >= 150) {
                break;
            }
        }
        iamTokenTimer.cancel();
//        Mockito.verify(mockStreamClient, Mockito.times(0)).
//                updateToken(Mockito.any());
    }
}
