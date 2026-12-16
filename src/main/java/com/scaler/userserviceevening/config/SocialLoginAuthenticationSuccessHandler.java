package com.scaler.userserviceevening.config;

import com.scaler.userserviceevening.models.User;
import com.scaler.userserviceevening.services.JwtService;
import com.scaler.userserviceevening.services.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
@Component
@RequiredArgsConstructor
public class SocialLoginAuthenticationSuccessHandler implements AuthenticationSuccessHandler {
    private final UserService userService;
    private final JwtService jwtService;
    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
        OAuth2AuthenticationToken login =  (OAuth2AuthenticationToken) authentication;

        String provider = login.getAuthorizedClientRegistrationId();
        String providerId = login.getName();

        User user = userService.findOrCreateUserByProviderAndProviderId(provider, providerId);

        response.setContentType("application/json");
        response.setStatus(HttpServletResponse.SC_OK);
        response.getWriter().write("{\"token\":\"" + jwtService.generateToken(user) + "\"}");
    }
}
