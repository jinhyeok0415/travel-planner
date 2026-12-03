package com.travelplanner.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** JDBC 연결 생성. 과제 규모에서는 요청마다 연결을 열고 try-with-resources 로 닫는다. */
public final class DBUtil {
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private DBUtil() {}

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
            Config.get("db.url"), Config.get("db.user"), Config.get("db.password"));
    }
}
