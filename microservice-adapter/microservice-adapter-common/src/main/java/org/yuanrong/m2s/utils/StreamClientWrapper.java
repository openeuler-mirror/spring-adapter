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

package org.yuanrong.m2s.utils;

import org.yuanrong.services.runtime.Context;
import org.yuanrong.services.runtime.ContextHolder;

import org.yuanrong.datasystem.ConnectOptions;
import org.yuanrong.datasystem.stream.StreamClient;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;
import java.util.Timer;

/**
 * StreamClientSingleInstance
 *
 * @since 2024/10/15
 */
public class StreamClientWrapper {
    private static final Logger LOGGER = LoggerFactory.getLogger(StreamClientWrapper.class);

    private static final String DATASYSTEM_HOST = System.getenv("DATASYSTEM_HOST");

    private static final String DATASYSTEM_PORT = System.getenv("DATASYSTEM_PORT");

    private static final String DEFAULT_DATASYSTEM_WORKER_PORT = "31501";

    private static final String AK = "WORKER_SYSTEM_ACCESS_KEY";

    private static final String SK = "WORKER_SYSTEM_SECRET_KEY";

    private static final String UPDATE_IAM_TOKEN_INTERVAL_KEY = "UPDATE_IAM_TOKEN_INTERVAL";

    private static final int DEFAULT_UPDATE_IAM_TOKEN_INTERVAL = 600; // second

    private static final String IS_RESTORE = "isRestore";

    private static final String TRUE_STRING = "true";

    private static volatile StreamClient streamClient;

    private static final IAMTokenUpdater iamTokenUpdater = new IAMTokenUpdater();

    private static final Timer iamTokenTimer = new Timer();

    /**
     * Get dataSystem port
     *
     * @return the dataSystem port
     */
    private static int getDataSystemPort() {
        String dataSystemWorkerPort = DATASYSTEM_PORT;
        if (StringUtils.isEmpty(dataSystemWorkerPort)) {
            dataSystemWorkerPort = DEFAULT_DATASYSTEM_WORKER_PORT;
        }
        return Integer.parseInt(dataSystemWorkerPort);
    }

    /**
     * Get dataSystem host
     *
     * @return the dataSystem host
     */
    private static String getDataSystemHost() {
        if (TRUE_STRING.equalsIgnoreCase(System.getProperty(IS_RESTORE))) {
            LOGGER.info("isRestore true, get DATASYSTEM_HOST from property: {}.",
                    System.getProperty("DATASYSTEM_HOST").replaceAll("[\r\n]", ""));
            return System.getProperty("DATASYSTEM_HOST");
        }
        return DATASYSTEM_HOST;
    }

    /**
     * Get stream client
     *
     * @return the ds stream client
     */
    public static StreamClient getStreamClient() {
        if (streamClient == null) {
            synchronized (StreamClientWrapper.class) {
                if (streamClient == null) {
                    Context context = ContextHolder.getContext();
                    if (context != null) {
                        String iamToken = context.getIAMToken();
                        if (StringUtils.isNotEmpty(iamToken)) {
                            String tenantID = context.getProjectID();
                            LOGGER.info("create stream client with iamToken, tenantID: {}",
                                    SecurityUtils.replaceCrlf(tenantID));
                            ConnectOptions options = new ConnectOptions(getDataSystemHost(), getDataSystemPort());
//                            options.setToken(iamToken.getBytes(StandardCharsets.UTF_8));
                            streamClient = new StreamClient(options);

                            int updateInterval = getUpdateIAMTokenInterval(context);
                            iamTokenTimer.schedule(iamTokenUpdater, updateInterval * 1000L, updateInterval * 1000L);
                            LOGGER.info("start iam token timer, tenantID: {}",
                                    SecurityUtils.replaceCrlf(tenantID));
                            return streamClient;
                        }
                        String ak = context.getUserData(AK);
                        String sk = context.getUserData(SK);
                        if (StringUtils.isNotEmpty(ak) && StringUtils.isNotEmpty(sk)) {
                            LOGGER.info("create stream client with ak/sk");
                            String tenantID = context.getProjectID();
                            ConnectOptions options = new ConnectOptions(getDataSystemHost(), getDataSystemPort());
                            options.setAkSkAuth(ak, sk.getBytes(StandardCharsets.UTF_8), tenantID);
                            streamClient = new StreamClient(options);
                            return streamClient;
                        }
                    }
                    LOGGER.info("create stream client");
                    ConnectOptions options = new ConnectOptions(getDataSystemHost(), getDataSystemPort());
                    streamClient = new StreamClient(options);
                    return streamClient;
                }
            }
        }
        return streamClient;
    }

    private static int getUpdateIAMTokenInterval(Context context) {
        String intervalStr = context.getUserData(UPDATE_IAM_TOKEN_INTERVAL_KEY);
        if (StringUtils.isEmpty(intervalStr)) {
            LOGGER.warn("{} is empty", UPDATE_IAM_TOKEN_INTERVAL_KEY);
            return DEFAULT_UPDATE_IAM_TOKEN_INTERVAL;
        }
        try {
            int interval = Integer.parseInt(intervalStr);
            if (interval <= 0) {
                LOGGER.warn("{} {} is invalid", UPDATE_IAM_TOKEN_INTERVAL_KEY, interval);
                return DEFAULT_UPDATE_IAM_TOKEN_INTERVAL;
            }
            LOGGER.info("{} is {}", UPDATE_IAM_TOKEN_INTERVAL_KEY, interval);
            return interval;
        } catch (NumberFormatException e) {
            LOGGER.warn("failed to parse {} {}: {}", UPDATE_IAM_TOKEN_INTERVAL_KEY,
                    SecurityUtils.replaceCrlf(intervalStr), SecurityUtils.replaceCrlf(e.getMessage()));
            return DEFAULT_UPDATE_IAM_TOKEN_INTERVAL;
        }
    }
}
