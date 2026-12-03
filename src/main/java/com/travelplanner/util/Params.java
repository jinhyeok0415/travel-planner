package com.travelplanner.util;

import jakarta.servlet.http.HttpServletRequest;

/** 요청 파라미터를 안전하게 꺼내는 도우미 (숫자가 아니면 기본값). */
public final class Params {
    private Params() {}

    public static int intOf(HttpServletRequest req, String name, int def) {
        try {
            return Integer.parseInt(req.getParameter(name).trim());
        } catch (Exception e) {
            return def;
        }
    }

    public static String str(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        return v == null ? "" : v.trim();
    }
}
