package vn.iotstar.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ViewController {

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/customer")
    public String customerChat() {
        return "customer";
    }

    @GetMapping("/agent")
    public String agentDashboard() {
        return "agent";
    }
}
