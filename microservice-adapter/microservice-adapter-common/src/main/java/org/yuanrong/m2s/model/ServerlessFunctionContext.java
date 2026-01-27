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

package org.yuanrong.m2s.model;

import org.yuanrong.services.runtime.Context;
import org.yuanrong.m2s.runtime.api.FunctionContext;
import org.yuanrong.m2s.runtime.api.FunctionLogger;

/**
 * ServerlessFunctionContext for Serverless Context
 *
 * @since 2024-09-23
 */
public class ServerlessFunctionContext implements FunctionContext<Context> {
    private ServerlessContext context;

    public ServerlessFunctionContext(ServerlessContext context) {
        this.context = context;
    }

    @Override
    public Context getOrigin() {
        return this.context;
    }

    @Override
    public String getUserData(String key) {
        return context.getUserData(key);
    }

    @Override
    public FunctionLogger getLogger() {
        return new FunctionLogger() {
            @Override
            public void debug(String log) {
                context.getLogger().debug(log);
            }

            @Override
            public void info(String log) {
                context.getLogger().info(log);
            }

            @Override
            public void warn(String log) {
                context.getLogger().warn(log);
            }

            @Override
            public void error(String log) {
                context.getLogger().error(log);
            }
        };
    }

    @Override
    public String getTraceID() {
        return context.getTraceID();
    }

    @Override
    public String getInvokeID() {
        return context.getInvokeID();
    }

    @Override
    public String getReqStreamName() {
        return context.getReqStreamName();
    }

    @Override
    public String getRespStreamName() {
        return context.getRespStreamName();
    }

    @Override
    public String getFrontendResponseStreamName() {
        return context.getFrontendResponseStreamName();
    }

    @Override
    public int getRunningTimeInSeconds() {
        return context.getRunningTimeInSeconds();
    }
}
