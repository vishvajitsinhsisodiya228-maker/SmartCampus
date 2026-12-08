
package com.smartcampus.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class StudentInformationController {

    @GetMapping("/student/facilities")
    public String facilities() {
        return "student/facilities";
    }

    @GetMapping("/student/help-support")
    public String helpSupport() {
        return "student/help-support";
    }
}
