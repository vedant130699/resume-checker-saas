package com.resumechecker.saas.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class AnalyzeController {

    @PostMapping("/analyze")
    public Map<String, Object> analyze(@RequestBody Map<String, String> body){
        String resume = body.get("resumeText");
        String jd = body.get("jobDescription");

        Set<String> resumeWords = extract(resume);
        Set<String> jdWords = extract(jd);

        Set<String> matched = new HashSet<>(jdWords);
        matched.retainAll(resumeWords);

        Set<String> missing = new HashSet<>(jdWords);
        missing.removeAll(resumeWords);

        int score = jdWords.isEmpty() ? 0 :
                (matched.size() * 100) / jdWords.size();

        Map<String, Object> response = new HashMap<>();
        response.put("score", score);
        response.put("matched", matched);
        response.put("missing", missing);

        return response;
    }

    private Set<String> extract(String text) {
        return Arrays.stream(text.toLowerCase()
                .replaceAll("[^a-z ]", "")
                .split("\\s+"))
                .filter(w -> w.length() > 2)
                .collect(Collectors.toSet());
    }
}
