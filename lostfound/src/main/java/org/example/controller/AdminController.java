package org.example.controller;

import org.example.model.LostItem;
import org.example.model.FoundItem;
import org.example.service.adminMatchingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpSession;
import java.util.List;
import java.util.Map;

@Controller
public class AdminController {

    @Autowired
    private adminMatchingService adminmatchingService;

    @GetMapping("/admin_dashboard")
    public String viewAdminDashboard(Model model, HttpSession session) {

        String email = (String) session.getAttribute("email");
        if (email == null) {
            return "redirect:/adminlogin";
        }


        Map<LostItem, List<FoundItem>> matchedItems = adminmatchingService.findMatchesForAdmin(email);


        model.addAttribute("matchedItems", matchedItems);

        return "admin_dashboard";
    }
}
