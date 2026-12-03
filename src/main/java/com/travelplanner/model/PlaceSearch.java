package com.travelplanner.model;

/** 목록 화면의 검색·필터·정렬·페이징 조건 묶음. */
public class PlaceSearch {
    private String keyword = "";
    private int areaCode;      // 0 = 전체
    private int contentTypeId; // 0 = 전체
    private String sort = "title";
    private boolean onlyFavorite;
    private int page = 1;
    private int size = 12;

    public String getKeyword() { return keyword; }
    public void setKeyword(String v) { keyword = v; }
    public int getAreaCode() { return areaCode; }
    public void setAreaCode(int v) { areaCode = v; }
    public int getContentTypeId() { return contentTypeId; }
    public void setContentTypeId(int v) { contentTypeId = v; }
    public String getSort() { return sort; }
    public void setSort(String v) { sort = v; }
    public boolean isOnlyFavorite() { return onlyFavorite; }
    public void setOnlyFavorite(boolean v) { onlyFavorite = v; }
    public int getPage() { return page; }
    public void setPage(int v) { page = Math.max(1, v); }
    public int getSize() { return size; }
    public void setSize(int v) { size = v; }
    public int getOffset() { return (page - 1) * size; }
}
