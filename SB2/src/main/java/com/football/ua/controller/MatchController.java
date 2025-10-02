package com.football.ua.controller;

import com.football.ua.exception.BadRequestException;
import com.football.ua.exception.NotFoundException;
import com.football.ua.model.Match;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import jakarta.validation.Valid;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import org.springframework.http.*;
import org.springframework.web.client.*;

import java.util.Map;
import java.util.*;

@RestController
@RequestMapping("/api/matches")
public class MatchController {
    private static final Map<Long, Match> db = new LinkedHashMap<>();
    private static long idSeq = 1;

    @GetMapping
    public List<Match> list() { return new ArrayList<>(db.values()); }

    @GetMapping("/{id}")
    public Match one(@PathVariable Long id) {
        var m = db.get(id);
        if (m == null) throw new NotFoundException("Match not found");
        return m;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Match create(@Valid @RequestBody Match body) {
        body.id = idSeq++;
        if (body.homeScore == null) body.homeScore = 0;
        if (body.awayScore == null) body.awayScore = 0;
        db.put(body.id, body);
        return body;
    }

    @PatchMapping("/{id}/score")
    public Match updateScore(@PathVariable Long id, @RequestBody Map<String,Integer> body) {
        var m = db.get(id);
        if (m == null) throw new NotFoundException("Match not found");
        if (body.containsKey("homeScore")) m.homeScore = body.get("homeScore");
        if (body.containsKey("awayScore")) m.awayScore = body.get("awayScore");
        return m;
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        if (db.remove(id) == null) throw new NotFoundException("Match not found");
    }

    @GetMapping("/teams/info")
    public Map<String,Object> teamInfo(@RequestParam String name) {
        String encoded = URLEncoder.encode(name, StandardCharsets.UTF_8);
        String url = "https://en.wikipedia.org/api/rest_v1/page/summary/" + encoded;

        HttpHeaders headers = new HttpHeaders();
        headers.set("User-Agent", "FootballApp/1.0 (localhost; coursework)");
        headers.setAccept(java.util.List.of(MediaType.APPLICATION_JSON));
        HttpEntity<Void> req = new HttpEntity<>(headers);

        try {
            ResponseEntity<Map> resp = new RestTemplate().exchange(url, HttpMethod.GET, req, Map.class);
            if (resp.getBody() == null) throw new BadRequestException("External API returned empty body");
            return (Map<String,Object>) resp.getBody();
        } catch (HttpClientErrorException.NotFound e) {
            throw new NotFoundException("Team page not found: " + name);
        } catch (RestClientException e) {
            throw new BadRequestException("External API error: " + e.getClass().getSimpleName());
        }
    }
}


