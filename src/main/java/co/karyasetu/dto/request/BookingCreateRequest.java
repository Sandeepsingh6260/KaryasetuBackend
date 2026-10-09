package co.karyasetu.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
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
public class BookingCreateRequest {

    @NotNull(message = "Labour ID zaroori hai")
    private Long labourId;

    @NotBlank(message = "Category zaroori hai")
    private String categoryId;

    private String serviceType; // VISIT, HALF_DAY, FULL_DAY

    @NotNull(message = "Booking date zaroori hai")
    private LocalDate scheduledDate;

    private String timeSlot;

    @NotBlank(message = "Service address zaroori hai")
    private String serviceAddress;

    private String city;

    private String pincode;

    private String customerPhone;

    private String customerName;

    private String problemDescription;
}
