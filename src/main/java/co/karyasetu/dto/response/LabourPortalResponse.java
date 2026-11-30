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
public class LabourPortalResponse {
    private LabourProfileResponse profile;
    private List<KycDocResponse> kyc;
    private boolean hasProfile;
}
