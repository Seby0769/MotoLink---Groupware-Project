package com.motolink.emergency.dto;

public class EmergencyContactResponse {

    private final Long id;
    private final String name;
    private final String phone;
    private final String relation;

    public EmergencyContactResponse(Long id, String name, String phone, String relation) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.relation = relation;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public String getRelation() {
        return relation;
    }
}
