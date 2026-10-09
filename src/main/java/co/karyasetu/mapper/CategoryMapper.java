package co.karyasetu.mapper;

import co.karyasetu.dto.request.CategoryRequest;
import co.karyasetu.dto.response.CategoryResponse;
import co.karyasetu.model.Category;
import org.springframework.stereotype.Component;

@Component
public class CategoryMapper {

    public CategoryResponse toResponse(Category category, long activeLabourCount) {
        if (category == null) {
            return null;
        }
        return CategoryResponse.builder()
            .id(category.getId())
            .slug(category.getSlug())
            .nameEn(category.getNameEn())
            .nameHi(category.getNameHi())
            .icon(category.getIcon())
            .description(category.getDescription())
            .minDailyRate(category.getMinDailyRate())
            .maxDailyRate(category.getMaxDailyRate())
            .suggestedVisitCharge(category.getSuggestedVisitCharge())
            .active(category.isActive())
            .displayOrder(category.getDisplayOrder())
            .activeLabourCount(activeLabourCount)
            .build();
    }

    public void updateEntityFromRequest(Category category, CategoryRequest request) {
        if (category == null || request == null) {
            return;
        }
        category.setSlug(request.getSlug());
        category.setNameEn(request.getNameEn());
        category.setNameHi(request.getNameHi());
        category.setIcon(request.getIcon());
        category.setDescription(request.getDescription());
        category.setMinDailyRate(request.getMinDailyRate());
        category.setMaxDailyRate(request.getMaxDailyRate());
        category.setSuggestedVisitCharge(request.getSuggestedVisitCharge());
        category.setActive(request.isActive());
        category.setDisplayOrder(request.getDisplayOrder());
    }
}
