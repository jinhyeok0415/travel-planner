package com.travelplanner.util;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/** config.properties 를 클래스패스에서 한 번만 읽어 둔다. 비밀번호/API 키를 코드에서 분리하기 위한 클래스. */
public final class Config {
    private static final Properties PROPS = new Properties();

    static {
        try (InputStream in = Config.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in == null) {
                throw new IllegalStateException(
                    "config.properties 가 없습니다. config.properties.example 을 복사해 값을 채우세요.");
            }
            PROPS.load(new InputStreamReader(in, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private Config() {}

    /** 선택 설정: 키가 없으면 기본값을 돌려준다. */
    public static String get(String key, String def) {
        String v = PROPS.getProperty(key);
        return v == null || v.isBlank() ? def : v.trim();
    }

    public static String get(String key) {
        String v = PROPS.getProperty(key);
        if (v == null) throw new IllegalStateException("설정 누락: " + key);
        return v.trim();
    }
}
