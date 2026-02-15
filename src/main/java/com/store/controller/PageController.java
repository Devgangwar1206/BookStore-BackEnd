package com.store.controller;

import com.store.services.MyBookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;

@CrossOrigin(origins = "http://localhost:5173")
@Controller
public class PageController {

    @Autowired
    private MyBookService myBookService;   // ✅ injected properly

    @GetMapping("/cart")
    public String cart(Model model) {
        model.addAttribute("myBook", myBookService.getAllBooks());
        return "myBooks";
    }
    

    @GetMapping("/payment-success")
    public String paymentSuccess() {
        return "payment_success";  // loads payment_success.html
    }
}
