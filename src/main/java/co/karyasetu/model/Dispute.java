package co.karyasetu.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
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
@Table(name = "disputes")
public class Dispute extends AuditData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "raised_by", nullable = false)
    private UserAccount raisedBy;

    @Column(nullable = false, length = 100)
    private String reason; // PAYMENT_ISSUE, QUALITY_ISSUE, WORKER_NO_SHOW, BEHAVIOR, DAMAGE, OTHER

    @Column(name = "evidence_urls", length = 1000)
    private String evidenceUrls;

    @Column(name = "description", nullable = false, length = 1500)
    private String description;

    /** OPEN, UNDER_REVIEW, RESOLVED_REFUND, RESOLVED_REJECTED, CLOSED */
    @Column(nullable = false, length = 30)
    @Builder.Default
    private String status = "OPEN";

    @Column(name = "resolution_remarks", length = 1000)
    private String resolutionRemarks;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resolved_by")
    private UserAccount resolvedBy;
}
