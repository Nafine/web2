package se.ifmo.servlet;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import se.ifmo.api.dots.Dot;

import java.io.IOException;
import java.util.LinkedList;

public class CsvServlet extends HttpServlet {
    @Override
    public void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        @SuppressWarnings("unchecked")
        LinkedList<Dot> dots =
                (LinkedList<Dot>) getServletContext().getAttribute("dots");

        response.setContentType("text/plain");
        response.setHeader("Content-Disposition", "attachment; filename=\"points.csv\"");
        response.getWriter().println("x,y,r,hit,requestTime,execTime");
        if (dots == null) {
            response.getWriter().flush();
            return;
        }
        for (Dot dot : dots) {
            response.getWriter().println(dot.csv());
        }
        response.getWriter().flush();
    }
}