package co.karyasetu.dto.response;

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
public class CategoryResponse {
    private Long id;
    private String slug;
    private String nameEn;
    private String nameHi;
    private String icon;
    private String description;
    private int minDailyRate;
    private int maxDailyRate;
    private int suggestedVisitCharge;
    private boolean active;
    private int displayOrder;
    private long activeLabourCount;
}
