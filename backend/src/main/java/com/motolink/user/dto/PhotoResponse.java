package com.motolink.user.dto;

// Poza de profil, asa cum o trimite Controller-ul catre browser: tipul + continutul
public class PhotoResponse {

    private final String contentType;
    private final byte[] data;

    public PhotoResponse(String contentType, byte[] data) {
        this.contentType = contentType;
        this.data = data;
    }

    public String getContentType() {
        return contentType;
    }

    public byte[] getData() {
        return data;
    }
}
