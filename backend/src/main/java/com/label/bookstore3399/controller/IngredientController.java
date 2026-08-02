package com.label.bookstore3399.controller;

import com.label.bookstore3399.api.ApiResponse;
import com.label.bookstore3399.dto.IngredientResponse;
import com.label.bookstore3399.dto.PurchaseNoteRequest;
import com.label.bookstore3399.dto.PurchaseNoteResponse;
import com.label.bookstore3399.service.IngredientService;
import com.label.bookstore3399.service.PurchaseNoteService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/ingredients")
public class IngredientController {

    private final IngredientService ingredientService;
    private final PurchaseNoteService purchaseNoteService;

    public IngredientController(IngredientService ingredientService, PurchaseNoteService purchaseNoteService) {
        this.ingredientService = ingredientService;
        this.purchaseNoteService = purchaseNoteService;
    }

    @GetMapping
    public ApiResponse<List<IngredientResponse>> list(@RequestParam(required = false) String keyword) {
        return ApiResponse.success(ingredientService.list(keyword));
    }

    @GetMapping("/{ingredientId}/purchase-notes")
    public ApiResponse<List<PurchaseNoteResponse>> listNotes(@PathVariable Long ingredientId) {
        return ApiResponse.success(purchaseNoteService.listByIngredient(ingredientId));
    }

    @PostMapping("/{ingredientId}/purchase-notes")
    public ApiResponse<PurchaseNoteResponse> createNote(@PathVariable Long ingredientId,
                                                        @Valid @RequestBody PurchaseNoteRequest request) {
        return ApiResponse.success(purchaseNoteService.create(ingredientId, request));
    }
}
