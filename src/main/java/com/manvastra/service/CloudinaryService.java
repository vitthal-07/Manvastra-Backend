package com.manvastra.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CloudinaryService {

    private final Cloudinary cloudinary;

    @Value("${cloudinary.folder}")
    private String folder;

    public String uploadImage(MultipartFile file) throws IOException {
        Map uploadResult = cloudinary.uploader().upload(file.getBytes(),
            ObjectUtils.asMap(
                "folder", folder,
                "resource_type", "image",
                "transformation", new com.cloudinary.Transformation()
                    .width(800)
                    .height(800)
                    .crop("limit")
                    .quality("auto")
            )
        );
        return (String) uploadResult.get("secure_url");
    }

    public List<String> uploadMultipleImages(List<MultipartFile> files) throws IOException {
        List<String> imageUrls = new ArrayList<>();
        for (MultipartFile file : files) {
            String url = uploadImage(file);
            imageUrls.add(url);
        }
        return imageUrls;
    }

    public void deleteImage(String publicId) throws IOException {
        cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
    }

    public String getPublicIdFromUrl(String imageUrl) {
        // Extract public_id from Cloudinary URL
        // Example: https://res.cloudinary.com/demo/image/upload/v1234567890/folder/sample.jpg
        // Returns: folder/sample
        try {
            String[] parts = imageUrl.split("/");
            // Find the position of "upload" in the URL
            int uploadIndex = -1;
            for (int i = 0; i < parts.length; i++) {
                if (parts[i].equals("upload")) {
                    uploadIndex = i;
                    break;
                }
            }
            
            if (uploadIndex != -1 && uploadIndex + 2 < parts.length) {
                // Skip version (v1234567890) if present
                int startIndex = uploadIndex + 1;
                if (parts[startIndex].startsWith("v")) {
                    startIndex++;
                }
                
                // Build public_id from remaining parts
                StringBuilder publicId = new StringBuilder();
                for (int i = startIndex; i < parts.length; i++) {
                    if (i > startIndex) {
                        publicId.append("/");
                    }
                    // Remove file extension from last part
                    if (i == parts.length - 1) {
                        String fileName = parts[i];
                        int dotIndex = fileName.lastIndexOf('.');
                        if (dotIndex > 0) {
                            publicId.append(fileName.substring(0, dotIndex));
                        } else {
                            publicId.append(fileName);
                        }
                    } else {
                        publicId.append(parts[i]);
                    }
                }
                return publicId.toString();
            }
        } catch (Exception e) {
            System.err.println("Error extracting public ID from URL: " + imageUrl);
            e.printStackTrace();
        }
        return null;
    }
}
