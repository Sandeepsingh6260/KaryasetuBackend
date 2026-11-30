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
import java.time.LocalDateTime;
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
@Table(name = "payout_transactions")
public class PayoutTransaction extends AuditData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "wallet_id", nullable = false)
    private Wallet wallet;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "labour_id")
    private UserAccount labour;

    @Column(nullable = false)
    private int amount;

    @Column(nullable = false)
    @Builder.Default
    private int fee = 0;

    /** PENDING, APPROVED, PAID, REJECTED, FAILED */
    @Column(nullable = false, length = 30)
    @Builder.Default
    private String status = "PENDING";

    @Column(name = "upi_id", length = 100)
    private String upiId;

    @Column(name = "utr_number", length = 100)
    private String utrNumber;

    @Column(name = "batch_id", length = 100)
    private String batchId;

    @Column(name = "paid_at")
    private LocalDateTime paidAt;

    @Column(name = "admin_notes", length = 500)
    private String adminNotes;
}
