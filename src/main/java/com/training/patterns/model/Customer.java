package com.training.patterns.model;

public class Customer {

    private Long id;
    private String name;
    private String email;
    private String phone;
    private String address;
    // Tier solto como string: "REGULAR", "PREMIUM", "VIP"
    private String tier;

    public Customer() {}

    public Customer(Long id, String name, String email, String phone, String address, String tier) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.tier = tier;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getTier() { return tier; }
    public void setTier(String tier) { this.tier = tier; }
}
