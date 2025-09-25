package com.my.jwt_test.controller;

import com.my.jwt_test.dto.JoinDTO;
import com.my.jwt_test.dto.LoginRequest;
import com.my.jwt_test.dto.TokenResponse;
import com.my.jwt_test.myjwt.JWTUtil;
import com.my.jwt_test.repository.UserRepository;
import com.my.jwt_test.service.JoinService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JoinService joinService;
    private final JWTUtil jwtUtil;
    private final UserRepository userRepository;

    // [POSTMAN] POST http://localhost:8080/api/auth/join
    // Body(JSON): {"username":"hs","password":"1234"}
    @PostMapping("/join")
    public ResponseEntity<?> join(@RequestBody JoinDTO dto) {
        joinService.join(dto);
        return ResponseEntity.ok().build();
    }

    // [POSTMAN] POST http://localhost:8080/api/auth/login
    // Body(JSON): {"username":"hs","password":"1234"}
    // Resp: {"accessToken":"...","refreshToken":"..."}
    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@RequestBody LoginRequest req) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword())
        );
        var role = userRepository.findByUsername(req.getUsername()).orElseThrow().getRole().name();
        String access  = jwtUtil.createAccessToken(req.getUsername(), role);
        String refresh = jwtUtil.createRefreshToken(req.getUsername(), role);
        return ResponseEntity.ok(new TokenResponse(access, refresh));
    }

    // [POSTMAN] POST http://localhost:8080/api/auth/reissue?refreshToken=<token>
    @PostMapping("/reissue")
    public ResponseEntity<TokenResponse> reissue(@RequestParam("refreshToken") String refreshToken) {
        if (jwtUtil.isExpired(refreshToken)) return ResponseEntity.status(401).build();
        String username = jwtUtil.getUsername(refreshToken);
        String role = jwtUtil.getRole(refreshToken);
        String newAccess  = jwtUtil.createAccessToken(username, role);
        String newRefresh = jwtUtil.createRefreshToken(username, role);
        return ResponseEntity.ok(new TokenResponse(newAccess, newRefresh));
    }
}
