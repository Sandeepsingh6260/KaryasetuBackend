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
@Table(name = "labour_profiles")
public class LabourProfile extends AuditData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private UserAccount user;

    @Column(length = 120)
    @Builder.Default
    private String name = "";

    @Column(length = 30)
    @Builder.Default
    private String phone = "";

    @Column(name = "category_id", length = 60)
    @Builder.Default
    private String categoryId = "electrician";

    @Column(name = "experience_years")
    @Builder.Default
    private int experienceYears = 0;

    @Column(length = 120)
    @Builder.Default
    private String area = "";

    @Column(length = 120)
    @Builder.Default
    private String city = "Indore";

    @Column(name = "service_radius_km")
    @Builder.Default
    private int serviceRadiusKm = 10;

    @Column(length = 1000)
    @Builder.Default
    private String about = "";

    @Column(name = "avatar_url", length = 500)
    @Builder.Default
    private String avatarUrl = "";

    /** Comma separated skills; mapper layer List mein convert karta hai. */
    @Column(name = "skills", length = 1000)
    @Builder.Default
    private String skillsCsv = "";

    @Column(name = "daily_rate")
    @Builder.Default
    private int dailyRate = 600;

    @Column(name = "half_day_rate")
    @Builder.Default
    private int halfDayRate = 350;

    @Column(name = "visit_charge")
    @Builder.Default
    private int visitCharge = 100;

    @Column(name = "is_online")
    @Builder.Default
    private boolean online = false;

    @Column(name = "accepts_urgent")
    @Builder.Default
    private boolean acceptsUrgent = false;

    @Column(name = "is_verified")
    @Builder.Default
    private boolean verified = false;

    @Builder.Default
    private double rating = 0.0;

    @Column(name = "jobs_done")
    @Builder.Default
    private int jobsDone = 0;

    @Column(name = "verified_score")
    @Builder.Default
    private int verifiedScore = 80;

    @Column(name = "is_banned", nullable = false)
    @Builder.Default
    private boolean banned = false;

    @Column(name = "ban_reason", length = 500)
    private String banReason;
}
