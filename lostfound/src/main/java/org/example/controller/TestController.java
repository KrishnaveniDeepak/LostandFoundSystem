package org.example.controller;

import jakarta.servlet.http.HttpSession;
import org.example.model.Admin;
import org.example.model.FoundItem;
import org.example.model.LostItem;
import org.example.model.Login;
import org.example.repository.AdminRepository;
import org.example.repository.FoundItemRepository;
import org.example.repository.LostItemRepository;
import org.example.repository.LoginRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class TestController {

    @Autowired
    private LoginRepository loginRepository;
    @Autowired
    private LostItemRepository lostItemRepository;
    @Autowired
    private FoundItemRepository foundItemRepository;
    @Autowired
    private AdminRepository adminRepository;

    @GetMapping("/")
    public String choosePage() {
        return "choose";
    }

    @GetMapping("/adminlogin")
    public String adminLoginPage() {
        return "adminlogin";
    }

    @GetMapping("/adminsign")
    public String adminSignPage() {
        return "adminsign";
    }

    @PostMapping("/adminsignup")
    public String signupAdmin(@RequestParam("email") String email,
                              @RequestParam("username") String username,
                              @RequestParam("password") String password,
                              @RequestParam("location") String location,
                              Model model) {

        if (loginRepository.findByEmail(email) != null) {
            model.addAttribute("error", "Email already registered. Please login.");
            return "adminsignup";
        }

        Admin admin = new Admin();
        admin.setEmail(email);
        admin.setUsername(username);
        admin.setPassword(password);
        admin.setLocation(location);

        adminRepository.save(admin);

        return "redirect:/adminlogin";
    }

    @PostMapping("/log")
    public String loginAdmin(@RequestParam("email") String email,
                             @RequestParam("password") String password,
                             Model model, HttpSession session) {

        Admin admin = adminRepository.findByEmail(email);
        if (admin == null) {
            model.addAttribute("error", "Email is not registered!");
            return "adminlogin";
        }

        if (admin.getPassword().equals(password)) {
            session.setAttribute("email", admin.getEmail());
            session.setAttribute("username", admin.getUsername());
            session.setAttribute("location", admin.getLocation());
            return "redirect:/admin_dashboard";
        } else {
            model.addAttribute("error", "Invalid credentials!");
            return "adminlogin";
        }
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/signup")
    public String signUpPage() {
        return "signup";
    }

    @PostMapping("/signup")
    public String signupUser(@RequestParam("email") String email,
                             @RequestParam("username") String username,
                             @RequestParam("password") String password,
                             Model model) {

        if (loginRepository.findByEmail(email) != null) {
            model.addAttribute("error", "Email already registered. Please login.");
            return "signup";
        }

        Login login = new Login();
        login.setEmail(email);
        login.setUsername(username);
        login.setPassword(password);

        loginRepository.save(login);

        return "redirect:/";
    }

    @PostMapping("/login")
    public String loginUser(@RequestParam("email") String email,
                            @RequestParam("password") String password,
                            Model model, HttpSession session) {

        Login login = loginRepository.findByEmail(email);
        if (login == null) {
            model.addAttribute("error", "Email is not registered!");
            return "login";
        }

        if (login.getPassword().equals(password)) {
            session.setAttribute("email", login.getEmail());
            session.setAttribute("username", login.getUsername());
            return "redirect:/dashboard";
        } else {
            model.addAttribute("error", "Invalid credentials!");
            return "login";
        }
    }

    @GetMapping("/dashboard")
    public String dashboardPage(HttpSession session, Model model) {
        String username = (String) session.getAttribute("username");
        model.addAttribute("username", username);
        return "dashboard";
    }

    @GetMapping("/reportlost")
    public String reportLostPage() {
        return "reportlost";
    }

    @PostMapping("/report-lost")
    public String submitLostItem(@RequestParam("description") String description,
                                 @RequestParam("category") String category,
                                 @RequestParam("contactInfo") String contactInfo,
                                 Model model, HttpSession session,
                                 RedirectAttributes redirectAttributes) {

        String email = (String) session.getAttribute("email");
        if (email == null) {
            model.addAttribute("error", "You must be logged in to report a lost item.");
            return "login";
        }

        Login user = loginRepository.findByEmail(email);

        LostItem lostItem = new LostItem(description, category, contactInfo, user);
        lostItemRepository.save(lostItem);

        redirectAttributes.addFlashAttribute("message", "Lost item reported successfully!");
        return "redirect:/dashboard";
    }

    @GetMapping("/reportfound")
    public String reportFoundPage() {
        return "reportfound";
    }

    @PostMapping("/report-found")
    public String submitFoundItem(@RequestParam("description") String description,
                                  @RequestParam("category") String category,
                                  @RequestParam("location") String location,
                                  HttpSession session,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {

        String email = (String) session.getAttribute("email");
        if (email == null) {
            model.addAttribute("error", "You must be logged in to report a found item.");
            return "login";
        }

        Login user = loginRepository.findByEmail(email);

        FoundItem foundItem = new FoundItem(description, category, location, user);
        foundItemRepository.save(foundItem);

        redirectAttributes.addFlashAttribute("message", "Found item reported successfully!");
        return "redirect:/dashboard";
    }

    @GetMapping("/viewmatches")
    public String viewMatchesPage() {
        return "viewmatches";
    }

    @GetMapping("/mylostitems")
    public String showMyLostItems(Model model, HttpSession session) {
        String userEmail = (String) session.getAttribute("email");

        if (userEmail == null) {
            return "redirect:/login";
        }

        Login user = loginRepository.findByEmail(userEmail);
        if (user == null) {
            return "error";
        }

        List<LostItem> lostItems = lostItemRepository.findByUserEmail(userEmail);
        model.addAttribute("lostItems", lostItems);

        return "mylostitems";
    }

    @GetMapping("/myfounditems")
    public String getFoundItems(HttpSession session, Model model) {
        String loggedInUserEmail = (String) session.getAttribute("email");

        if (loggedInUserEmail == null) {
            return "redirect:/login";
        }

        List<FoundItem> foundItems = foundItemRepository.findByUserEmail(loggedInUserEmail);
        model.addAttribute("foundItems", foundItems);

        if (foundItems.isEmpty()) {
            model.addAttribute("message", "No found items to display.");
        }

        return "myfounditems";
    }



}