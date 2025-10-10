package se.ifmo.api.dots;


import se.ifmo.api.hit.HitRequest;
import se.ifmo.api.hit.HitResponse;

import java.util.Locale;

public record Dot(HitRequest req, HitResponse res) {
    public String json() {
        return """
                {"req": %s, "resp": %s}""".formatted(req.json(), res.json());
    }

    public String csv() {
        return String.format(Locale.US, "%f,%f,%f,%b,%s,%d",
                req.x(), req.y(), req.r(),
                res.hit(), res.timestamp().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                res.execTime());
    }
}
