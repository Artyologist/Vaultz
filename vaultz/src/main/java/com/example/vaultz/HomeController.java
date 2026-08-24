package com.example.vaultz;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class HomeController {

    private final FileRepository fileRepository;

    public HomeController(FileRepository fileRepository) {
        this.fileRepository = fileRepository;
    }

    // HOME PAGE
    @GetMapping("/")
    public String home(HttpSession session, Model model) {

        User user = (User) session.getAttribute("loggedInUser");

        if (user != null) {
            model.addAttribute("isLoggedIn", true);
            model.addAttribute("welcomeMsg", "Welcome, " + user.getUsername());

            model.addAttribute(
                "files",
                fileRepository.findByUserId(user.getId())
            );
        } else {
            model.addAttribute("isLoggedIn", false);
        }

        return "Home";
    }

    // LOGIN PAGE (GET ONLY)
    @GetMapping("/login")
    public String loginPage() {
        return "LoginPage";
    }

    // REGISTER PAGE
    @GetMapping("/login/register")
    public String registerPage() {
        return "RegisterPage";
    }

    // FILE PAGE
    @GetMapping("/files")
    public String filePage(HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) {
            return "redirect:/login";
        }
        return "FilePage";
    }
}
