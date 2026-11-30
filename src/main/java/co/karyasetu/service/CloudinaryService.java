package co.karyasetu.service;

public interface CloudinaryService {

    String uploadFile(byte[] fileBytes, String originalFilename, String folder);

    boolean deleteFile(String publicId);
}
