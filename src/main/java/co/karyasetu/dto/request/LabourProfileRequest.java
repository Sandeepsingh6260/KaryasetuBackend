package co.karyasetu.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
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
public class LabourProfileRequest {

    @NotNull
    @Size(max = 120)
    private String name;

    @NotNull
    @Size(max = 30)
    private String phone;

    @NotBlank
    @Size(max = 60)
    private String categoryId;

    @Min(0)
    @Max(60)
    private int experienceYears;

    @NotNull
    @Size(max = 120)
    private String area;

    @NotNull
    @Size(max = 120)
    private String city;

    @Min(1)
    @Max(100)
    private int serviceRadiusKm;

    @NotNull
    @Size(max = 1000)
    private String about;

    @NotNull
    @Size(max = 30)
    private List<@Size(max = 60) String> skills;

    @Min(0)
    @Max(100000)
    private int dailyRate;

    @Min(0)
    @Max(100000)
    private int halfDayRate;

    @Min(0)
    @Max(100000)
    private int visitCharge;

    private boolean isOnline;

    private boolean acceptsUrgent;
}
