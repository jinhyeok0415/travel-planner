package com.travelplanner.controller;

import com.travelplanner.dao.TripDAO;
import com.travelplanner.model.TripPlan;
import com.travelplanner.util.Params;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;

/** 여행 일정 관리. GET /trips 목록, GET /trips?id=N 상세, POST action=create|delete|add|remove. */
@WebServlet("/trips")
public class TripServlet extends HttpServlet {
    private final TripDAO dao = new TripDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int id = Params.intOf(req, "id", 0);
        try {
            if (id > 0) {
                TripPlan plan = dao.findPlan(id);
                if (plan == null) { resp.sendError(404, "존재하지 않는 일정입니다."); return; }
                req.setAttribute("plan", plan);
                req.setAttribute("items", dao.listItems(id));
                req.getRequestDispatcher("/WEB-INF/views/trip-detail.jsp").forward(req, resp);
            } else {
                req.setAttribute("plans", dao.listPlans());
                req.getRequestDispatcher("/WEB-INF/views/trips.jsp").forward(req, resp);
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = Params.str(req, "action");
        String ctx = req.getContextPath();
        try {
            switch (action) {
                case "create": {
                    String title = Params.str(req, "title");
                    LocalDate start = LocalDate.parse(Params.str(req, "start"));
                    LocalDate end = LocalDate.parse(Params.str(req, "end"));
                    if (title.isEmpty() || end.isBefore(start)) {
                        resp.sendRedirect(ctx + "/trips?error=invalid");
                        return;
                    }
                    dao.createPlan(title, start, end);
                    resp.sendRedirect(ctx + "/trips");
                    return;
                }
                case "delete":
                    dao.deletePlan(Params.intOf(req, "id", 0));
                    resp.sendRedirect(ctx + "/trips");
                    return;
                case "add": {
                    int planId = Params.intOf(req, "planId", 0);
                    String contentId = Params.str(req, "contentId");
                    TripPlan plan = dao.findPlan(planId);
                    int day = Params.intOf(req, "day", 1);
                    if (plan == null || day < 1 || day > plan.getDays()) { // 일차는 여행 일수 안에서만
                        resp.sendRedirect(ctx + "/place?id=" + contentId + "&msg=badday");
                        return;
                    }
                    boolean added = dao.addItem(planId, contentId, day, Params.str(req, "memo"));
                    resp.sendRedirect(ctx + "/place?id=" + contentId + "&msg=" + (added ? "added" : "dup"));
                    return;
                }
                case "remove": {
                    int planId = Params.intOf(req, "planId", 0);
                    dao.removeItem(Params.intOf(req, "itemId", 0));
                    resp.sendRedirect(ctx + "/trips?id=" + planId);
                    return;
                }
                default:
                    resp.sendError(400, "알 수 없는 요청입니다.");
            }
        } catch (java.time.format.DateTimeParseException e) {
            resp.sendRedirect(ctx + "/trips?error=invalid");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
