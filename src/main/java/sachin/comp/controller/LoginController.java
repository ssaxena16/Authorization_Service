package sachin.comp.controller;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import sachin.comp.dto.request.LoginRequest;
import sachin.comp.dto.response.LoginResponse;
import sachin.comp.entity.MerchantUser;
import sachin.comp.service.AuthorizationService;
import sachin.comp.service.MerchantUserService;

import java.io.IOException;

@Controller
@RequestMapping("/login")
public class LoginController {

    private final MerchantUserService merchantUserService;
    private final AuthorizationService authorizationService;

    public LoginController(
            MerchantUserService merchantUserService,
            AuthorizationService authorizationService) {

        this.merchantUserService =
                merchantUserService;

        this.authorizationService =
                authorizationService;
    }

    @PostMapping
    public ResponseEntity<?> login(
            @RequestBody LoginRequest request,
            HttpSession session,
            HttpServletResponse response)
            throws IOException {

        MerchantUser user =
                merchantUserService.authenticate(
                        request.username(),
                        request.password()
                );

        session.setAttribute(
                "AUTHENTICATED_USER",
                user.getId()
        );
        return ResponseEntity.ok()
                .body(new LoginResponse(true, request.username(),
                        "Merc12", "Login Successfull"));
    }
}
