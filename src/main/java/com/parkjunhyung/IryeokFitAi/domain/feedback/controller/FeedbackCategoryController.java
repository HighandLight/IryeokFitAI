package com.parkjunhyung.IryeokFitAi.domain.feedback.controller;

import com.parkjunhyung.IryeokFitAi.domain.feedback.entity.FeedbackCategory;
import com.parkjunhyung.IryeokFitAi.domain.feedback.service.FeedbackCategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/feedback-categories")
@RequiredArgsConstructor
public class FeedbackCategoryController {
    private final FeedbackCategoryService feedbackCategoryService;

    @GetMapping
    public ResponseEntity<List<FeedbackCategory>> getAllCategories() {
        return ResponseEntity.ok(feedbackCategoryService.getAllCategories());
    }
}
