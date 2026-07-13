package com.maka.hotelmaka.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AuthController {

    @GetMapping("/sin-permiso")
    public String sinPermiso() {
        return "sin-permiso";
    }
}