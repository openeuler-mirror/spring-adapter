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

package org.yuanrong.m2s.core.util;

import static org.junit.Assert.assertEquals;

import org.yuanrong.m2s.core.util.SnapshotUtil.Mode;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * SnapshotUtilTest
 *
 * @since 2025-04-01
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(value = {SnapshotUtil.class})
@PowerMockIgnore({"javax.management.*", "javax.net.ssl.*", "jdk.internal.reflect.*"})
public class SnapshotUtilTest {
    @InjectMocks
    private SnapshotUtil snapshotUtil;

    private Mode mode;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    @After
    public void tearDown() throws Exception {
    }

    @Test
    public void testGetSnapshotMode_Restore() throws Exception {
        System.setProperty("isRestore", "true");
        Mode result = snapshotUtil.getSnapshotMode();
        assertEquals(Mode.RESTORE, result);
        System.setProperty("isRestore", "false");
    }

    @Test
    public void testGetSnapshotMode_Checkpoint() throws Exception {
        System.setProperty("isCheckpoint", "true");
        Mode result = snapshotUtil.getSnapshotMode();
        assertEquals(Mode.CHECKPOINT, result);
        System.setProperty("isCheckpoint", "false");
    }

    @Test
    public void testGetSnapshotMode_Normal() throws Exception {
        Mode result = snapshotUtil.getSnapshotMode();
        assertEquals(Mode.NORMAL, result);
    }
}