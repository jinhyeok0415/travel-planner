package com.travelplanner.service;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.travelplanner.model.ApiItem;
import com.travelplanner.model.Place;
import com.travelplanner.util.Config;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/** 한국관광공사 TourAPI 호출 → JSON(Gson) 파싱 → DTO(ApiItem) → Place 변환. */
public class TourApiClient {
    private static final Gson GSON = new Gson();
    private static final HttpClient HTTP = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(10)).build();

    /** 지역·유형별 목록 조회 (areaBasedList2). */
    public List<Place> fetchAreaBased(int areaCode, int contentTypeId, int pageNo, int rows) throws IOException {
        String url = base() + "/areaBasedList2?" + common()
            + "&areaCode=" + areaCode
            + "&contentTypeId=" + contentTypeId
            + "&numOfRows=" + rows
            + "&pageNo=" + pageNo;
        List<Place> result = new ArrayList<>();
        for (ApiItem item : parseItems(call(url))) result.add(toPlace(item, areaCode, contentTypeId));
        return result;
    }

    /** 상세 소개글 조회 (detailCommon2). 없으면 null. */
    public String fetchOverview(String contentId) throws IOException {
        String url = base() + "/detailCommon2?" + common() + "&contentId=" + contentId;
        List<ApiItem> items = parseItems(call(url));
        return items.isEmpty() ? null : items.get(0).overview;
    }

    private String base() { return Config.get("tour.api.base"); }

    private String common() {
        String key = Config.get("tour.api.key");
        // Encoding 키(이미 % 포함)는 그대로, Decoding 키는 인코딩해서 보낸다.
        if (!key.contains("%")) key = URLEncoder.encode(key, StandardCharsets.UTF_8);
        return "serviceKey=" + key + "&MobileOS=ETC&MobileApp=TravelPlanner&_type=json";
    }

    private String call(String url) throws IOException {
        HttpRequest req = HttpRequest.newBuilder(URI.create(url))
            .timeout(Duration.ofSeconds(15)).GET().build();
        try {
            HttpResponse<String> res = HTTP.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (res.statusCode() != 200) {
                throw new IOException("API HTTP " + res.statusCode() + ": " + cut(res.body()));
            }
            return res.body();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("API 호출이 중단되었습니다.", e);
        }
    }

    /** response.header.resultCode 확인 후 response.body.items.item 을 ApiItem 목록으로 변환. */
    List<ApiItem> parseItems(String json) throws IOException {
        if (json.trim().startsWith("<")) { // 키 오류 등은 XML 로 내려오는 경우가 있다
            throw new IOException("API 오류 응답: " + cut(json));
        }
        JsonObject root = JsonParser.parseString(json).getAsJsonObject();
        if (!root.has("response")) { // 잘못된 키 등: {"OpenAPI_ServiceResponse":{"cmmMsgHeader":{"errMsg":..., "returnAuthMsg":...}}}
            throw new IOException("API 인증/요청 오류: " + cut(json.replaceAll("\\s+", " ")));
        }
        JsonObject response = root.getAsJsonObject("response");
        String code = response.getAsJsonObject("header").get("resultCode").getAsString();
        if (!"0000".equals(code)) {
            throw new IOException("API 오류 코드 " + code + ": "
                + response.getAsJsonObject("header").get("resultMsg").getAsString());
        }
        List<ApiItem> list = new ArrayList<>();
        JsonElement items = response.getAsJsonObject("body").get("items");
        if (items == null || !items.isJsonObject()) return list; // 결과 없음이면 items 가 "" 로 온다
        JsonElement item = items.getAsJsonObject().get("item");
        if (item == null) return list;
        if (item.isJsonArray()) {
            for (JsonElement e : item.getAsJsonArray()) list.add(GSON.fromJson(e, ApiItem.class));
        } else {
            list.add(GSON.fromJson(item, ApiItem.class)); // 1건이면 배열이 아니라 객체로 온다
        }
        return list;
    }

    private Place toPlace(ApiItem a, int fallbackArea, int fallbackType) {
        Place p = new Place();
        p.setContentId(a.contentid);
        p.setTitle(a.title);
        p.setAddr1(join(a.addr1, a.addr2));
        p.setAreaCode(toInt(a.areacode, fallbackArea));
        p.setSigunguCode(toInt(a.sigungucode, 0));
        p.setContentTypeId(toInt(a.contenttypeid, fallbackType));
        p.setCat1(a.cat1);
        p.setFirstImage(a.firstimage);
        p.setMapX(toDouble(a.mapx));
        p.setMapY(toDouble(a.mapy));
        p.setTel(a.tel);
        p.setModifiedTime(a.modifiedtime);
        return p;
    }

    private static String join(String a, String b) {
        String x = a == null ? "" : a.trim();
        String y = b == null ? "" : b.trim();
        return (x + " " + y).trim();
    }

    private static int toInt(String s, int def) {
        try { return Integer.parseInt(s.trim()); } catch (Exception e) { return def; }
    }

    private static double toDouble(String s) {
        try { return Double.parseDouble(s.trim()); } catch (Exception e) { return 0; }
    }

    private static String cut(String s) {
        return s == null ? "" : (s.length() > 200 ? s.substring(0, 200) + "..." : s);
    }
}
