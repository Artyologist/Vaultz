package com.example.vaultz;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    private final UserRepository userRepository;

    public AuthController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // LOGIN HANDLER
    @PostMapping("/login")
    public String login(
            @RequestParam String username,
            @RequestParam String password,
            HttpSession session) {

        User user = userRepository.findByUsername(username);

        if (user != null && user.getPasswordHash().equals(password)) {
            session.setAttribute("loggedInUser", user);
            return "redirect:/";
        }

        return "redirect:/login?error";
    }

    // REGISTER HANDLER
    @PostMapping("/register")
    public String register(
            @RequestParam String username,
            @RequestParam String email,
            @RequestParam String password) {

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPasswordHash(password); // (plain for now – OK for mini project)

        userRepository.save(user);

        return "redirect:/login?success";
    }
}
