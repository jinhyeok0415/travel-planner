package com.travelplanner.util;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** TourAPI 의 지역/콘텐츠유형 코드를 사람이 읽는 이름으로 바꾸는 표 (데이터 가공용). */
public final class Codes {
    public static final Map<Integer, String> AREAS;
    public static final Map<Integer, String> TYPES;

    static {
        Map<Integer, String> a = new LinkedHashMap<>();
        a.put(1, "서울"); a.put(2, "인천"); a.put(3, "대전"); a.put(4, "대구");
        a.put(5, "광주"); a.put(6, "부산"); a.put(7, "울산"); a.put(8, "세종");
        a.put(31, "경기"); a.put(32, "강원"); a.put(33, "충북"); a.put(34, "충남");
        a.put(35, "경북"); a.put(36, "경남"); a.put(37, "전북"); a.put(38, "전남"); a.put(39, "제주");
        AREAS = Collections.unmodifiableMap(a);

        Map<Integer, String> t = new LinkedHashMap<>();
        t.put(12, "관광지"); t.put(14, "문화시설"); t.put(28, "레포츠"); t.put(32, "숙박");
        t.put(38, "쇼핑"); t.put(39, "음식점");
        TYPES = Collections.unmodifiableMap(t);
    }

    private Codes() {}

    public static String area(int code) { return AREAS.getOrDefault(code, "기타"); }
    public static String type(int code) { return TYPES.getOrDefault(code, "기타"); }
}
