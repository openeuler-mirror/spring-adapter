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

package com.yuanrong.m2s.core.servlet;

/**
 * PropertyChangeConstants
 *
 * @since 2023-7-18
 */
public interface PropertyChangeConstants {
    /**
     * The key for cookies changed event
     */
    String PROP_COOKIES_CHANGE_KEY = "cookies";

    /**
     * The key for servlet context display name changed event
     */
    String PROP_DISPLAY_NAME_CHANGE_KEY = "displayName";

    /**
     * The key for servlet context session timeout changed event
     */
    String PROP_SESSION_TIMEOUT_CHANGE_KEY = "sessionTimeout";
}
