package com.travelplanner.dao;

import com.travelplanner.model.Place;
import com.travelplanner.model.PlaceSearch;
import com.travelplanner.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PlaceDAO {

    private static final String FROM =
        " FROM tour_place p LEFT JOIN favorite f ON f.content_id = p.content_id ";

    /**
     * 수집한 장소를 저장한다. content_id 가 PK 이므로 이미 있으면 UPDATE 된다(중복 저장 방지).
     * 반환: [신규 건수, 갱신 건수]. Connector/J 는 값이 같은 행도 1 을 돌려줘 반환값으로 구분할 수 없으므로,
     * 저장 전에 이미 존재하는 content_id 개수를 먼저 센다.
     */
    public int[] upsertAll(List<Place> list) throws SQLException {
        String sql = "INSERT INTO tour_place (content_id,title,addr1,area_code,sigungu_code,content_type_id,"
            + "cat1,first_image,map_x,map_y,tel,modified_time) VALUES (?,?,?,?,?,?,?,?,?,?,?,?) "
            + "ON DUPLICATE KEY UPDATE title=VALUES(title), addr1=VALUES(addr1), area_code=VALUES(area_code),"
            + "sigungu_code=VALUES(sigungu_code), content_type_id=VALUES(content_type_id), cat1=VALUES(cat1),"
            + "first_image=VALUES(first_image), map_x=VALUES(map_x), map_y=VALUES(map_y), tel=VALUES(tel),"
            + "modified_time=VALUES(modified_time)";
        if (list.isEmpty()) return new int[]{0, 0};
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            int existing = countExisting(c, list);
            for (Place p : list) {
                ps.setString(1, p.getContentId());
                ps.setString(2, p.getTitle());
                ps.setString(3, p.getAddr1());
                ps.setInt(4, p.getAreaCode());
                ps.setInt(5, p.getSigunguCode());
                ps.setInt(6, p.getContentTypeId());
                ps.setString(7, p.getCat1());
                ps.setString(8, p.getFirstImage());
                ps.setDouble(9, p.getMapX());
                ps.setDouble(10, p.getMapY());
                ps.setString(11, p.getTel());
                ps.setString(12, p.getModifiedTime());
                ps.addBatch();
            }
            ps.executeBatch();
            return new int[]{list.size() - existing, existing};
        }
    }

    private int countExisting(Connection c, List<Place> list) throws SQLException {
        StringBuilder q = new StringBuilder("SELECT COUNT(*) FROM tour_place WHERE content_id IN (");
        for (int i = 0; i < list.size(); i++) q.append(i == 0 ? "?" : ",?");
        q.append(")");
        try (PreparedStatement ps = c.prepareStatement(q.toString())) {
            for (int i = 0; i < list.size(); i++) ps.setString(i + 1, list.get(i).getContentId());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    /** 검색 조건에서 WHERE 절을 만들고 바인딩할 값을 params 에 담는다. 값은 항상 ? 로 바인딩(SQL 인젝션 방지). */
    private String where(PlaceSearch s, List<Object> params) {
        StringBuilder w = new StringBuilder(" WHERE 1=1");
        if (!s.getKeyword().isEmpty()) {
            w.append(" AND (p.title LIKE ? OR p.addr1 LIKE ?)");
            params.add("%" + s.getKeyword() + "%");
            params.add("%" + s.getKeyword() + "%");
        }
        if (s.getAreaCode() > 0) { w.append(" AND p.area_code = ?"); params.add(s.getAreaCode()); }
        if (s.getContentTypeId() > 0) { w.append(" AND p.content_type_id = ?"); params.add(s.getContentTypeId()); }
        if (s.isOnlyFavorite()) w.append(" AND f.id IS NOT NULL");
        return w.toString();
    }

    /** 정렬 기준은 화이트리스트로만 허용한다(ORDER BY 는 ? 로 바인딩할 수 없기 때문). */
    private String orderBy(String sort) {
        switch (sort == null ? "" : sort) {
            case "popular": return " ORDER BY p.view_count DESC, p.title ASC";
            case "latest":  return " ORDER BY p.modified_time DESC, p.title ASC";
            default:        return " ORDER BY p.title ASC";
        }
    }

    public List<Place> search(PlaceSearch s) throws SQLException {
        List<Object> params = new ArrayList<>();
        String sql = "SELECT p.*, (f.id IS NOT NULL) AS is_fav" + FROM + where(s, params)
            + orderBy(s.getSort()) + " LIMIT ? OFFSET ?";
        params.add(s.getSize());
        params.add(s.getOffset());
        List<Place> list = new ArrayList<>();
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public int count(PlaceSearch s) throws SQLException {
        List<Object> params = new ArrayList<>();
        String sql = "SELECT COUNT(*)" + FROM + where(s, params);
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public Place findById(String id) throws SQLException {
        String sql = "SELECT p.*, (f.id IS NOT NULL) AS is_fav" + FROM + " WHERE p.content_id = ?";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public void increaseView(String id) throws SQLException {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE tour_place SET view_count = view_count + 1 WHERE content_id = ?")) {
            ps.setString(1, id);
            ps.executeUpdate();
        }
    }

    public void updateOverview(String id, String overview) throws SQLException {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE tour_place SET overview = ? WHERE content_id = ?")) {
            ps.setString(1, overview);
            ps.setString(2, id);
            ps.executeUpdate();
        }
    }

    /**
     * 추천 점수 = 조회수 + 즐겨찾기(5점) + 일정 포함 횟수(3점) + 이미지 보유(1점).
     * areaCode 가 0 이면 전체 지역에서 뽑는다.
     */
    public List<Place> recommend(int areaCode, int limit) throws SQLException {
        String sql = "SELECT p.*, (f.id IS NOT NULL) AS is_fav, "
            + "(p.view_count + IF(f.id IS NULL,0,5) + 3*COALESCE(t.cnt,0) + IF(p.first_image IS NULL OR p.first_image='',0,1)) AS score "
            + FROM
            + "LEFT JOIN (SELECT content_id, COUNT(*) cnt FROM trip_item GROUP BY content_id) t ON t.content_id = p.content_id "
            + (areaCode > 0 ? "WHERE p.area_code = ? " : "")
            + "ORDER BY score DESC, p.title ASC LIMIT ?";
        List<Place> list = new ArrayList<>();
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            int i = 1;
            if (areaCode > 0) ps.setInt(i++, areaCode);
            ps.setInt(i, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Place p = map(rs);
                    p.setScore(rs.getInt("score"));
                    list.add(p);
                }
            }
        }
        return list;
    }

    /** 지역코드/콘텐츠유형별 건수 집계. column 은 내부에서만 쓰는 고정 값. */
    public Map<Integer, Integer> countBy(String column) throws SQLException {
        if (!column.equals("area_code") && !column.equals("content_type_id")) {
            throw new IllegalArgumentException(column);
        }
        Map<Integer, Integer> m = new LinkedHashMap<>();
        String sql = "SELECT " + column + " k, COUNT(*) c FROM tour_place GROUP BY " + column + " ORDER BY c DESC";
        try (Connection c = DBUtil.getConnection(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) m.put(rs.getInt("k"), rs.getInt("c"));
        }
        return m;
    }

    public int total() throws SQLException {
        try (Connection c = DBUtil.getConnection(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM tour_place")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private void bind(PreparedStatement ps, List<Object> params) throws SQLException {
        for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
    }

    static Place map(ResultSet rs) throws SQLException {
        Place p = new Place();
        p.setContentId(rs.getString("content_id"));
        p.setTitle(rs.getString("title"));
        p.setAddr1(rs.getString("addr1"));
        p.setAreaCode(rs.getInt("area_code"));
        p.setSigunguCode(rs.getInt("sigungu_code"));
        p.setContentTypeId(rs.getInt("content_type_id"));
        p.setCat1(rs.getString("cat1"));
        p.setFirstImage(rs.getString("first_image"));
        p.setMapX(rs.getDouble("map_x"));
        p.setMapY(rs.getDouble("map_y"));
        p.setTel(rs.getString("tel"));
        p.setOverview(rs.getString("overview"));
        p.setModifiedTime(rs.getString("modified_time"));
        p.setViewCount(rs.getInt("view_count"));
        p.setFavorite(rs.getBoolean("is_fav"));
        return p;
    }
}
