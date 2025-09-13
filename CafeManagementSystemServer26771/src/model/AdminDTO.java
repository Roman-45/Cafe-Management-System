/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package model;

import java.io.Serializable;  // ADD THIS IMPORT
import java.sql.Timestamp;

/**
 *
 * @author JONATHAN
 */
public class AdminDTO implements Serializable {  // ADD implements Serializable
    private static final long serialVersionUID = 1L;  // KEEP THIS
    
    private int id;
    private String name;
    private String email;
    private String password;
    private Timestamp date;
    
    // Default constructor
    public AdminDTO() {
    }
    
    // Constructor with fields
    public AdminDTO(String name, String email, String password) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.date = new Timestamp(System.currentTimeMillis());
    }
    
    // Constructor with all fields
    public AdminDTO(int id, String name, String email, String password, Timestamp date) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
        this.date = date;
    }
    
    // EXACT SAME GETTERS AND SETTERS ON BOTH SIDES
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public Timestamp getDate() {
        return date;
    }
    
    public void setDate(Timestamp date) {
        this.date = date;
    }
    
    @Override
    public String toString() {
        return "AdminDTO{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", date=" + date +
                '}';
    }
}