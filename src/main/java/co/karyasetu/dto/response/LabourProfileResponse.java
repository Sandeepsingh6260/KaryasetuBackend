package co.karyasetu.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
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
public class LabourProfileResponse {
    private Long id;
    private String name;
    private String phone;
    private String categoryId;
    private int experienceYears;
    private String area;
    private String city;
    private int serviceRadiusKm;
    private String about;
    private String avatarUrl;
    private List<String> skills;
    private int dailyRate;
    private int halfDayRate;
    private int visitCharge;
    @JsonProperty("isOnline")
    private boolean isOnline;
    private boolean acceptsUrgent;
    private boolean isVerified;
    private double rating;
    private int jobsDone;
}
