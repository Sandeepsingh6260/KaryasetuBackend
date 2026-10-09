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
public class BookingStatusUpdateRequest {

    @NotBlank(message = "Status zaroori hai")
    private String status; // ACCEPTED, IN_PROGRESS, COMPLETED, CANCELLED, DISPUTED

    private String reason;
}
