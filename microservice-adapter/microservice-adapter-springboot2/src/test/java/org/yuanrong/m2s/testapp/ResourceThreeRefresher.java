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

package org.yuanrong.m2s.testapp;

import org.yuanrong.m2s.api.SnapshotResourceRefresher;

import lombok.extern.slf4j.Slf4j;

/**
 * ResourceOneRefresher
 *
 * @since 2023/4/13
 */
@Slf4j
public class ResourceThreeRefresher implements SnapshotResourceRefresher {
    @Override
    public void destroy() {
        log.info("destroy");
        SnapshotTestCase.recordStep(this.getClass());
    }

    @Override
    public void restart() {
        log.info("restart");
        SnapshotTestCase.recordStep(this.getClass());
    }

    @Override
    public int getDestroyOrder() {
        return 300;
    }

    @Override
    public int getRestartOrder() {
        return 100;
    }
}
