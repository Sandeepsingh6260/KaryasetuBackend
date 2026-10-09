package co.karyasetu.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CategoryRequest {

    @NotBlank(message = "Slug zaroori hai")
    private String slug;

    @NotBlank(message = "English name zaroori hai")
    private String nameEn;

    @NotBlank(message = "Hindi name zaroori hai")
    private String nameHi;

    private String icon;
    private String description;
    private int minDailyRate;
    private int maxDailyRate;
    private int suggestedVisitCharge;
    private boolean active;
    private int displayOrder;
}
