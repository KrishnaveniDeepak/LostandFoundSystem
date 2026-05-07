package org.example.controller;

import org.example.model.FoundItem;
import org.example.model.LostItem;
import org.example.service.MatchingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/match")
public class MatchController {

    @Autowired
    private MatchingService matchingService;

    @GetMapping("/viewmatches")
    public ResponseEntity<Map<String, List<FoundItem>>> viewMatches(@RequestParam String email) {
        Map<LostItem, List<FoundItem>> matches = matchingService.findMatchesForUser(email);
        Map<String, List<FoundItem>> result = new HashMap<>();

        for (Map.Entry<LostItem, List<FoundItem>> entry : matches.entrySet()) {
            result.put(entry.getKey().getDescription(), entry.getValue());
        }

        return ResponseEntity.ok(result);
    }
}