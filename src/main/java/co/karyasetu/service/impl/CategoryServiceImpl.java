package co.karyasetu.service.impl;

import co.karyasetu.dto.request.CategoryRequest;
import co.karyasetu.dto.response.CategoryResponse;
import co.karyasetu.exception.NotFoundException;
import co.karyasetu.mapper.CategoryMapper;
import co.karyasetu.model.Category;
import co.karyasetu.repository.CategoryRepository;
import co.karyasetu.repository.LabourProfileRepository;
import co.karyasetu.service.CategoryService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final LabourProfileRepository labourProfileRepository;
    private final CategoryMapper categoryMapper;

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllCategories() {
        return categoryRepository.findByActiveTrueOrderByDisplayOrderAsc().stream()
            .map(c -> {
                long count = labourProfileRepository.findByOnlineTrue().stream()
                    .filter(p -> c.getSlug().equalsIgnoreCase(p.getCategoryId()))
                    .count();
                return categoryMapper.toResponse(c, count);
            })
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CategoryResponse getCategoryBySlug(String slug) {
        Category category = categoryRepository.findBySlug(slug)
            .orElseThrow(() -> new NotFoundException("Category nahi mili: " + slug));
        long count = labourProfileRepository.findByOnlineTrue().stream()
            .filter(p -> category.getSlug().equalsIgnoreCase(p.getCategoryId()))
            .count();
        return categoryMapper.toResponse(category, count);
    }

    @Override
    @Transactional
    public CategoryResponse createCategory(CategoryRequest request) {
        Category category = new Category();
        categoryMapper.updateEntityFromRequest(category, request);
        Category saved = categoryRepository.save(category);
        return categoryMapper.toResponse(saved, 0);
    }

    @Override
    @Transactional
    public CategoryResponse updateCategory(Long id, CategoryRequest request) {
        Category category = categoryRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Category nahi mili"));
        categoryMapper.updateEntityFromRequest(category, request);
        Category saved = categoryRepository.save(category);
        return categoryMapper.toResponse(saved, 0);
    }
}
