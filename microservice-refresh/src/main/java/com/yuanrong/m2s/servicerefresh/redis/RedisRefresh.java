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

package com.yuanrong.m2s.servicerefresh.redis;

import com.yuanrong.m2s.api.SnapshotResourceRefresher;

import lombok.extern.slf4j.Slf4j;
import redis.clients.jedis.JedisCluster;

import java.util.ArrayList;
import java.util.List;

/**
 * Restart hook handler for RedisCluster
 *
 * @since 2023-05-16
 */
@Slf4j
public class RedisRefresh implements SnapshotResourceRefresher {
    private static final List<JedisCluster> JEDIS_CLUSTER_LIST = new ArrayList<>();

    /**
     * Register the jedis cluster object
     *
     * @param cluster The jedis cluster object
     */
    public static void registerJedisCluster(JedisCluster cluster) {
        JEDIS_CLUSTER_LIST.add(cluster);
    }

    /**
     * Deregister all the jedis cluster objects
     */
    public static void deRegisterJedisCluster() {
        JEDIS_CLUSTER_LIST.clear();
    }

    @Override
    public void restart() {
        log.info("Start to restart for redis");
        for (JedisCluster cluster : JEDIS_CLUSTER_LIST) {
            cluster.exists("NotExist");
        }
        log.info("Finish restarting for redis");
    }

    @Override
    public void destroy() {

    }

    @Override
    public int getRestartOrder() {
        return 0;
    }

    @Override
    public int getDestroyOrder() {
        return 0;
    }
}
