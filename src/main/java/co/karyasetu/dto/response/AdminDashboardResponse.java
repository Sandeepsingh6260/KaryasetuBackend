package co.karyasetu.dto.response;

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
public class AdminDashboardResponse {
    private long totalUsers;
    private long totalCustomers;
    private long totalLabours;
    private long verifiedLabours;
    private long pendingKycDocs;
    private long totalBookings;
    private long completedBookings;
    private long activeBookings;
    private long totalGmv;
    private long totalPlatformRevenue;
    private long pendingCashbacks;
}
