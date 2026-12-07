package com.motolink.user;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "user_photos")
public class UserPhoto {

    // Cheia primara e chiar id-ul userului: un user are cel mult o poza
    @Id
    private Long userId;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    // Tipul imaginii, ex. image/jpeg sau image/png (trimis inapoi la afisare)
    @Column(name = "content_type", nullable = false, length = 50)
    private String contentType;

    // Continutul imaginii; in Postgres devine o coloana de tip bytea
    @Column(nullable = false)
    private byte[] data;

    protected UserPhoto() {
    }

    public UserPhoto(User user, String contentType, byte[] data) {
        this.user = user;
        this.contentType = contentType;
        this.data = data;
    }

    public Long getUserId() {
        return userId;
    }

    public User getUser() {
        return user;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public byte[] getData() {
        return data;
    }

    public void setData(byte[] data) {
        this.data = data;
    }
}
