package com.shiguang.takeout.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AuthController {

    @GetMapping("/login")
    public String loginPage() { return "login"; }

    @GetMapping("/register")
    public String registerPage() { return "register"; }

    @GetMapping("/index")
    public String indexPage() { return "index"; }

    @GetMapping("/")
    public String root() { return "redirect:/login"; }
}