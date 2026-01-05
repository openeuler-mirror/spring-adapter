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

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;
import java.util.TimerTask;

/**
 * iam token updater
 *
 * @since 2025/01/23
 */
public class IAMTokenUpdater extends TimerTask {
    private static final Logger LOGGER = LoggerFactory.getLogger(IAMTokenUpdater.class);

    private StreamClient streamClient;
    private Context context;

    public IAMTokenUpdater() {
        context = ContextHolder.getContext();
    }

    @Override
    public void run() {
        if (streamClient == null) {
            streamClient = StreamClientWrapper.getStreamClient();
            if (streamClient == null) {
                LOGGER.warn("streamClient is null, not update");
                return;
            }
        }

        if (context == null) {
            context = ContextHolder.getContext();
            if (context == null) {
                LOGGER.warn("context is null, not update");
                return;
            }
        }

        String iamToken = context.getIAMToken();
        if (StringUtils.isEmpty(iamToken)) {
            LOGGER.warn("iamToken is empty, not update");
            return;
        }
//        streamClient.updateToken(iamToken.getBytes(StandardCharsets.UTF_8));
    }
}
