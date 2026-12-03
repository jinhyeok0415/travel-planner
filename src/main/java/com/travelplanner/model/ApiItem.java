package com.travelplanner.model;

/** TourAPI 응답 item 한 건과 1:1 로 대응하는 DTO. 필드명은 JSON 키(소문자)와 같아야 Gson 이 채운다. */
public class ApiItem {
    public String contentid;
    public String contenttypeid;
    public String title;
    public String addr1;
    public String addr2;
    public String areacode;
    public String sigungucode;
    public String cat1;
    public String firstimage;
    public String mapx;
    public String mapy;
    public String tel;
    public String modifiedtime;
    public String overview; // detailCommon 응답에만 있음
}
