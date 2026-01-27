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

package org.yuanrong.m2s.sdk.api;

import org.yuanrong.services.runtime.Context;
import org.yuanrong.m2s.runtime.api.runtime.APIGTriggerEvent;
import org.yuanrong.m2s.runtime.api.runtime.APIGTriggerResponse;

/**
 * Business standard processing entry.
 * <p>Implement this interface to handle business.
 *
 * @since 2023/6/20
 */
public interface Handler {
    /**
     * Handle event.
     *
     * @param event {@linkplain APIGTriggerEvent event}.
     * @param context {@linkplain Context context}.
     * @return {@linkplain APIGTriggerResponse response}.
     */
    APIGTriggerResponse handle(APIGTriggerEvent event, Context context);
}
