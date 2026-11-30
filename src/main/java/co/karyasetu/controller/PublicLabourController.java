package co.karyasetu.controller;

import co.karyasetu.common.ApiResponse;
import co.karyasetu.common.PageResponse;
import co.karyasetu.dto.response.LabourListingResponse;
import co.karyasetu.dto.response.LabourProfileResponse;
import co.karyasetu.service.LabourService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/labours")
public class PublicLabourController {

    private final LabourService labourService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<LabourListingResponse>>> browse() {
        return ResponseEntity.ok(ApiResponse.ok("Verified kaarigar listings", labourService.getPublicLabourListings()));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PageResponse<LabourListingResponse>>> search(
        @RequestParam(value = "category", required = false) String category,
        @RequestParam(value = "city", required = false) String city,
        @RequestParam(value = "query", required = false) String query,
        @RequestParam(value = "minRating", required = false) Double minRating,
        @RequestParam(value = "maxPrice", required = false) Integer maxPrice,
        @RequestParam(value = "verifiedOnly", required = false, defaultValue = "false") Boolean verifiedOnly,
        @RequestParam(value = "onlineOnly", required = false, defaultValue = "false") Boolean onlineOnly,
        @RequestParam(value = "page", defaultValue = "0") int page,
        @RequestParam(value = "size", defaultValue = "20") int size,
        @RequestParam(value = "sortBy", defaultValue = "rating") String sortBy
    ) {
        PageResponse<LabourListingResponse> res = labourService.searchLabourListings(
            category, city, query, minRating, maxPrice, verifiedOnly, onlineOnly, page, size, sortBy
        );
        return ResponseEntity.ok(ApiResponse.ok("Filtered search results", res));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<LabourProfileResponse>> getProfile(@PathVariable("id") Long id) {
        LabourProfileResponse res = labourService.getLabourProfileById(id);
        return ResponseEntity.ok(ApiResponse.ok("Kaarigar profile details", res));
    }
}
