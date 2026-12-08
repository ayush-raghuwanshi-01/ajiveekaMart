// REPLACE ENTIRE FILE

package com.mapit.sup.controller;

import java.util.stream.Collectors;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mapit.sup.authToken.TokenService;
import com.mapit.sup.dto.LoginResponse;
import com.mapit.sup.entity.Users;
import com.mapit.sup.service.UserService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

	private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

	@Autowired
	private TokenService tokenService;

	@Autowired
	private UserService userService;

	@GetMapping("/me")
    public LoginResponse me(Authentication auth) {
        LoginResponse response = new LoginResponse();

        if (auth == null) {
            response.setMessageCode("NOT_AUTHENTICATED");
            response.setStatus("FAIL");
            return response;
        }

        String roles = auth.getAuthorities().stream()
                            .map(GrantedAuthority::getAuthority)
                            .collect(Collectors.joining(","));

        response.setUsername(auth.getName());
        response.setRole(roles);
        response.setMessageCode("SESSION_VALID");
        response.setStatus("SUCCESS");

        try {
            Users u = userService.findByUserName(auth.getName());
            if (u != null) {
                response.setUserId(u.getId());
                response.setDemography(u.getDistrict());
            } else {
                response.setUserId(null);
                response.setDemography(null);
            }
        } catch (Exception e) {
            logger.warn("[AUTH] /me user lookup failed for username='{}': {}", auth.getName(), e.getMessage());
            response.setUserId(null);
            response.setDemography(null);
        }

        return response;
    }

	@PostMapping("/logout")
	public ResponseEntity<String> logout(HttpServletRequest request) {

	    String header = request.getHeader("Authorization");

	    if (header != null && header.startsWith("Bearer ")) {
	        tokenService.invalidateToken(header.substring(7));
	    }
      HttpSession session = request.getSession(false);
      if (session != null) session.invalidate();
	    return ResponseEntity.ok("LOGOUT_SUCCESS");
	}


}
