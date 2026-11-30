package co.karyasetu.dto.response;

import java.time.LocalDateTime;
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
public class ReviewResponse {
    private Long id;
    private Long bookingId;
    private Long customerId;
    private String customerName;
    private Long labourId;
    private String labourName;
    private int rating;
    private String comment;
    private List<String> tags;
    private LocalDateTime createdAt;
}
