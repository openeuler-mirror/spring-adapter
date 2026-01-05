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

package com.yuanrong.m2s.core.util;

/**
 * A utility class that provides functions to handle mapping and association.
 *
 * @since 2022/12/26
 */
public class MappingUtil {
    /**
     * Find a map element given its name in a <b>sorted</b> array of {@link PairElement}.
     * This will return the index for the closest inferior or equal item in the
     * given array.
     *
     * @param map {@link PairElement}{@code <T>}. The array to handle. Use {@link PairElement#getName()} to compare.
     * @param name Source {@linkplain String name} to find.
     * @param <T> {@code <T>}.
     * @return {@code int} target element index.
     */
    public static <T> int find(PairElement<T>[] map, String name) {
        int sux = map.length - 1;

        // Special cases: -1 and 0
        if (sux == -1) {
            return -1;
        }

        int start = 0;
        int end = name.length();
        // If the name is inferior to the first value of map, it is unnecessary to continue.
        if (compare(name, start, end, map[0].getName()) < 0) {
            return -1;
        }
        if (sux == 0) {
            return 0;
        }

        int index = 0;
        int pre = 0;

        // Binary algorithm.
        while (true) {
            index = (sux + pre) >>> 1;
            int result = compare(name, start, end, map[index].getName());
            if (result == 1) {
                pre = index;
            } else if (result == 0) {
                return index;
            } else {
                sux = index;
            }
            if ((sux - pre) == 1) {
                int result2 = compare(name, start, end, map[sux].getName());
                if (result2 < 0) {
                    return pre;
                } else {
                    return sux;
                }
            }
        }
    }

    /**
     * Compare given char chunk with String.
     * Return -1, 0 or +1 if inferior, equal, or superior to the String.
     *
     * @param name {@linkplain String string to compare}.
     * @param start {@code int}. Start index.
     * @param end {@code int}. End index.
     * @param compareTo {@linkplain String compare target}.
     * @return {@code int}. Return -1, 0 or +1 if inferior, equal, or superior to the String.
     */
    private static int compare(String name, int start, int end, String compareTo) {
        int result = 0;
        char[] chars = name.toCharArray();
        int len = compareTo.length();
        if ((end - start) < len) {
            len = end - start;
        }
        for (int i = 0; (i < len) && (result == 0); i++) {
            if (chars[i + start] > compareTo.charAt(i)) {
                result = 1;
            }
            if (chars[i + start] < compareTo.charAt(i)) {
                result = -1;
            }
        }
        if (result == 0) {
            if (compareTo.length() > (end - start)) {
                result = -1;
            }
            if (compareTo.length() < (end - start)) {
                result = 1;
            }
        }
        return result;
    }
}