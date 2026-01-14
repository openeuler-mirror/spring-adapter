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

package org.yuanrong.m2s.core.util;

import static org.junit.Assert.*;

import org.yuanrong.m2s.core.servlet.YrServletContext;

import org.junit.Test;
import org.mockito.Mockito;

import javax.servlet.ServletContext;

/**
 * Test for AppStateChecker
 *
 * @since 2025-09-11
 */
public class AppStateCheckerTest {
    @Test
    public void testIsStatusWrong_WhenContextIsYrServletContextAndStatusWrong() {
        // Arrange
        YrServletContext mockYrServletContext = Mockito.mock(YrServletContext.class);
        Mockito.when(mockYrServletContext.isStatusWrong()).thenReturn(true);

        // Act
        boolean result = AppStateChecker.isStatusWrong(mockYrServletContext);

        // Assert
        assertTrue("Expected status to be wrong", result);
    }

    @Test
    public void testIsStatusWrong_WhenContextIsYrServletContextAndStatusNotWrong() {
        // Arrange
        YrServletContext mockYrServletContext = Mockito.mock(YrServletContext.class);
        Mockito.when(mockYrServletContext.isStatusWrong()).thenReturn(false);

        // Act
        boolean result = AppStateChecker.isStatusWrong(mockYrServletContext);

        // Assert
        assertFalse("Expected status to be correct", result);
    }

    @Test
    public void testIsStatusWrong_WhenContextIsNotYrServletContext() {
        // Arrange
        ServletContext mockServletContext = Mockito.mock(ServletContext.class);

        // Act
        boolean result = AppStateChecker.isStatusWrong(mockServletContext);

        // Assert
        assertFalse("Expected result to be false when context is not YrServletContext", result);
    }
}