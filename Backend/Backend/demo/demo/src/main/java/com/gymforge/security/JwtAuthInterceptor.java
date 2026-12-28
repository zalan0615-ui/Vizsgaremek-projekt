package com.gymforge.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;


@Component
@RequiredArgsConstructor
public class JwtAuthInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler){

        if (request.getMethod().equals("OPTIONS")){
            return true;
        }

        //GOOGLE BEJELENTKEZÉS!!!
//---------------------------------------------
        String uri = request.getRequestURI();
        if (uri.equals("/api/auth/google")){
            return true;
        }
//---------------------------------------------

        String header = request.getHeader("Authorization");

        if (header == null || !header.startsWith("Bearer ")){
            response.setStatus(401);
            return false;
        }
        String token = header.substring(7);




        String role;
        try {
            Claims claims = jwtUtil.parseToken(token);
            role = claims.get("role", String.class);
        } catch (JwtException e){
            response.setStatus(401);
            return false;
        }

    if (request.getRequestURI().startsWith("/api/admin") && !"ADMIN".equals(role)){            response.setStatus(403);
            return false;
        }
        return true;

    }


}
