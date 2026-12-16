package com.dpt.demo;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.util.HtmlUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class SessionController {

    @GetMapping("/user")
    public String user(HttpSession session, Model model) {
        Object authenticatedUser = session.getAttribute("authenticatedUser");

        if (authenticatedUser == null) {
            return "redirect:/login";
        }

        model.addAttribute("username", HtmlUtils.htmlEscape(String.valueOf(authenticatedUser)));
        return "user";
    }

    @PostMapping("/logout")
    public String logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);

        if (session != null) {
            session.invalidate();
        }

        return "redirect:/login";
    }
}
