//package com.example.splitwise.config;
//
//import jakarta.servlet.FilterChain;
//import jakarta.servlet.ServletException;
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
//import org.springframework.web.filter.OncePerRequestFilter;
//
//import java.io.IOException;
//
//@Component
//public class JwtFilter extends OncePerRequestFilter {
//
//    @Autowired
//    private JwtUtil jwtUtil;
//
//    @Override
//    protected void doFilterInternal(HttpServletRequest request,
//                                    HttpServletResponse response,
//                                    FilterChain filterChain) throws ServletException, IOException {
//
//        String path = request.getRequestURI();
//
//        HttpServletRequest req = (HttpServletRequest) request;
//        HttpServletResponse res = (HttpServletResponse) response;
//
//        // ✅ Allow CORS preflight requests immediately
//        if ("OPTIONS".equalsIgnoreCase(req.getMethod())) {
//            res.setHeader("Access-Control-Allow-Origin", "http://localhost:3000");
//            res.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
//            res.setHeader("Access-Control-Allow-Headers", "Authorization, Content-Type");
//            res.setHeader("Access-Control-Allow-Credentials", "true");
//            res.setStatus(HttpServletResponse.SC_OK);
//            return;
//        }
//        // Skip auth endpoints
//        if (path.startsWith("/api/auth")) {
//            filterChain.doFilter(request, response);
//            return;
//        }
//
//        String header = request.getHeader("Authorization");
//        if (header == null || !header.startsWith("Bearer ")) {
//            // not authorized
//            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
//            return;
//        }
//        String token = header.substring(7);
//        if (!jwtUtil.validateJwt(token)) {
//            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
//            return;
//        }
//        String userId = jwtUtil.getUserIdFromJwt(token);
//        // expose userId as request attribute for controllers/services
//        request.setAttribute("userId", userId);
//        filterChain.doFilter(request, response);
//    }
//}
