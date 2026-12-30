package com.motolink.common;

import com.motolink.common.exception.BadRequestException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Set;

// Verificarea imaginilor incarcate (poza de profil, poza dintr-o postare)
public final class ImageUtils {

    private static final long MAX_SIZE = 2 * 1024 * 1024; // 2 MB
    private static final Set<String> ALLOWED_TYPES = Set.of("image/jpeg", "image/png");

    private ImageUtils() {
    }

    // Intoarce continutul imaginii sau arunca BadRequestException (400)
    public static byte[] readImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Fisierul este gol");
        }
        if (!ALLOWED_TYPES.contains(file.getContentType())) {
            throw new BadRequestException("Sunt acceptate doar imagini JPEG si PNG");
        }
        if (file.getSize() > MAX_SIZE) {
            throw new BadRequestException("Imaginea poate avea cel mult 2 MB");
        }
        try {
            return file.getBytes();
        } catch (IOException e) {
            throw new BadRequestException("Fisierul nu a putut fi citit");
        }
    }
}
