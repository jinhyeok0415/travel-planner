package com.travelplanner.controller;

import com.travelplanner.dao.PlaceDAO;
import com.travelplanner.util.Codes;
import com.travelplanner.util.Params;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

/** 지역별·유형별 통계(가공)와 지역별 추천 순위. */
@WebServlet("/stats")
public class StatsServlet extends HttpServlet {
    private final PlaceDAO dao = new PlaceDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int area = Params.intOf(req, "area", 0);
        try {
            int total = dao.total();
            req.setAttribute("total", total);
            req.setAttribute("byArea", named(dao.countBy("area_code"), true));
            req.setAttribute("byType", named(dao.countBy("content_type_id"), false));
            req.setAttribute("ranking", dao.recommend(area, 10));
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        req.setAttribute("area", area);
        req.setAttribute("areas", Codes.AREAS);
        req.getRequestDispatcher("/WEB-INF/views/stats.jsp").forward(req, resp);
    }

    /** 코드 → 이름으로 바꾼 집계 맵 (코드값을 사람이 읽는 값으로 가공). */
    private Map<String, Integer> named(Map<Integer, Integer> raw, boolean area) {
        Map<String, Integer> m = new LinkedHashMap<>();
        raw.forEach((k, v) -> m.merge(area ? Codes.area(k) : Codes.type(k), v, Integer::sum));
        return m;
    }
}
