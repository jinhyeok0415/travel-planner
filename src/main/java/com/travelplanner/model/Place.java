package com.travelplanner.model;

import com.travelplanner.util.Codes;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/** 화면/DB 에서 쓰는 관광지 모델. */
public class Place {
    private String contentId, title, addr1, cat1, firstImage, tel, overview, modifiedTime;
    private int areaCode, sigunguCode, contentTypeId, viewCount;
    private double mapX, mapY;
    private boolean favorite;
    private int score; // 추천 점수(가공 값)

    public String getContentId() { return contentId; }
    public void setContentId(String v) { contentId = v; }
    public String getTitle() { return title; }
    public void setTitle(String v) { title = v; }
    public String getAddr1() { return addr1; }
    public void setAddr1(String v) { addr1 = v; }
    public String getCat1() { return cat1; }
    public void setCat1(String v) { cat1 = v; }
    public String getFirstImage() { return firstImage; }
    public void setFirstImage(String v) { firstImage = v; }
    public String getTel() { return tel; }
    public void setTel(String v) { tel = v; }
    public String getOverview() { return overview; }
    public void setOverview(String v) { overview = v; }
    public String getModifiedTime() { return modifiedTime; }
    public void setModifiedTime(String v) { modifiedTime = v; }
    public int getAreaCode() { return areaCode; }
    public void setAreaCode(int v) { areaCode = v; }
    public int getSigunguCode() { return sigunguCode; }
    public void setSigunguCode(int v) { sigunguCode = v; }
    public int getContentTypeId() { return contentTypeId; }
    public void setContentTypeId(int v) { contentTypeId = v; }
    public int getViewCount() { return viewCount; }
    public void setViewCount(int v) { viewCount = v; }
    public double getMapX() { return mapX; }
    public void setMapX(double v) { mapX = v; }
    public double getMapY() { return mapY; }
    public void setMapY(double v) { mapY = v; }
    public boolean isFavorite() { return favorite; }
    public void setFavorite(boolean v) { favorite = v; }
    public int getScore() { return score; }
    public void setScore(int v) { score = v; }

    public String getAreaName() { return Codes.area(areaCode); }
    public String getTypeName() { return Codes.type(contentTypeId); }

    // ---------- 지도 링크 (카카오맵 URL 스킴) ----------

    /** 좌표가 국내 범위 안에 있어야 유효한 좌표로 본다. (0,0) 이나 범위 밖 값이면 좌표 없음으로 취급한다. */
    public boolean isHasCoords() {
        return mapY >= 33 && mapY <= 39.5 && mapX >= 124 && mapX <= 132;
    }

    /** 좌표가 있으면 그 위치를 지도에서 연다. mapY=위도, mapX=경도. 이름의 쉼표는 URL 구분자와 겹치므로 공백으로 바꾼다. */
    public String getMapUrl() {
        return "https://map.kakao.com/link/map/" + enc(nameForLink()) + "," + mapY + "," + mapX;
    }

    /** 좌표가 있으면 이 장소를 도착지로 길찾기를 연다. */
    public String getRouteUrl() {
        return "https://map.kakao.com/link/to/" + enc(nameForLink()) + "," + mapY + "," + mapX;
    }

    /** 좌표가 없을 때: 주소가 있으면 주소로, 없으면 이름으로 지도 검색을 연다. */
    public String getSearchUrl() {
        String q = (addr1 != null && !addr1.isBlank()) ? addr1 : nameForLink();
        return "https://map.kakao.com/link/search/" + enc(q);
    }

    private String nameForLink() {
        return (title == null ? "" : title).replace(',', ' ').trim();
    }

    /** 경로·쿼리에 안전하도록 모든 특수문자(& # ? / % 등)를 인코딩한다. 공백은 + 가 아니라 %20 으로. */
    private static String enc(String v) {
        return URLEncoder.encode(v, StandardCharsets.UTF_8).replace("+", "%20");
    }

    /** 소개글에는 <br> 같은 HTML 태그가 섞여 온다. 줄바꿈으로 바꾸고 나머지 태그는 제거한다(출력은 c:out 이 다시 이스케이프). */
    public String getOverviewText() {
        if (overview == null) return "";
        return overview
            .replaceAll("(?i)<br\s*/?>", "\n")
            .replaceAll("(?i)</p\s*>", "\n")
            .replaceAll("<[^>]+>", "")
            .replace("&nbsp;", " ")
            .replaceAll("[ \t]+\n", "\n")
            .replaceAll("\n{3,}", "\n\n")
            .trim();
    }
}
