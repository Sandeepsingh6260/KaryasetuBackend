package co.karyasetu.mapper;

import co.karyasetu.dto.request.LabourProfileRequest;
import co.karyasetu.dto.response.LabourListingResponse;
import co.karyasetu.dto.response.LabourProfileResponse;
import co.karyasetu.model.LabourProfile;
import java.util.Arrays;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class LabourMapper {

    public List<String> parseSkills(String skillsCsv) {
        if (skillsCsv == null || skillsCsv.isBlank()) {
            return List.of();
        }
        return Arrays.stream(skillsCsv.split(","))
            .map(String::trim)
            .filter(val -> !val.isEmpty())
            .toList();
    }

    public String joinSkills(List<String> skills) {
        if (skills == null || skills.isEmpty()) {
            return "";
        }
        return String.join(",", skills);
    }

    public LabourProfileResponse toProfileResponse(LabourProfile profile) {
        if (profile == null) {
            return null;
        }
        return LabourProfileResponse.builder()
            .id(profile.getId())
            .name(profile.getName())
            .phone(profile.getPhone())
            .categoryId(profile.getCategoryId())
            .experienceYears(profile.getExperienceYears())
            .area(profile.getArea())
            .city(profile.getCity())
            .serviceRadiusKm(profile.getServiceRadiusKm())
            .about(profile.getAbout())
            .avatarUrl(profile.getAvatarUrl())
            .skills(parseSkills(profile.getSkillsCsv()))
            .dailyRate(profile.getDailyRate())
            .halfDayRate(profile.getHalfDayRate())
            .visitCharge(profile.getVisitCharge())
            .isOnline(profile.isOnline())
            .acceptsUrgent(profile.isAcceptsUrgent())
            .isVerified(profile.isVerified())
            .rating(profile.getRating())
            .jobsDone(profile.getJobsDone())
            .build();
    }

    public LabourListingResponse toListingResponse(LabourProfile profile) {
        if (profile == null) {
            return null;
        }
        return LabourListingResponse.builder()
            .id(String.valueOf(profile.getId()))
            .userId(profile.getUser() != null ? profile.getUser().getId() : null)
            .name(profile.getName())
            .categoryId(profile.getCategoryId())
            .dailyRate(profile.getDailyRate())
            .halfDayRate(profile.getHalfDayRate())
            .visitCharge(profile.getVisitCharge())
            .experienceYears(profile.getExperienceYears())
            .rating(profile.getRating())
            .jobsDone(profile.getJobsDone())
            .distanceKm((double) profile.getServiceRadiusKm())
            .area(profile.getArea())
            .city(profile.getCity())
            .about(profile.getAbout())
            .avatarUrl(profile.getAvatarUrl())
            .phone(profile.getPhone())
            .isVerified(profile.isVerified())
            .isOnline(profile.isOnline())
            .acceptsUrgent(profile.isAcceptsUrgent())
            .skills(parseSkills(profile.getSkillsCsv()))
            .build();
    }

    public void updateEntityFromRequest(LabourProfile profile, LabourProfileRequest request) {
        if (profile == null || request == null) {
            return;
        }
        if (request.getName() != null) profile.setName(request.getName());
        if (request.getPhone() != null) profile.setPhone(request.getPhone());
        if (request.getCategoryId() != null) profile.setCategoryId(request.getCategoryId());
        profile.setExperienceYears(request.getExperienceYears());
        if (request.getArea() != null) profile.setArea(request.getArea());
        if (request.getCity() != null) profile.setCity(request.getCity());
        if (request.getServiceRadiusKm() > 0) profile.setServiceRadiusKm(request.getServiceRadiusKm());
        if (request.getAbout() != null) profile.setAbout(request.getAbout());
        if (request.getSkills() != null) profile.setSkillsCsv(joinSkills(request.getSkills()));
        if (request.getDailyRate() > 0) profile.setDailyRate(request.getDailyRate());
        if (request.getHalfDayRate() > 0) profile.setHalfDayRate(request.getHalfDayRate());
        if (request.getVisitCharge() > 0) profile.setVisitCharge(request.getVisitCharge());
        profile.setOnline(request.isOnline());
        profile.setAcceptsUrgent(request.isAcceptsUrgent());
    }
}
