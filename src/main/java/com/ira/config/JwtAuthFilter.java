package com.ira.config;

import com.ira.model.User;
import com.ira.repository.UserRepository;
import com.ira.service.JwtService;
import io.jsonwebtoken.io.IOException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.util.ArrayList;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserRepository userRepo;

    public JwtAuthFilter(JwtService jwtService, UserRepository userRepo) {
        this.jwtService = jwtService;
        this.userRepo = userRepo;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException, java.io.IOException {

        String path = request.getServletPath();

        // ✅ Public endpoints
        if (path.startsWith("/auth/")) {
            filterChain.doFilter(request, response);
            return;
        }

        // ✅ Step 1 — Wajib punya API KEY
        String apiKey = request.getHeader("X-API-KEY");

        if (apiKey == null || apiKey.isBlank()) {
            sendError(response, 401, "Missing API Key");
            return;
        }

        // ✅ Validasi API KEY
        User user = userRepo.findByApiKey(apiKey).orElse(null);
        if (user == null) {
            sendError(response, 403, "Invalid API Key");
            return;
        }

        // ✅ Step 2 — Wajib punya Bearer Token
        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            sendError(response, 401, "Missing Bearer Token");
            return;
        }

        String token = authHeader.substring(7);

        try {
            // ✅ Validasi Token
            String username = jwtService.extractUsername(token);

            // Username dari JWT harus sama dengan user API KEY
            if (!username.equals(user.getUsername())) {
                sendError(response, 403, "Token does not match API Key owner");
                return;
            }

            // ✅ Set Authentication
            UsernamePasswordAuthenticationToken authToken =
                    new UsernamePasswordAuthenticationToken(
                            user,
                            null,
                            new ArrayList<>()
                    );

            SecurityContextHolder.getContext().setAuthentication(authToken);

        } catch (io.jsonwebtoken.ExpiredJwtException e) {
            sendError(response, 401, "JWT Token Expired");
            return;

        } catch (io.jsonwebtoken.SignatureException e) {
            sendError(response, 401, "Invalid JWT Signature");
            return;

        } catch (io.jsonwebtoken.MalformedJwtException e) {
            sendError(response, 401, "Malformed JWT Token");
            return;

        } catch (Exception e) {
            sendError(response, 401, "Invalid JWT Token");
            return;
        }

        filterChain.doFilter(request, response);
    }

    private void sendError(HttpServletResponse response, int status, String message)
            throws IOException, java.io.IOException {

        response.setStatus(status);
        response.setContentType("application/json");
        response.getWriter().write(
                "{ \"status\": " + status + ", \"error\": \"" + message + "\" }"
        );
    }
}
