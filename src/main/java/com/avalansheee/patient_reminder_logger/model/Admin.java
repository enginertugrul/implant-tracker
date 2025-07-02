package com.avalansheee.patient_reminder_logger.model;


import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class Admin {

    @Id
    @GeneratedValue (strategy = jakarta.persistence.GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer adminId;

//    @Column(nullable = false, unique = true)
    private String username;

//    @Column(nullable = false)
    private String password;


    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }


    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Integer getAdminId() {
        return adminId;
    }


}
