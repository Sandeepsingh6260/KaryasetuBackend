package co.karyasetu.service.impl;

import co.karyasetu.dto.request.KycVerificationRequest;
import co.karyasetu.dto.response.KycDocDetailResponse;
import co.karyasetu.mapper.KycDocMapper;
import co.karyasetu.model.KycDoc;
import co.karyasetu.model.UserAccount;
import co.karyasetu.model.enums.KycDocStatus;
import co.karyasetu.model.enums.KycDocType;
import co.karyasetu.model.enums.UserRole;
import co.karyasetu.repository.AuditLogRepository;
import co.karyasetu.repository.CashbackTransactionRepository;
import co.karyasetu.repository.KycDocRepository;
import co.karyasetu.repository.LabourProfileRepository;
import co.karyasetu.repository.NotificationRepository;
import co.karyasetu.service.MailService;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminKycServiceImplTest {

    @Mock
    private KycDocRepository kycDocRepository;

    @Mock
    private LabourProfileRepository labourProfileRepository;

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private AuditLogRepository auditLogRepository;

    @Mock
    private CashbackTransactionRepository cashbackTransactionRepository;

    @Mock
    private KycDocMapper kycDocMapper;

    @Mock
    private MailService mailService;

    @InjectMocks
    private AdminKycServiceImpl adminKycService;

    private KycDoc mockDoc;

    @BeforeEach
    void setUp() {
        UserAccount user = UserAccount.builder()
            .id(1L)
            .email("labour@karyasetu.co")
            .fullName("Ram Singh")
            .role(UserRole.LABOUR)
            .build();

        mockDoc = KycDoc.builder()
            .id(10L)
            .user(user)
            .docType(KycDocType.AADHAAR)
            .status(KycDocStatus.UPLOADED)
            .fileName("aadhaar.pdf")
            .build();
    }

    @Test
    void verifyKycDoc_Success() {
        KycVerificationRequest request = KycVerificationRequest.builder()
            .status(KycDocStatus.VERIFIED)
            .remarks("Verified successfully")
            .build();

        KycDocDetailResponse expectedResponse = KycDocDetailResponse.builder()
            .id(10L)
            .status("VERIFIED")
            .remarks("Verified successfully")
            .build();

        when(kycDocRepository.findById(10L)).thenReturn(Optional.of(mockDoc));
        when(kycDocRepository.save(any(KycDoc.class))).thenReturn(mockDoc);
        when(kycDocMapper.toKycDocDetailResponse(mockDoc)).thenReturn(expectedResponse);

        KycDocDetailResponse response = adminKycService.verifyKycDoc(10L, request, "admin@karyasetu.co");

        assertNotNull(response);
        assertEquals("VERIFIED", response.getStatus());
        verify(mailService).sendKycStatusEmail("labour@karyasetu.co", "AADHAAR", "VERIFIED");
    }
}
