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
import org.yuanrong.services.runtime.RuntimeLogger;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.yuanrong.services.runtime.action.Stream;
import org.yuanrong.services.session.SessionService;

import java.util.Collections;
import java.util.Map;
import java.util.UUID;

/**
 * Context of runtime java in FG for function invocation
 *
 * @since 2024-09-23
 */
public class ServerlessContext implements Context {
    private static final Logger LOGGER = LoggerFactory.getLogger(ServerlessContext.class);

    private String requestID = UUID.randomUUID().toString();

    public ServerlessContext() {
        LOGGER.info("Create ServerlessContext, reqID {}", requestID);
    }

    @Override
    public String getRequestID() {
        return requestID;
    }

    @Override
    public int getRemainingTimeInMilliSeconds() {
        return 0;
    }

    @Override
    public String getAccessKey() {
        return null;
    }

    @Override
    public String getSecretKey() {
        return null;
    }

    @Override
    public String getSecurityAccessKey() {
        return null;
    }

    @Override
    public String getSecuritySecretKey() {
        return null;
    }

    @Override
    public String getUserData(String s) {
        return null;
    }

    @Override
    public String getFunctionName() {
        return null;
    }

    @Override
    public int getRunningTimeInSeconds() {
        return 0;
    }

    @Override
    public String getVersion() {
        return null;
    }

    @Override
    public int getMemorySize() {
        return 0;
    }

    @Override
    public int getCPUNumber() {
        return 0;
    }

    @Override
    public String getProjectID() {
        return null;
    }

    @Override
    public String getPackage() {
        return null;
    }

    @Override
    public String getToken() {
        return null;
    }

    @Override
    public String getSecurityToken() {
        return null;
    }

    @Override
    public String getAlias() {
        return null;
    }

    @Override
    public RuntimeLogger getLogger() {
        return new RuntimeLogger() {
            @Override
            public void log(String string) {
                LOGGER.info(string);
            }

            @Override
            public void debug(String string) {
                LOGGER.debug(string);
            }

            @Override
            public void info(String string) {
                LOGGER.info(string);
            }

            @Override
            public void warn(String string) {
                LOGGER.warn(string);
            }

            @Override
            public void error(String string) {
                LOGGER.error(string);
            }

            @Override
            public void setLevel(String level) {

            }
        };
    }

    @Override
    public Object getState() {
        return null;
    }

    @Override
    public void setState(Object o) {

    }

    @Override
    public String getInstanceID() {
        return "";
    }

    @Override
    public String getInvokeProperty() {
        return null;
    }

    @Override
    public String getTraceID() {
        return requestID;
    }

    @Override
    public void setTraceID(String traceID) {

    }

    @Override
    public String getInvokeID() {
        return requestID;
    }

    @Override
    public String getWorkflowID() {
        return null;
    }

    @Override
    public String getWorkflowRunID() {
        return null;
    }

    @Override
    public String getWorkflowStateID() {
        return null;
    }

    @Override
    public String getReqStreamName() {
        return null;
    }

    @Override
    public String getRespStreamName() {
        return null;
    }

    @Override
    public String getFrontendResponseStreamName() {
        return null;
    }

    @Override
    public String getIAMToken() {
        return null;
    }

    @Override
    public Map<String, String> getExtraMap() {
        return Collections.emptyMap();
    }

    @Override
    public void setExtraMap(Map<String, String> extraMap) {

    }

    @Override
    public Stream getStream() {
        throw new UnsupportedOperationException();
    }

    @Override
    public String getSessionId(){
        return null;
    }

    @Override
    public SessionService getSessionService() {
        throw new UnsupportedOperationException();
    }
}
