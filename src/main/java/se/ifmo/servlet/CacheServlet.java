package se.ifmo.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import se.ifmo.api.dots.Dot;
import se.ifmo.api.dots.DotsRequest;
import se.ifmo.api.dots.DotsResponse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

public class CacheServlet extends HttpServlet {
    private void processPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Dot dot = (Dot) request.getAttribute("pointResult");

        @SuppressWarnings("unchecked")
        LinkedList<Dot> points =
                (LinkedList<Dot>) request.getServletContext().getAttribute("dots");

        if (points == null) {
            points = new LinkedList<>();
            request.getServletContext().setAttribute("dots", points);
        }

        points.add(dot);

        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/json");
        response.getWriter().write(dot.json());
    }

    private void processGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        DotsRequest req = new DotsRequest(
                Integer.parseInt(request.getParameter("page")),
                Integer.parseInt(request.getParameter("size"))
        );

        @SuppressWarnings("unchecked")
        LinkedList<Dot> dots =
                (LinkedList<Dot>) request.getServletContext().getAttribute("dots");
        if (dots == null) {
            dots = new LinkedList<>();
            request.getServletContext().setAttribute("dots", dots);
        }

        int from = (req.page() - 1) * req.size();
        int to = Math.min(req.page() * req.size(), dots.size());

        if (dots.isEmpty() || from >= dots.size()) {
            response.setStatus(HttpServletResponse.SC_OK);
            response.setContentType("application/json");
            response.getWriter().write(new DotsResponse(req.page(), req.size(), false, false,
                    Collections.emptyList()).json());
            return;
        }

        List<Dot> retrievedDots = new ArrayList<>(dots.subList(from, Math.min(to, dots.size())));

        boolean hasBefore = req.page() != 1;
        boolean hasNext = to != dots.size();

        String json = new DotsResponse(req.page(), req.size(), hasBefore, hasNext, retrievedDots).json();

        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/json");
        response.getWriter().write(json);
    }

    private void processDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        request.getServletContext().setAttribute("dots", new LinkedList<>());
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("text/plain");
        response.getWriter().write("Successfully deleted.");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        processGet(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        processPost(request, response);
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException{
        processDelete(request, response);
    }
}
