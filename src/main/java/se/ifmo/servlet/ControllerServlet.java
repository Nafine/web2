package se.ifmo.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class ControllerServlet extends HttpServlet {
    private void writeInternalError(HttpServletResponse response) {
        try {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("Internal server error.");
        } catch (Exception ignored) {
        }
    }

    private void writeBadRequest(HttpServletResponse response) {
        try {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("Bad request.");
        } catch (Exception ignored) {
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) {
        try {
            request.getRequestDispatcher("/cache").forward(request, response);
        } catch (ServletException e) {
            writeBadRequest(response);
        } catch (Exception e) {
            writeInternalError(response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) {
        try{
            request.getRequestDispatcher("/areaCheck").forward(request, response);
        } catch (ServletException e) {
            writeBadRequest(response);
        } catch (Exception e) {
            writeInternalError(response);
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) {
        try{
            request.getRequestDispatcher("/cache").forward(request, response);
        } catch (ServletException e) {
            writeBadRequest(response);
        } catch (Exception e) {
            writeInternalError(response);
        }
    }
}
