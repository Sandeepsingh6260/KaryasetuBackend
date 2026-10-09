package co.karyasetu.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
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
public class ReviewCreateRequest {

    @NotNull(message = "Booking ID zaroori hai")
    private Long bookingId;

    @Min(value = 1, message = "Rating kam se kam 1 star honi chahiye")
    @Max(value = 5, message = "Rating maximum 5 star ho sakti hai")
    private int rating;

    private String comment;

    private List<String> tags;
}
