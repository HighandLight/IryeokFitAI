package com.parkjunhyung.IryeokFitAi.domain.page.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class PageController {
    private final String cdnDomain;

    public PageController(@Value("${spring.cloud.aws.s3.cdn-domain}") String cdnDomain) {
        this.cdnDomain = cdnDomain;
    }

    @GetMapping("/")
    public String showLandingPage() {
        return "landing";
    }

    @GetMapping("/signin")
    public String showSignInPage() {
        return "signin";
    }

    @GetMapping("/signup")
    public String showSignUpPage() {
        return "signup";
    }

    @GetMapping("/resume/new")
    public String showResumeUploadPage() {
        return "resume/new";
    }

    @GetMapping({"/reports", "/reports/{reportId:[0-9]+}"})
    public String showReportsPage(Model model) {
        model.addAttribute("resumeImageOrigin", "https://" + cdnDomain);
        return "reports/index";
    }

    @GetMapping("/index")
    public String redirectLegacyIndex() {
        return "redirect:/resume/new";
    }

    @GetMapping({"/report", "/report.html"})
    public String redirectLegacyReport(@RequestParam(required = false) Long reportId) {
        return reportId != null ? "redirect:/reports/" + reportId : "redirect:/reports";
    }
}
