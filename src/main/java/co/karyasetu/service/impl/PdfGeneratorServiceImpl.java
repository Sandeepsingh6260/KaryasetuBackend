package co.karyasetu.service.impl;

import co.karyasetu.service.PdfGeneratorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class PdfGeneratorServiceImpl implements PdfGeneratorService {

    @Override
    public byte[] generateLabourProfilePdf(Long labourId) {
        log.info("Generating PDF for labour profile id={}", labourId);
        return ("PDF Content for Labour Profile ID " + labourId).getBytes();
    }
}
