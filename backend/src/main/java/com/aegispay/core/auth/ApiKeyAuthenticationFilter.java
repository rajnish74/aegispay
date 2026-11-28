package com.aegispay.core.auth;

import com.aegispay.core.merchant.ApiKeyGenerator;
import com.aegispay.core.merchant.Merchant;
import com.aegispay.core.merchant.MerchantRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ApiKeyAuthenticationFilter extends OncePerRequestFilter {

    private static final String API_KEY_HEADER = "X-API-Key";

    private final MerchantRepository merchantRepository;
    private final ApiKeyGenerator apiKeyGenerator;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        final String rawApiKey = request.getHeader(API_KEY_HEADER);

        if (rawApiKey != null && !rawApiKey.isBlank()
                && SecurityContextHolder.getContext().getAuthentication() == null) {

            String hashedKey = apiKeyGenerator.sha256Hex(rawApiKey.trim());
            Merchant merchant = merchantRepository.findByApiKeySecretHashWithUser(hashedKey).orElse(null);

            if (merchant != null && merchant.getUser().isActive()) {
                User user = merchant.getUser();
                var authority = new SimpleGrantedAuthority("ROLE_" + user.getRole().name());
                var authToken = new UsernamePasswordAuthenticationToken(user, null, List.of(authority));
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        filterChain.doFilter(request, response);
    }
}