package com.gigfinder.dto;

import jakarta.validation.constraints.*;
import com.gigfinder.model.enums.Role;

public class RegisterDTO {
    
    @NotNull(message = "Name is required")
    @NotEmpty(message = "Name cannot be empty")
    private String name;
    
    @NotNull(message = "Email is required") 
    @NotEmpty(message = "Email cannot be empty")
    @Email(message = "Email format is invalid")
    private String email;
    
    @NotNull(message = "Phone is required")
    private String phone;
    
    @NotNull(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters long")
    private String password;
    
    @NotNull(message = "Role is required")
    private Role role;
    
    // Constructors, getters, and setters...
    public RegisterDTO() {}
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
}
