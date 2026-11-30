package co.karyasetu.service.impl;

import co.karyasetu.service.CloudinaryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class CloudinaryServiceImpl implements CloudinaryService {

    @Override
    public String uploadFile(byte[] fileBytes, String originalFilename, String folder) {
        log.info("Mock upload file to Cloudinary: folder={}, filename={}", folder, originalFilename);
        return "https://res.cloudinary.com/karyasetu/image/upload/" + folder + "/" + originalFilename;
    }

    @Override
    public boolean deleteFile(String publicId) {
        log.info("Mock delete file from Cloudinary: publicId={}", publicId);
        return true;
    }
}
