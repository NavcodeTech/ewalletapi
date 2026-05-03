package org.auth.service.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class AuthRequest {
	
	@NotBlank(message = "Email is required")
	@Email(message = "Invalid email format")
    private String email;
	@NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;
    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 30)
    private String username;
    
	public AuthRequest() {
    }

    public AuthRequest(String username, String password) {
        this.email = username;
        this.password = password;
        this.username = username;
    }

    public String getEmail() {
        return email;
    }
    
    public String getUsername() {
		return username;
	}

    public void setUsername(String username) {
        this.email = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
