
package com.example.HR.Connect.models;

import java.time.LocalDate;

public class Company {

    private Long id;
    private String name;
    private String code;
    private String taxId;
    private String country;
    private String address;
    private String phone;
    private String email;
    private String website;
    private LocalDate foundedDate;
    private Boolean active;

    // Constructor
    public Company(
            Long id,
            String name,
            String code,
            String taxId,
            String country,
            String address,
            String phone,
            String email,
            String website,
            LocalDate foundedDate,
            Boolean active
    ) {
        this.id = id;
        this.name = name;
        this.code = code;
        this.taxId = taxId;
        this.country = country;
        this.address = address;
        this.phone = phone;
        this.email = email;
        this.website = website;
        this.foundedDate = foundedDate;
        this.active = active;
    }

    // Getters
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getCode() { return code; }
    public String getTaxId() { return taxId; }
    public String getCountry() { return country; }
    public String getAddress() { return address; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public String getWebsite() { return website; }
    public LocalDate getFoundedDate() { return foundedDate; }
    public Boolean getActive() { return active; }

    // Setters
    public void setId(Long id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setCode(String code) { this.code = code; }
    public void setTaxId(String taxId) { this.taxId = taxId; }
    public void setCountry(String country) { this.country = country; }
    public void setAddress(String address) { this.address = address; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setEmail(String email) { this.email = email; }
    public void setWebsite(String website) { this.website = website; }
    public void setFoundedDate(LocalDate foundedDate) {
        this.foundedDate = foundedDate;
    }
    public void setActive(Boolean active) { this.active = active; }

    // toString
    @Override
    public String toString() {
        return "Company{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", code='" + code + '\'' +
                ", taxId='" + taxId + '\'' +
                ", country='" + country + '\'' +
                ", address='" + address + '\'' +
                ", phone='" + phone + '\'' +
                ", email='" + email + '\'' +
                ", website='" + website + '\'' +
                ", foundedDate=" + foundedDate +
                ", active=" + active +
                '}';
    }
}
