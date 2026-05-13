package SocialTyping.com.social_typing_api.auth.controller;

import java.text.ParseException;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.nimbusds.jose.JOSEException;

import SocialTyping.com.social_typing_api.auth.dto.request.AuthenticationRequest;
import SocialTyping.com.social_typing_api.auth.dto.request.IntrospectRequest;
import SocialTyping.com.social_typing_api.auth.dto.request.RefreshRequest;
import SocialTyping.com.social_typing_api.auth.dto.response.AuthenticationResponse;
import SocialTyping.com.social_typing_api.auth.dto.response.IntrospectResponse;
import SocialTyping.com.social_typing_api.auth.service.AuthenticationService;
import SocialTyping.com.social_typing_api.common.dto.response.ApiResponse;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AuthenticationController {

    AuthenticationService authenticationService;

    @PostMapping
    ApiResponse<AuthenticationResponse> auth (@RequestBody AuthenticationRequest request){
        return ApiResponse.<AuthenticationResponse>builder()
                .code(1000)
                .result(authenticationService.authenticate(request))
                .build();
    }

    @PostMapping("/introspect")
    ApiResponse<IntrospectResponse> introspect(@RequestBody IntrospectRequest request) throws JOSEException, ParseException{
        return ApiResponse.<IntrospectResponse>builder()
                .code(1000)
                .result(authenticationService.introspect(request))
                .build();
    }

    @PostMapping("/refresh")
    ApiResponse<AuthenticationResponse> refresh(@RequestBody RefreshRequest request) throws ParseException, JOSEException{
        return ApiResponse.<AuthenticationResponse>builder()
                .code(1000)
                .result(authenticationService.refreshToken(request))
                .build();
    }
}
