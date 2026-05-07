package org.example.service;

import org.example.model.Admin;
import org.example.model.FoundItem;
import org.example.model.LostItem;
import org.example.repository.AdminRepository;
import org.example.repository.FoundItemRepository;
import org.example.repository.LostItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class adminMatchingService {

    @Autowired
    private LostItemRepository lostItemRepository;

    @Autowired
    private FoundItemRepository foundItemRepository;

    @Autowired
    private AdminRepository adminRepository;

    public Map<LostItem, List<FoundItem>> findMatchesForAdmin(String adminEmail) {
        Map<LostItem, List<FoundItem>> matchedItems = new HashMap<>();


        Admin admin = adminRepository.findByEmail(adminEmail);
        if (admin == null) {
            return matchedItems;
        }
        String adminLocation = admin.getLocation();

        List<LostItem> allLostItems = lostItemRepository.findAll();
        List<FoundItem> foundItemsInLocation = foundItemRepository.findByLocation(adminLocation);

        for (LostItem lostItem : allLostItems) {
            List<FoundItem> matchingFoundItems = new ArrayList<>();

            for (FoundItem foundItem : foundItemsInLocation) {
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
