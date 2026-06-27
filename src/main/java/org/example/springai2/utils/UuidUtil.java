package org.example.springai2.utils;

import java.util.UUID;

public class UuidUtil {

    /**
     * 带 - 的UUID
     */
    public static String getUUID() {
        return UUID.randomUUID().toString();
    }

    /**
     * 不带 - 的32位UUID
     */
    public static String get32UUID() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}