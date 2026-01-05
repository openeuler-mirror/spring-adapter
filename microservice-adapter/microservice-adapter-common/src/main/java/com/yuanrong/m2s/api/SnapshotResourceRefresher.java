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

package com.yuanrong.m2s.api;

/**
 * The SnapshotResourceRefresher is used to update snapshot resource for Snapshot-Based Cold Start.
 *
 * @since 2023/4/13
 */
public interface SnapshotResourceRefresher {
    /**
     * Restart resource after the restore of Snapshot-Based Cold Start.
     */
    void restart();

    /**
     * Destroy resource before the restore of Snapshot-Based Cold Start.
     */
    void destroy();

    /**
     * The order of restart resource, a smaller value indicates a higher order.
     *
     * @return The order of restart resource
     */
    int getRestartOrder();

    /**
     * The order of destroy resource, a smaller value indicates a higher order.
     *
     * @return The order of destroy resource
     */
    int getDestroyOrder();
}
