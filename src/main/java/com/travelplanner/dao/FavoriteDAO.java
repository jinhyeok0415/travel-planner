package com.travelplanner.dao;

import com.travelplanner.util.DBUtil;

import java.sql.*;

public class FavoriteDAO {

    /** 즐겨찾기가 없으면 추가, 있으면 삭제한다. 반환: 토글 후 즐겨찾기 상태. */
    public boolean toggle(String contentId) throws SQLException {
        try (Connection c = DBUtil.getConnection()) {
            try (PreparedStatement del = c.prepareStatement("DELETE FROM favorite WHERE content_id = ?")) {
                del.setString(1, contentId);
                if (del.executeUpdate() > 0) return false;
            }
            try (PreparedStatement ins = c.prepareStatement("INSERT IGNORE INTO favorite (content_id) VALUES (?)")) {
                ins.setString(1, contentId);
                ins.executeUpdate();
            }
            return true;
        }
    }

    public int count() throws SQLException {
        try (Connection c = DBUtil.getConnection(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM favorite")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}
