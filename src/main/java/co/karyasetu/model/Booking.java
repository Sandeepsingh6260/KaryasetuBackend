package co.karyasetu.model;

import co.karyasetu.model.enums.BookingStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "bookings")
public class Booking extends AuditData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "booking_number", unique = true, nullable = false, length = 40)
    private String bookingNumber;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private UserAccount customer;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "labour_id", nullable = false)
    private UserAccount labour;

    @Column(name = "category_id", nullable = false, length = 60)
    private String categoryId;

    /** VISIT, HALF_DAY, FULL_DAY */
    @Column(name = "service_type", nullable = false, length = 30)
    @Builder.Default
    private String serviceType = "VISIT";

    @Column(name = "scheduled_date", nullable = false)
    private LocalDate scheduledDate;

    @Column(name = "time_slot", length = 50)
    @Builder.Default
    private String timeSlot = "Morning (9 AM - 12 PM)";

    @Column(name = "service_address", nullable = false, length = 500)
    private String serviceAddress;

    @Column(length = 100)
    @Builder.Default
    private String city = "Indore";

    @Column(length = 20)
    private String pincode;

    @Column(name = "customer_phone", length = 30)
    private String customerPhone;

    @Column(name = "customer_name", length = 120)
    private String customerName;

    @Column(name = "problem_description", length = 1000)
    private String problemDescription;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @Builder.Default
    private BookingStatus status = BookingStatus.REQUESTED;

    @Column(name = "visit_charge")
    @Builder.Default
    private int visitCharge = 100;

    @Column(name = "labour_rate")
    @Builder.Default
    private int labourRate = 500;

    @Column(name = "platform_fee")
    @Builder.Default
    private int platformFee = 30;

    @Column(name = "total_amount")
    @Builder.Default
    private int totalAmount = 630;

    @Column(name = "is_paid")
    @Builder.Default
    private boolean paid = false;

    @Column(name = "cancellation_reason", length = 500)
    private String cancellationReason;

    @Column(name = "cancelled_by", length = 50)
    private String cancelledBy;

    @Column(name = "otp_code", length = 10)
    private String otpCode;

    @Column(name = "otp_verified_at")
    private java.time.LocalDateTime otpVerifiedAt;

    @Column(name = "service_id")
    private Long serviceId;

    @Column(name = "address_id")
    private Long addressId;

    @Column(name = "dispute_id")
    private Long disputeId;
}
