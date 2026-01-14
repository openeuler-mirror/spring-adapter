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

package org.yuanrong.m2s.sdk.entity;

import java.util.List;

/**
 * The InvokeEvent is used to invoke the target method with the given service, method, and parameter list.
 *
 * @since 2022/11/16
 */
public class InvokeEvent {
    private String service;
    private String method;
    private List<String> args;

    /**
     * Default constructor
     */
    public InvokeEvent() {}

    /**
     * The constructor with service and method
     *
     * @param service service
     * @param method method
     */
    public InvokeEvent(String service, String method) {
        this.service = service;
        this.method = method;
    }

    public String getService() {
        return service;
    }

    public void setService(String service) {
        this.service = service;
    }

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public List<String> getArgs() {
        return args;
    }

    public void setArgs(List<String> args) {
        this.args = args;
    }

    @Override
    public String toString() {
        return "InvokeEvent{" + "service='" + service + '\'' + ", method='" + method + '\'' + ", args=" + args + '}';
    }
}
