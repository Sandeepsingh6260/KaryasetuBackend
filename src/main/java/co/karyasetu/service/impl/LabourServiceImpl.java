package co.karyasetu.service.impl;

import co.karyasetu.common.PageResponse;
import co.karyasetu.dto.request.KycDocRequest;
import co.karyasetu.dto.request.LabourProfileRequest;
import co.karyasetu.dto.response.KycDocResponse;
import co.karyasetu.dto.response.LabourListingResponse;
import co.karyasetu.dto.response.LabourPortalResponse;
import co.karyasetu.dto.response.LabourProfileResponse;
import co.karyasetu.exception.BadRequestException;
import co.karyasetu.exception.NotFoundException;
import co.karyasetu.exception.UnauthorizedException;
import co.karyasetu.mapper.KycDocMapper;
import co.karyasetu.mapper.LabourMapper;
import co.karyasetu.model.KycDoc;
import co.karyasetu.model.LabourProfile;
import co.karyasetu.model.UserAccount;
import co.karyasetu.model.enums.KycDocStatus;
import co.karyasetu.model.enums.KycDocType;
import co.karyasetu.repository.KycDocRepository;
import co.karyasetu.repository.LabourProfileRepository;
import co.karyasetu.service.LabourService;
import co.karyasetu.service.MailService;
import co.karyasetu.socket.ChatSocketBroadcaster;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class LabourServiceImpl implements LabourService {

    private final LabourProfileRepository labourProfileRepository;
    private final KycDocRepository kycDocRepository;
    private final LabourMapper labourMapper;
    private final KycDocMapper kycDocMapper;
    private final MailService mailService;
    private final ChatSocketBroadcaster broadcaster;

    @Override
    @Transactional(readOnly = true)
    public LabourPortalResponse getLabourPortal(UserAccount user) {
        if (user == null) {
            throw new UnauthorizedException("Login zaroori hai");
        }

        LabourProfile existing = labourProfileRepository.findByUserId(user.getId()).orElse(null);
        LabourProfile profile = existing != null ? existing : createBlankProfile(user);
        boolean hasProfile = existing != null;

        List<KycDocResponse> kyc = kycDocRepository.findByUserId(user.getId()).stream()
            .map(kycDocMapper::toKycDocResponse)
            .toList();

        LabourProfileResponse profileResponse = labourMapper.toProfileResponse(profile);

        return LabourPortalResponse.builder()
            .profile(profileResponse)
            .kyc(kyc)
            .hasProfile(hasProfile)
            .build();
    }

    @Override
    @Transactional(readOnly = true)
    public LabourProfileResponse getLabourProfileById(Long id) {
        LabourProfile profile = labourProfileRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Kaarigar profile nahi mili"));
        return labourMapper.toProfileResponse(profile);
    }

    @Override
    @Transactional
    public boolean saveLabourProfile(UserAccount user, LabourProfileRequest request) {
        if (user == null) {
            throw new UnauthorizedException("Login zaroori hai");
        }

        LabourProfile profile = labourProfileRepository.findByUserId(user.getId()).orElseGet(() -> {
            LabourProfile fresh = new LabourProfile();
            fresh.setUser(user);
            return fresh;
        });

        labourMapper.updateEntityFromRequest(profile, request);
        labourProfileRepository.save(profile);
        log.info("Labour profile saved for userId={}", user.getId());

        broadcaster.broadcastToUser(user.getId(), "profile_updated", profile.getId());

        return true;
    }

    @Override
    @Transactional
    public boolean saveKycDoc(UserAccount user, KycDocRequest request) {
        if (user == null) {
            throw new UnauthorizedException("Login zaroori hai");
        }

        KycDocType type = parseDocType(request.getDocType());
        KycDocStatus status = parseStatus(request.getStatus());

        KycDoc doc = kycDocRepository.findByUserIdAndDocType(user.getId(), type).orElseGet(() -> {
            KycDoc fresh = new KycDoc();
            fresh.setUser(user);
            fresh.setDocType(type);
            return fresh;
        });

        doc.setStatus(status);
        doc.setFileName(request.getFileName());
        if (request.getCloudinaryUrl() != null) {
            doc.setCloudinaryUrl(request.getCloudinaryUrl());
        }
        kycDocRepository.save(doc);

        log.info("KYC doc saved for userId={} docType={} status={}", user.getId(), type, status);
        mailService.sendKycStatusEmail(user.getEmail(), type.name(), status.name());

        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public List<LabourListingResponse> getPublicLabourListings() {
        return labourProfileRepository.findByOnlineTrue().stream()
            .map(labourMapper::toListingResponse)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<LabourListingResponse> searchLabourListings(
        String category,
        String city,
        String query,
        Double minRating,
        Integer maxDailyRate,
        Boolean verifiedOnly,
        Boolean onlineOnly,
        int page,
        int size,
        String sortBy
    ) {
        Sort sort = Sort.by(Sort.Direction.DESC, "rating");
        if ("price_asc".equalsIgnoreCase(sortBy)) {
            sort = Sort.by(Sort.Direction.ASC, "dailyRate");
        } else if ("price_desc".equalsIgnoreCase(sortBy)) {
            sort = Sort.by(Sort.Direction.DESC, "dailyRate");
        } else if ("experience".equalsIgnoreCase(sortBy)) {
            sort = Sort.by(Sort.Direction.DESC, "experienceYears");
        }

        Pageable pageable = PageRequest.of(Math.max(0, page), Math.max(1, size), sort);

        Page<LabourProfile> result = labourProfileRepository.searchLabourProfiles(
            category,
            city,
            query,
            minRating,
            maxDailyRate,
            verifiedOnly != null && verifiedOnly,
            onlineOnly != null && onlineOnly,
            pageable
        );

        List<LabourListingResponse> items = result.getContent().stream()
            .map(labourMapper::toListingResponse)
            .toList();

        return new PageResponse<>(
            items,
            result.getNumber(),
            result.getSize(),
            result.getTotalElements(),
            result.getTotalPages(),
            result.isLast()
        );
    }

    private LabourProfile createBlankProfile(UserAccount user) {
        LabourProfile profile = new LabourProfile();
        profile.setUser(user);
        profile.setName(user.getFullName() != null ? user.getFullName() : "Kaarigar");
        profile.setPhone("");
        profile.setCategoryId("electrician");
        profile.setExperienceYears(1);
        profile.setArea("");
        profile.setCity("Indore");
        profile.setServiceRadiusKm(10);
        profile.setAbout("");
        profile.setSkillsCsv("");
        profile.setDailyRate(600);
        profile.setHalfDayRate(350);
        profile.setVisitCharge(100);
        profile.setOnline(true);
        profile.setAcceptsUrgent(true);
        profile.setVerified(false);
        profile.setRating(5.0);
        profile.setJobsDone(0);
        return profile;
    }

    private KycDocType parseDocType(String raw) {
        try {
            return KycDocType.fromString(raw);
        } catch (Exception ex) {
            throw new BadRequestException("Document type galat hai");
        }
    }

    private KycDocStatus parseStatus(String raw) {
        KycDocStatus status;
        try {
            status = KycDocStatus.fromString(raw);
        } catch (Exception ex) {
            throw new BadRequestException("Document status galat hai");
        }

        if (status == KycDocStatus.VERIFIED || status == KycDocStatus.REJECTED) {
            return KycDocStatus.UPLOADED;
        }
        return status;
    }
}
