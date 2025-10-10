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

    private void writeBadRequest(HttpServletResponse response, String message) {
        try {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("Bad request: " + message);
        } catch (Exception ignored) {
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) {
        try {
            String mode = request.getParameter("mode");
            if (mode != null && mode.equals("cache")) {
                request.getRequestDispatcher("/cache").forward(request, response);
                return;
            } else if (mode != null && mode.equals("csv")) {
                request.getRequestDispatcher("/csv").forward(request, response);
                return;
            }
            writeBadRequest(response, "Unknown mode: " + mode);
        } catch (ServletException e) {
            writeBadRequest(response, e.getMessage());
        } catch (Exception e) {
            writeInternalError(response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) {
        try {
            request.getRequestDispatcher("/areaCheck").forward(request, response);
        } catch (ServletException e) {
            writeBadRequest(response, e.getMessage());
        } catch (Exception e) {
            writeInternalError(response);
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) {
        try {
            request.getRequestDispatcher("/cache").forward(request, response);
        } catch (ServletException e) {
            writeBadRequest(response, e.getMessage());
        } catch (Exception e) {
            writeInternalError(response);
        }
    }
}
