package com.travelplanner.controller;

import com.travelplanner.dao.FavoriteDAO;
import com.travelplanner.util.Params;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.SQLException;

/** 즐겨찾기 토글(POST). 처리 후 요청을 보낸 화면으로 되돌아간다(PRG 패턴). */
@WebServlet("/favorite")
public class FavoriteServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            new FavoriteDAO().toggle(Params.str(req, "id"));
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        String back = Params.str(req, "back");
        // 오픈 리다이렉트 방지: 같은 앱 내부 경로만 허용
        if (!back.startsWith("/") || back.startsWith("//")) back = "/places";
        resp.sendRedirect(req.getContextPath() + back);
    }
}
