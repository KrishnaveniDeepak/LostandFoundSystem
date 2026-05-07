package org.example.service;

import org.example.model.FoundItem;
import org.example.model.LostItem;
import org.example.repository.FoundItemRepository;
import org.example.repository.LostItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class MatchingService {

    @Autowired
    private LostItemRepository lostItemRepository;

    @Autowired
    private FoundItemRepository foundItemRepository;

    public Map<LostItem, List<FoundItem>> findMatchesForUser(String userEmail) {
        Map<LostItem, List<FoundItem>> matchedItems = new HashMap<>();

        List<LostItem> userLostItems = lostItemRepository.findByUserEmail(userEmail);
        List<FoundItem> allFoundItems = foundItemRepository.findAll();

        for (LostItem lostItem : userLostItems) {
            List<FoundItem> matchingFoundItems = new ArrayList<>();

            for (FoundItem foundItem : allFoundItems) {
                double score = calculateMatchScore(lostItem.getDescription(), foundItem.getDescription());

                if (score >= 0.5) {
                    matchingFoundItems.add(foundItem);
                }
            }

            if (!matchingFoundItems.isEmpty()) {
                matchedItems.put(lostItem, matchingFoundItems);
            }
        }

        return matchedItems;
    }

    private double calculateMatchScore(String lostDescription, String foundDescription) {
        Set<String> lostTokens = new HashSet<>(Arrays.asList(lostDescription.toLowerCase().split("\\s+")));
        Set<String> foundTokens = new HashSet<>(Arrays.asList(foundDescription.toLowerCase().split("\\s+")));

        Set<String> intersection = new HashSet<>(lostTokens);
        intersection.retainAll(foundTokens);

        Set<String> union = new HashSet<>(lostTokens);
        union.addAll(foundTokens);

        if (union.isEmpty()) return 0.0;

        return (double) intersection.size() / union.size();
    }
}