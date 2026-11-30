package com.pranith.cardcraft.storage;

import org.springframework.web.multipart.MultipartFile;

/**
 * Abstraction over where uploaded images are kept. Cloudinary (cloud) is used in production
 * and local disk is used for development, selected with the app.storage.provider property.
 */
public interface StorageService {

    /**
     * Saves an already-validated image and returns the public URL it can be loaded from.
     *
     * @throws com.pranith.cardcraft.exception.ApiExceptions.StorageException if saving fails
     */
    String storeImage(MultipartFile file);
}
