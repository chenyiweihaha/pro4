package com.petgame.controller;

import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.petgame.model.User;
import com.petgame.service.UserService;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public Map<String, Object> register(@RequestParam String username, @RequestParam String password) {
        Map<String, Object> res = new HashMap<>();
        boolean success = userService.register(username, password);
        if (!success) {
            res.put("success", false);
            res.put("message", "username存在した！");
        } else {
            res.put("success", true);
            res.put("message", "ログインしてください！");
        }
        return res;
    }

    @PostMapping("/login")
    public Map<String, Object> login(@RequestParam String username, @RequestParam String password, HttpSession session) {
        Map<String, Object> res = new HashMap<>();
        User user = userService.login(username, password);
        if (user != null) {
            session.setAttribute("currentUser", username);
            res.put("success", true);
            res.put("hasPet", user.getCurrentPet() != null);
            res.put("message", "登録成功！");
        } else {
            res.put("success", false);
            res.put("message", "error！");
        }
        return res;
    }
    
    @GetMapping("/current")
    public Map<String, Object> current(HttpSession session) {
        Map<String, Object> res = new HashMap<>();
        String username = (String) session.getAttribute("currentUser");
        if (username != null) {
            User user = userService.getUserByUsername(username);
            res.put("loggedIn", true);
            res.put("username", username);
            res.put("hasPet", user != null && user.getCurrentPet() != null);
        } else {
            res.put("loggedIn", false);
        }
        return res;
    }
}
