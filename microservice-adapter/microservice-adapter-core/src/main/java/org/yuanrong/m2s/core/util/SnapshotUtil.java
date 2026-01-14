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

/**
 * SnapshotUtil
 *
 * @since 2025/03/31
 */
public class SnapshotUtil {
    private static final String IS_RESTORE = "isRestore";

    private static final String TRUE_STRING = "true";

    private static final String IS_CHECKPOINT = "isCheckpoint";

    /**
     * Mode
     */
    public enum Mode {
        RESTORE,
        CHECKPOINT,
        NORMAL,
    }

    /**
     * Get snapshot mode
     *
     * @return the snapshot mode
     */
    public Mode getSnapshotMode() {
        if (TRUE_STRING.equalsIgnoreCase(System.getProperty(IS_RESTORE))) {
            return Mode.RESTORE;
        }
        if (TRUE_STRING.equalsIgnoreCase(System.getProperty(IS_CHECKPOINT))) {
            return Mode.CHECKPOINT;
        }
        return Mode.NORMAL;
    }
}
