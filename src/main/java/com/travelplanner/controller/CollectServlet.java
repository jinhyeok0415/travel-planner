package com.travelplanner.controller;

import com.travelplanner.service.CollectService;
import com.travelplanner.util.Codes;
import com.travelplanner.util.Params;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.SQLException;

/** TourAPI 데이터 수집 화면. 지역/유형/건수를 골라 API → DB 로 저장한다. */
@WebServlet("/collect")
public class CollectServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int area = Params.intOf(req, "area", 1);
        int type = Params.intOf(req, "type", 12);
        int rows = Math.min(Math.max(Params.intOf(req, "rows", 50), 1), 200);
        if (!Codes.AREAS.containsKey(area) || !Codes.TYPES.containsKey(type)) {
            req.setAttribute("error", "지역 또는 유형이 올바르지 않습니다.");
            forward(req, resp);
            return;
        }
        try {
            int[] r = new CollectService().collect(area, type, rows);
            req.setAttribute("message", Codes.area(area) + " / " + Codes.type(type)
                + " : 수집 " + r[0] + "건 (신규 " + r[1] + ", 갱신 " + r[2] + ")");
        } catch (IOException | SQLException e) {
            req.setAttribute("error", "수집 실패: " + e.getMessage());
        }
        forward(req, resp);
    }

    private void forward(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("areas", Codes.AREAS);
        req.setAttribute("types", Codes.TYPES);
        req.getRequestDispatcher("/WEB-INF/views/collect.jsp").forward(req, resp);
    }
}
