package org.auth.service.auth.service;

import org.auth.service.auth.common.exception.CustomValidationException;
import org.auth.service.auth.dao.UserRepository;
import org.auth.service.auth.dto.AuthRequest;
import org.auth.service.auth.dto.AuthResponse;
import org.auth.service.auth.dto.LoginRequest;
import org.auth.service.auth.model.User;
import org.auth.service.auth.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

@Service
public class AuthService {

    private final RestClient restClient = RestClient.create();
	
	@Autowired
	private UserRepository userRepository;
	@Autowired
    private JwtUtil jwtUtil;
	@Autowired
    private PasswordEncoder passwordEncoder;
    @Value("${wallet.service.url}")
    private String walletServiceUrl;

    @Transactional
    public AuthResponse register(AuthRequest request) {
	   if (!userRepository.findByEmail(request.getEmail()).isEmpty()) {
	        throw new CustomValidationException("User already exists with this email");
	   }
       User user = new User();
       user.setEmail(request.getEmail());
	   user.setPassword(passwordEncoder.encode(request.getPassword()));
	   user.setUsername(request.getUsername());
	   userRepository.save(user);
	   String token = jwtUtil.generateToken(user);
       provisionWallet(token);
       AuthResponse authResponse = new AuthResponse();
       authResponse.setToken(token);
       authResponse.setUsername(user.getUsername());
       return authResponse;
    }

    private void provisionWallet(String token) {
        restClient.post()
                .uri(walletServiceUrl + "/wallet-service/wallet")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .retrieve()
                .toBodilessEntity();
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new CustomValidationException("User not found"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new CustomValidationException("Invalid password");
        }

        String token = jwtUtil.generateToken(user);
        AuthResponse authResponse = new AuthResponse();
        authResponse.setToken(token);
        authResponse.setUsername(user.getUsername());
        return authResponse;
    }
    
    public String getCurrentUserEmail() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth.getName();
    }
}
