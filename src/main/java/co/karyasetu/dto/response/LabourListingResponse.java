package co.karyasetu.dto.response;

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
public class LabourListingResponse {
    private String id;
    private Long userId;
    private String name;
    private String categoryId;
    private int dailyRate;
    private int halfDayRate;
    private int visitCharge;
    private int experienceYears;
    private double rating;
    private int jobsDone;
    private double distanceKm;
    private String area;
    private String city;
    private String about;
    private String avatarUrl;
    private String phone;
    private boolean isVerified;
    private boolean isOnline;
    private boolean acceptsUrgent;
    private List<String> skills;
}
