package com.travelplanner.controller;

import com.travelplanner.dao.FavoriteDAO;
import com.travelplanner.dao.PlaceDAO;
import com.travelplanner.dao.TripDAO;
import com.travelplanner.util.Codes;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/home")
public class HomeServlet extends HttpServlet {
    private final PlaceDAO placeDAO = new PlaceDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.setAttribute("total", placeDAO.total());
            req.setAttribute("favCount", new FavoriteDAO().count());
            req.setAttribute("planCount", new TripDAO().countPlans());
            req.setAttribute("recommended", placeDAO.recommend(0, 6));
            req.setAttribute("areas", Codes.AREAS);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        req.getRequestDispatcher("/WEB-INF/views/home.jsp").forward(req, resp);
    }
}
