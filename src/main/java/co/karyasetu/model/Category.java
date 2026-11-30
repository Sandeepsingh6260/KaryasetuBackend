package co.karyasetu.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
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
@Table(name = "categories")
public class Category extends AuditData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 60)
    private String slug;

    @Column(name = "name_en", nullable = false, length = 100)
    private String nameEn;

    @Column(name = "name_hi", nullable = false, length = 100)
    private String nameHi;

    @Column(length = 60)
    private String icon;

    @Column(length = 500)
    private String description;

    @Column(name = "min_daily_rate")
    @Builder.Default
    private int minDailyRate = 500;

    @Column(name = "max_daily_rate")
    @Builder.Default
    private int maxDailyRate = 1200;

    @Column(name = "suggested_visit_charge")
    @Builder.Default
    private int suggestedVisitCharge = 150;

    @Column(name = "is_active")
    @Builder.Default
    private boolean active = true;

    @Column(name = "display_order")
    @Builder.Default
    private int displayOrder = 0;
}
