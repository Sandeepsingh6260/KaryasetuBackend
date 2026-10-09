package co.karyasetu.service;

import co.karyasetu.common.PageResponse;
import co.karyasetu.dto.request.KycDocRequest;
import co.karyasetu.dto.request.LabourProfileRequest;
import co.karyasetu.dto.response.LabourListingResponse;
import co.karyasetu.dto.response.LabourPortalResponse;
import co.karyasetu.dto.response.LabourProfileResponse;
import co.karyasetu.model.UserAccount;
import java.util.List;

public interface LabourService {

    LabourPortalResponse getLabourPortal(UserAccount user);

    boolean saveLabourProfile(UserAccount user, LabourProfileRequest request);

    boolean saveKycDoc(UserAccount user, KycDocRequest request);

    List<LabourListingResponse> getPublicLabourListings();

    LabourProfileResponse getLabourProfileById(Long id);

    PageResponse<LabourListingResponse> searchLabourListings(
        String category,
        String city,
        String query,
        Double minRating,
        Integer maxDailyRate,
        Boolean verifiedOnly,
        Boolean onlineOnly,
        int page,
        int size,
        String sortBy
    );
}
