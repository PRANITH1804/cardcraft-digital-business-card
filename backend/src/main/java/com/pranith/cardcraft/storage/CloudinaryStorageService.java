package com.pranith.cardcraft.storage;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.pranith.cardcraft.exception.ApiExceptions.StorageException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

/** Uploads images to Cloudinary. Active when app.storage.provider=cloudinary. */
@Service
@ConditionalOnProperty(name = "app.storage.provider", havingValue = "cloudinary")
public class CloudinaryStorageService implements StorageService {

    private final Cloudinary cloudinary;

    public CloudinaryStorageService(@Value("${app.storage.cloudinary.cloud-name}") String cloudName,
                                    @Value("${app.storage.cloudinary.api-key}") String apiKey,
                                    @Value("${app.storage.cloudinary.api-secret}") String apiSecret) {
        this.cloudinary = new Cloudinary(ObjectUtils.asMap(
                "cloud_name", cloudName,
                "api_key", apiKey,
                "api_secret", apiSecret,
                "secure", true));
    }

    @Override
    @SuppressWarnings("rawtypes")
    public String storeImage(MultipartFile file) {
        try {
            Map result = cloudinary.uploader().upload(file.getBytes(), ObjectUtils.asMap(
                    "folder", "cardcraft/avatars",
                    "resource_type", "image"));
            return (String) result.get("secure_url");
        } catch (IOException | RuntimeException ex) {
            throw new StorageException("Cloudinary upload failed", ex);
        }
    }
}
