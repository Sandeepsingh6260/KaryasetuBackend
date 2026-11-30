package co.karyasetu.service.impl;

import co.karyasetu.dto.request.LabourProfileRequest;
import co.karyasetu.dto.response.LabourListingResponse;
import co.karyasetu.dto.response.LabourPortalResponse;
import co.karyasetu.dto.response.LabourProfileResponse;
import co.karyasetu.mapper.KycDocMapper;
import co.karyasetu.mapper.LabourMapper;
import co.karyasetu.model.LabourProfile;
import co.karyasetu.model.UserAccount;
import co.karyasetu.model.enums.UserRole;
import co.karyasetu.repository.KycDocRepository;
import co.karyasetu.repository.LabourProfileRepository;
import co.karyasetu.service.MailService;
import co.karyasetu.socket.ChatSocketBroadcaster;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LabourServiceImplTest {

    @Mock
    private LabourProfileRepository labourProfileRepository;

    @Mock
    private KycDocRepository kycDocRepository;

    @Mock
    private LabourMapper labourMapper;

    @Mock
    private KycDocMapper kycDocMapper;

    @Mock
    private MailService mailService;

    @Mock
    private ChatSocketBroadcaster broadcaster;

    @InjectMocks
    private LabourServiceImpl labourService;

    private UserAccount mockUser;
    private LabourProfile mockProfile;

    @BeforeEach
    void setUp() {
        mockUser = UserAccount.builder()
            .id(1L)
            .email("labour@karyasetu.co")
            .fullName("Ram Singh")
            .role(UserRole.LABOUR)
            .build();

        mockProfile = LabourProfile.builder()
            .id(10L)
            .user(mockUser)
            .name("Ram Singh")
            .categoryId("electrician")
            .online(true)
            .build();
    }

    @Test
    void getLabourPortal_Success() {
        when(labourProfileRepository.findByUserId(1L)).thenReturn(Optional.of(mockProfile));
        when(kycDocRepository.findByUserId(1L)).thenReturn(List.of());
        when(labourMapper.toProfileResponse(mockProfile)).thenReturn(LabourProfileResponse.builder().name("Ram Singh").build());

        LabourPortalResponse response = labourService.getLabourPortal(mockUser);

        assertNotNull(response);
        assertTrue(response.isHasProfile());
        assertEquals("Ram Singh", response.getProfile().getName());
    }

    @Test
    void saveLabourProfile_Success() {
        LabourProfileRequest request = LabourProfileRequest.builder()
            .name("Ram Singh Updated")
            .phone("9876543210")
            .categoryId("electrician")
            .experienceYears(5)
            .area("Vijay Nagar")
            .city("Indore")
            .serviceRadiusKm(15)
            .about("Experienced electrician")
            .skills(List.of("wiring", "switches"))
            .dailyRate(700)
            .halfDayRate(400)
            .visitCharge(150)
            .isOnline(true)
            .acceptsUrgent(true)
            .build();

        when(labourProfileRepository.findByUserId(1L)).thenReturn(Optional.of(mockProfile));
        when(labourProfileRepository.save(any(LabourProfile.class))).thenReturn(mockProfile);

        boolean result = labourService.saveLabourProfile(mockUser, request);

        assertTrue(result);
        verify(labourProfileRepository).save(mockProfile);
        verify(broadcaster).broadcastToUser(1L, "profile_updated", 10L);
    }

    @Test
    void getPublicLabourListings_Success() {
        when(labourProfileRepository.findByOnlineTrue()).thenReturn(List.of(mockProfile));
        when(labourMapper.toListingResponse(mockProfile)).thenReturn(LabourListingResponse.builder().id("10").name("Ram Singh").build());

        List<LabourListingResponse> listings = labourService.getPublicLabourListings();

        assertNotNull(listings);
        assertEquals(1, listings.size());
        assertEquals("Ram Singh", listings.get(0).getName());
    }
}
