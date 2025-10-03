package se.ifmo.api.dots;


import se.ifmo.api.hit.HitRequest;
import se.ifmo.api.hit.HitResponse;

public record Dot(HitRequest req, HitResponse res) {
    public String json() {
        return """
                {"req": %s, "resp": %s}""".formatted(req.json(), res.json());
    }
}
