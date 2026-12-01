package co.karyasetu.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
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
@Table(name = "wallets")
public class Wallet extends AuditData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "labour_id", nullable = false, unique = true)
    private UserAccount labour;

    @Column(nullable = false)
    @Builder.Default
    private int balance = 0;

    @Column(name = "pending_balance", nullable = false)
    @Builder.Default
    private int pendingBalance = 0;

    @Column(name = "total_earned", nullable = false)
    @Builder.Default
    private int totalEarned = 0;

    @Column(name = "total_withdrawn", nullable = false)
    @Builder.Default
    private int totalWithdrawn = 0;

    @Column(name = "upi_id", length = 100)
    private String upiId;
}
