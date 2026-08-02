package com.label.bookstore3399.controller;

import com.label.bookstore3399.api.ApiResponse;
import com.label.bookstore3399.dto.SimpleNameRequest;
import com.label.bookstore3399.dto.TagResponse;
import com.label.bookstore3399.service.TagService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/tags")
public class TagController {

    private final TagService tagService;

    public TagController(TagService tagService) {
        this.tagService = tagService;
    }

    @GetMapping
    public ApiResponse<List<TagResponse>> list() {
        return ApiResponse.success(tagService.listMine());
    }

    @PostMapping
    public ApiResponse<TagResponse> create(@Valid @RequestBody SimpleNameRequest request) {
        return ApiResponse.success(tagService.create(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<TagResponse> update(@PathVariable Long id,
                                           @Valid @RequestBody SimpleNameRequest request) {
        return ApiResponse.success(tagService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        tagService.delete(id);
        return ApiResponse.success();
    }
}
