package com.bkash.bkash_clone.controller;



import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    @GetMapping("/")
    public String index() {
        return "forward:/index.html";
    }

    @GetMapping("/dashboard")
    public String dashboard() {
        return "forward:/dashboard.html";
    }

    @GetMapping("/send-money")
    public String sendMoney() {
        return "forward:/send-money.html";
    }

    @GetMapping("/cash-out")
    public String cashOut() {
        return "forward:/cash-out.html";
    }

    @GetMapping("/cash-in")
    public String cashIn() {
        return "forward:/cash-in.html";
    }

    @GetMapping("/recharge")
    public String recharge() {
        return "forward:/recharge.html";
    }

    @GetMapping("/payment")
    public String payment() {
        return "forward:/payment.html";
    }

    @GetMapping("/history")
    public String history() {
        return "forward:/history.html";
    }

    @GetMapping("/profile")
    public String profile() {
        return "forward:/profile.html";
    }
}