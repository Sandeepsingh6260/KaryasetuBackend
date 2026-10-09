package co.karyasetu.controller;

import co.karyasetu.common.ApiResponse;
import co.karyasetu.dto.request.CategoryRequest;
import co.karyasetu.dto.response.CategoryResponse;
import co.karyasetu.service.CategoryService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> getAllCategories() {
        List<CategoryResponse> list = categoryService.getAllCategories();
        return ResponseEntity.ok(ApiResponse.ok("Categories fetch ho gayi hain", list));
    }

    @GetMapping("/{slug}")
    public ResponseEntity<ApiResponse<CategoryResponse>> getCategoryBySlug(@PathVariable("slug") String slug) {
        CategoryResponse res = categoryService.getCategoryBySlug(slug);
        return ResponseEntity.ok(ApiResponse.ok("Category details", res));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<CategoryResponse>> createCategory(
        @Valid @RequestBody CategoryRequest request
    ) {
        CategoryResponse res = categoryService.createCategory(request);
        return ResponseEntity.ok(ApiResponse.ok("Category create ho gayi hai", res));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<CategoryResponse>> updateCategory(
        @PathVariable("id") Long id,
        @Valid @RequestBody CategoryRequest request
    ) {
        CategoryResponse res = categoryService.updateCategory(id, request);
        return ResponseEntity.ok(ApiResponse.ok("Category update ho gayi hai", res));
    }
}
