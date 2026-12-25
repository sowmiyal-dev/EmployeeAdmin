package com.emp;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.util.UUID;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {
    private final UserDAO dao;

    public AuthController(UserDAO dao) {
        this.dao = dao;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "redirect:/login.jsp";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "redirect:/register.jsp";
    }

    @GetMapping("/logout")
    public String logout(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        if (s != null) s.invalidate();
        return "redirect:/login.jsp";
    }

    @PostMapping("/register")
    public String register(@RequestParam(required = false) String username,
                           @RequestParam(required = false) String password,
                           HttpServletRequest req) {
        if (invalid(username, password)) return "redirect:/register.jsp?msg=invalid";
        HttpSession s = req.getSession(false);
        if (dao.hasUsers() && (s == null || s.getAttribute("user") == null)) {
            return "redirect:/login.jsp?msg=closed";
        }
        return dao.register(username.trim(), password)
                ? "redirect:/login.jsp?msg=registered"
                : "redirect:/register.jsp?msg=taken";
    }

    @PostMapping("/login")
    public String login(@RequestParam(required = false) String username,
                        @RequestParam(required = false) String password,
                        HttpServletRequest req) {
        if (invalid(username, password) || !dao.login(username.trim(), password)) {
            return "redirect:/login.jsp?msg=invalid";
        }
        req.getSession();
        req.changeSessionId();
        req.getSession().setAttribute("user", username.trim());
        req.getSession().setAttribute("token", UUID.randomUUID().toString());
        return "redirect:/employees";
    }

    private boolean invalid(String user, String pass) {
        return user == null || user.trim().isEmpty() || pass == null || pass.length() < 6;
    }
}
