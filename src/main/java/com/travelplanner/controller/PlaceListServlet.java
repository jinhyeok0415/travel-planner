package com.travelplanner.controller;

import com.travelplanner.dao.PlaceDAO;
import com.travelplanner.model.PlaceSearch;
import com.travelplanner.util.Codes;
import com.travelplanner.util.Params;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.SQLException;

/** 관광지 검색·필터·정렬·페이징. /places 는 전체, /favorites 는 즐겨찾기만 같은 로직으로 처리. */
@WebServlet({"/places", "/favorites"})
public class PlaceListServlet extends HttpServlet {
    private final PlaceDAO dao = new PlaceDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        boolean fav = req.getServletPath().equals("/favorites");
        PlaceSearch s = new PlaceSearch();
        s.setKeyword(Params.str(req, "q"));
        s.setAreaCode(Params.intOf(req, "area", 0));
        s.setContentTypeId(Params.intOf(req, "type", 0));
        s.setSort(Params.str(req, "sort"));
        s.setPage(Params.intOf(req, "page", 1));
        s.setOnlyFavorite(fav);
        try {
            int total = dao.count(s);
            int totalPages = Math.max(1, (int) Math.ceil(total / (double) s.getSize()));
            if (s.getPage() > totalPages) s.setPage(totalPages);
            req.setAttribute("places", dao.search(s));
            req.setAttribute("total", total);
            req.setAttribute("totalPages", totalPages);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        req.setAttribute("s", s);
        req.setAttribute("areas", Codes.AREAS);
        req.setAttribute("types", Codes.TYPES);
        req.setAttribute("favMode", fav);
        req.getRequestDispatcher("/WEB-INF/views/places.jsp").forward(req, resp);
    }
}
