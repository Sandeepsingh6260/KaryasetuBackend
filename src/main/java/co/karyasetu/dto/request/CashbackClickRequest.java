package co.karyasetu.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CashbackClickRequest {
    @NotNull(message = "Brand ID is required")
    private Long brandId;
    private Long offerId;
    @Builder.Default
    private String source = "web";
}
