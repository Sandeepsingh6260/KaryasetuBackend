package co.karyasetu.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;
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
public class BookingResponse {
    private Long id;
    private String bookingNumber;
    private Long customerId;
    private String customerName;
    private String customerPhone;
    private Long labourId;
    private String labourName;
    private String labourPhone;
    private String labourAvatarUrl;
    private String categoryId;
    private String serviceType;
    private LocalDate scheduledDate;
    private String timeSlot;
    private String serviceAddress;
    private String city;
    private String pincode;
    private String problemDescription;
    private String status;
    private int visitCharge;
    private int labourRate;
    private int platformFee;
    private int totalAmount;
    private boolean isPaid;
    private String cancellationReason;
    private String cancelledBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
