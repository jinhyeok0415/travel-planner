package com.travelplanner.dao;

import com.travelplanner.model.Place;
import com.travelplanner.model.TripItem;
import com.travelplanner.model.TripPlan;
import com.travelplanner.util.DBUtil;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TripDAO {

    public void createPlan(String title, LocalDate start, LocalDate end) throws SQLException {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement("INSERT INTO trip_plan (title,start_date,end_date) VALUES (?,?,?)")) {
            ps.setString(1, title);
            ps.setDate(2, Date.valueOf(start));
            ps.setDate(3, Date.valueOf(end));
            ps.executeUpdate();
        }
    }

    public void deletePlan(int id) throws SQLException {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM trip_plan WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public List<TripPlan> listPlans() throws SQLException {
        String sql = "SELECT t.*, (SELECT COUNT(*) FROM trip_item i WHERE i.plan_id = t.id) AS cnt "
            + "FROM trip_plan t ORDER BY t.start_date DESC, t.id DESC";
        List<TripPlan> list = new ArrayList<>();
        try (Connection c = DBUtil.getConnection(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                TripPlan p = mapPlan(rs);
                p.setItemCount(rs.getInt("cnt"));
                list.add(p);
            }
        }
        return list;
    }

    public TripPlan findPlan(int id) throws SQLException {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM trip_plan WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapPlan(rs) : null;
            }
        }
    }

    /** 같은 일정에 같은 장소는 UNIQUE 키 + INSERT IGNORE 로 한 번만 담긴다. 반환: 실제 추가 여부. */
    public boolean addItem(int planId, String contentId, int dayNo, String memo) throws SQLException {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "INSERT IGNORE INTO trip_item (plan_id,content_id,day_no,memo) VALUES (?,?,?,?)")) {
            ps.setInt(1, planId);
            ps.setString(2, contentId);
            ps.setInt(3, dayNo);
            ps.setString(4, memo);
            return ps.executeUpdate() > 0;
        }
    }

    public void removeItem(int itemId) throws SQLException {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM trip_item WHERE id = ?")) {
            ps.setInt(1, itemId);
            ps.executeUpdate();
        }
    }

    /** 일정의 장소 목록 (장소 정보 JOIN, 일차 → 등록순 정렬). */
    public List<TripItem> listItems(int planId) throws SQLException {
        String sql = "SELECT i.id AS item_id, i.plan_id, i.day_no, i.memo, p.*, 0 AS is_fav "
            + "FROM trip_item i JOIN tour_place p ON p.content_id = i.content_id "
            + "WHERE i.plan_id = ? ORDER BY i.day_no, i.id";
        List<TripItem> list = new ArrayList<>();
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, planId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    TripItem it = new TripItem();
                    it.setId(rs.getInt("item_id"));
                    it.setPlanId(rs.getInt("plan_id"));
                    it.setDayNo(rs.getInt("day_no"));
                    it.setMemo(rs.getString("memo"));
                    it.setPlace(PlaceDAO.map(rs));
                    list.add(it);
                }
            }
        }
        return list;
    }

    public int countPlans() throws SQLException {
        try (Connection c = DBUtil.getConnection(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM trip_plan")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private TripPlan mapPlan(ResultSet rs) throws SQLException {
        TripPlan p = new TripPlan();
        p.setId(rs.getInt("id"));
        p.setTitle(rs.getString("title"));
        p.setStartDate(rs.getDate("start_date").toLocalDate());
        p.setEndDate(rs.getDate("end_date").toLocalDate());
        return p;
    }
}
