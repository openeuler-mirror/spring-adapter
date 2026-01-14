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

package org.yuanrong.m2s.ervicerefresh.redis;

import org.yuanrong.m2s.servicerefresh.redis.RedisRefresh;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.modules.junit4.PowerMockRunner;

import redis.clients.jedis.JedisCluster;

/**
 * Test for Redis refresh
 *
 * @since 2023-05-16
 */
@RunWith(PowerMockRunner.class)
public class RedisRefreshTest {
    @Test
    public void testRestartForOneJedisCluster() {
        JedisCluster mockJedisCluster = PowerMockito.mock(JedisCluster.class);
        PowerMockito.when(mockJedisCluster.exists("NotExist")).thenReturn(true);

        RedisRefresh.registerJedisCluster(mockJedisCluster);
        new RedisRefresh().restart();
        Mockito.verify(mockJedisCluster, Mockito.times(1)).exists("NotExist");
    }

    @Test
    public void testRestartForNoJedisCluster() {
        JedisCluster mockJedisCluster = PowerMockito.mock(JedisCluster.class);
        PowerMockito.when(mockJedisCluster.exists("NotExist")).thenReturn(true);

        new RedisRefresh().restart();
        Mockito.verify(mockJedisCluster, Mockito.times(0)).exists("NotExist");
    }

    @Test
    public void testRestartForMoreJedisCluster() {
        JedisCluster mockJedisCluster = PowerMockito.mock(JedisCluster.class);
        PowerMockito.when(mockJedisCluster.exists("NotExist")).thenReturn(true);
        JedisCluster mockJedisCluster2 = PowerMockito.mock(JedisCluster.class);
        PowerMockito.when(mockJedisCluster2.exists("NotExist")).thenReturn(true);

        RedisRefresh.registerJedisCluster(mockJedisCluster);
        RedisRefresh.registerJedisCluster(mockJedisCluster2);
        new RedisRefresh().restart();
        Mockito.verify(mockJedisCluster, Mockito.times(1)).exists("NotExist");
        Mockito.verify(mockJedisCluster2, Mockito.times(1)).exists("NotExist");
    }

    @Test
    public void testForDeregister() {
        JedisCluster mockJedisCluster = PowerMockito.mock(JedisCluster.class);
        JedisCluster mockJedisCluster2 = PowerMockito.mock(JedisCluster.class);

        RedisRefresh.registerJedisCluster(mockJedisCluster);
        RedisRefresh.registerJedisCluster(mockJedisCluster2);
        RedisRefresh.deRegisterJedisCluster();

        new RedisRefresh().restart();
        Mockito.verify(mockJedisCluster, Mockito.times(0)).exists("NotExist");
        Mockito.verify(mockJedisCluster2, Mockito.times(0)).exists("NotExist");
    }
}
