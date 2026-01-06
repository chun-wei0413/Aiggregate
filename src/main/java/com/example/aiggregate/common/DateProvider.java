package com.example.aiggregate.common;

import java.time.Instant;

/**
 * DateProvider - 提供可測試的時間
 *
 * 這個類別讓我們在測試中可以控制時間，而不是直接使用 Instant.now()
 */
public class DateProvider {
    private static Instant date;

    /**
     * 設定測試時間
     */
    public static void setDate(Instant date) {
        DateProvider.date = date;
    }

    /**
     * 設定測試時間（使用 ISO 8601 字串）
     */
    public static void setDate(String isoDateTime) {
        DateProvider.date = Instant.parse(isoDateTime);
    }

    /**
     * 取得當前時間（如果有設定測試時間則返回測試時間，否則返回系統時間）
     */
    public static Instant now() {
        return date != null ? date : Instant.now();
    }

    /**
     * 重置 DateProvider（清除測試時間設定）
     */
    public static void reset() {
        date = null;
    }
}
