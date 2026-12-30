package com.motolink.sos;

import com.motolink.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;

// Un prieten anuntat despre o alerta si momentul in care a confirmat ca a vazut-o
@Entity
@Table(name = "sos_recipients", uniqueConstraints = @UniqueConstraint(columnNames = {"alert_id", "user_id"}))
public class SosRecipient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "alert_id")
    private SosAlert alert;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    // null = inca nu a vazut alerta
    @Column(name = "seen_at")
    private Instant seenAt;

    protected SosRecipient() {
    }

    public SosRecipient(SosAlert alert, User user) {
        this.alert = alert;
        this.user = user;
    }

    public void markSeen() {
        if (seenAt == null) {
            seenAt = Instant.now();
        }
    }

    public Long getId() {
        return id;
    }

    public SosAlert getAlert() {
        return alert;
    }

    public User getUser() {
        return user;
    }

    public Instant getSeenAt() {
        return seenAt;
    }
}
