package com.travelplanner.controller;

import com.travelplanner.dao.PlaceDAO;
import com.travelplanner.dao.TripDAO;
import com.travelplanner.model.Place;
import com.travelplanner.service.CollectService;
import com.travelplanner.util.Params;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/place")
public class PlaceDetailServlet extends HttpServlet {
    private final PlaceDAO dao = new PlaceDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String id = Params.str(req, "id");
        try {
            Place p = dao.findById(id);
            if (p == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "존재하지 않는 장소입니다.");
                return;
            }
            dao.increaseView(id);
            p.setViewCount(p.getViewCount() + 1);
            new CollectService().ensureOverview(p);
            req.setAttribute("p", p);
            req.setAttribute("plans", new TripDAO().listPlans());
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        req.getRequestDispatcher("/WEB-INF/views/detail.jsp").forward(req, resp);
    }
}
