package com.smartcampus.filter;

import java.io.IOException;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.smartcampus.service.UserActivityService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Component
@Order(Ordered.LOWEST_PRECEDENCE)
public class UserActivityFilter extends OncePerRequestFilter {

    private final UserActivityService userActivityService;

    public UserActivityFilter(
            UserActivityService userActivityService) {
        this.userActivityService = userActivityService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        try {
            Authentication authentication =
                    SecurityContextHolder.getContext().getAuthentication();

            if (authentication != null
                    && authentication.isAuthenticated()
                    && !(authentication instanceof AnonymousAuthenticationToken)) {

                // Do not create a new session just to track activity.
                HttpSession session = request.getSession(false);

                if (session != null) {
                    userActivityService.recordActivity(
                            authentication.getName(),
                            session.getId());
                }
            }
        } finally {
            filterChain.doFilter(request, response);
        }
    }
}