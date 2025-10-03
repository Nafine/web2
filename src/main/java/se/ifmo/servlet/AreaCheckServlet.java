package se.ifmo.servlet;

import com.google.gson.Gson;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import se.ifmo.api.dots.Dot;
import se.ifmo.api.hit.HitRequest;

import java.io.IOException;
import java.time.LocalDateTime;

public class AreaCheckServlet extends HttpServlet {
    private final Gson gson = new Gson();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        long startTime = System.nanoTime();

        try {
            HitRequest hitRequest = gson.fromJson(request.getReader(), HitRequest.class);

            boolean isHit = checkHit(hitRequest.x(), hitRequest.y(), hitRequest.r());

            Dot dot = new Dot(
                    hitRequest,
                    new se.ifmo.api.hit.HitResponse(isHit,
                            LocalDateTime.now(),
                            System.nanoTime() - startTime)
            );

            request.setAttribute("pointResult", dot);
            request.getRequestDispatcher("/cache?mode=put").forward(request, response);
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("Invalid input parameters");
        }
    }

    private boolean checkHit(double x, double y, double r) {
        return (Math.abs(x) <= r && Math.abs(y) <= r && (
                (x >= 0 && y >= 0 && (x * x + y * y <= r * r / 4)) ||
                        (x <= 0 && x >= -r/2 && y >= 0 && y <= r) ||
                        (x <= 0 && y <= 0 && (Math.abs(x) + Math.abs(y) <= r/2)))
        );
    }
}
