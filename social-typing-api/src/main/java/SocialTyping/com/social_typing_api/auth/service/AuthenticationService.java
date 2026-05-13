package SocialTyping.com.social_typing_api.auth.service;

import java.text.ParseException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.StringJoiner;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSObject;
import com.nimbusds.jose.JWSVerifier;
import com.nimbusds.jose.Payload;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;

import SocialTyping.com.social_typing_api.auth.dto.request.AuthenticationRequest;
import SocialTyping.com.social_typing_api.auth.dto.request.IntrospectRequest;
import SocialTyping.com.social_typing_api.auth.dto.request.RefreshRequest;
import SocialTyping.com.social_typing_api.auth.dto.response.AuthenticationResponse;
import SocialTyping.com.social_typing_api.auth.dto.response.IntrospectResponse;
import SocialTyping.com.social_typing_api.auth.repository.InvalidatedRepository;
import SocialTyping.com.social_typing_api.common.exception.AppException;
import SocialTyping.com.social_typing_api.common.exception.Errorcode;
import SocialTyping.com.social_typing_api.identity.entity.User;
import SocialTyping.com.social_typing_api.identity.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AuthenticationService {
    UserRepository userRepository;
    InvalidatedRepository invalidatedRepository;
    PasswordEncoder passwordEncoder;

    @NonFinal
    @Value("${jwt.signerKey}") // đọc biến từ file yaml
    protected String SIGNER_KEY;

    @NonFinal
    @Value("${jwt.valid-duration}") // đọc biến từ file yaml
    protected long VALID_DURATION;

    @NonFinal
    @Value("${jwt.refreshable-duration}") // đọc biến từ file yaml
    protected long REFRESHABLE_DURATION;

    public AuthenticationResponse authenticate(AuthenticationRequest request){
        User user = userRepository.findByEmail(request.getEmail())
            .orElseThrow(() -> new AppException(Errorcode.USER_NOT_FOUND));
        
        boolean authenticated = passwordEncoder.matches(request.getPassword(), user.getPassword());
        if (!authenticated) {
            throw new AppException(Errorcode.UNAUTHENTICATED);
        }

        String token = generateToken(user);
        String refreshToken = generateRefreshToken(user);

        return AuthenticationResponse.builder()
                .isAuthenticated(authenticated)
                .accessToken(token)
                .refreshToken(refreshToken)
            .build();
    }

    private String generateToken(User user){
        JWSHeader header = new JWSHeader(JWSAlgorithm.HS512);

        JWTClaimsSet jwtClaimsSet = new JWTClaimsSet.Builder()
                .subject(user.getId())
                .issuer("tranbatong")
                .issueTime(new Date())
                .expirationTime( new Date(
                    Instant.now().plus(VALID_DURATION, ChronoUnit.MINUTES).toEpochMilli()
                ))
                .jwtID(UUID.randomUUID().toString())
                .claim("scope", buildScope(user))
                .claim("type", "access")
                .build();
        Payload payload = new Payload(jwtClaimsSet.toJSONObject());

        JWSObject jwsObject = new JWSObject(header, payload);

        try {
            jwsObject.sign(new MACSigner(SIGNER_KEY.getBytes()));
            return jwsObject.serialize();
        } catch (JOSEException e) {
            throw new RuntimeException(e);
        }
    }
    private String buildScope(User user){
        StringJoiner stringJoiner = new StringJoiner(" ");
        if (!CollectionUtils.isEmpty(user.getRoles())) {
            user.getRoles().forEach(role ->{
                stringJoiner.add("ROLE_" + role.getRoleName()); // Có thể bổ sung permission
            });
        }
        return stringJoiner.toString();
    }

    public IntrospectResponse introspect(IntrospectRequest request) throws JOSEException, ParseException{
        String token = request.getAccessToken();
        
        try {
            verifyToken(token);
            return IntrospectResponse.builder()
                .valid(true)
                .build();
        } catch (AppException e) {
            return IntrospectResponse.builder()
                .valid(false)
                .build();
        }
    }

    private SignedJWT verifyToken(String token) throws JOSEException, ParseException{
        JWSVerifier verifier = new MACVerifier(SIGNER_KEY.getBytes());

        SignedJWT signedJWT = SignedJWT.parse(token);

        boolean verified = signedJWT.verify(verifier);

        if (!verified) {
            throw new AppException(Errorcode.INVALID_TOKEN);
        }
        Date expiryTime = signedJWT.getJWTClaimsSet().getExpirationTime();
        if (!(expiryTime.after(new Date()))) {
            throw new AppException(Errorcode.INVALID_TOKEN);
        }
        if (invalidatedRepository.existsById(signedJWT.getJWTClaimsSet().getJWTID())) {
            throw new AppException((Errorcode.INVALID_TOKEN));
        }

        return signedJWT;
    }

    public AuthenticationResponse refreshToken(RefreshRequest request) throws ParseException, JOSEException {
        String token = request.getRefreshToken();

        SignedJWT signedJWT = verifyRefreshToken(token);

        String userId = signedJWT.getJWTClaimsSet().getSubject();

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(Errorcode.USER_NOT_FOUND));

    
        // String jit = signedJWT.getJWTClaimsSet().getJWTID();
        // Date expiryTime = signedJWT.getJWTClaimsSet().getExpirationTime();
        // InvalidatedToken invalidatedToken = InvalidatedToken.builder()
        //         .id(jit)
        //         .expiryTime(expiryTime)
        //         .build();
        // invalidatedRepository.save(invalidatedToken);


        String newAccessToken = generateToken(user);
        String newRefreshToken = generateRefreshToken(user);

        return AuthenticationResponse.builder()
                .isAuthenticated(true)
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .build();
    }

    private String generateRefreshToken(User user){
        JWSHeader header = new JWSHeader(JWSAlgorithm.HS512);

        JWTClaimsSet jwtClaimsSet = new JWTClaimsSet.Builder()
                .subject(user.getId())
                .issuer("tranbatong")
                .issueTime(new Date())
                .expirationTime(new Date(
                    Instant.now().plus(REFRESHABLE_DURATION, ChronoUnit.MINUTES).toEpochMilli()
                ))
                .jwtID(UUID.randomUUID().toString())
                .claim("type", "refresh")
                .build();
        
        Payload payload = new Payload(jwtClaimsSet.toJSONObject());
        JWSObject jwsObject = new JWSObject(header, payload);

        try {
            jwsObject.sign(new MACSigner(SIGNER_KEY.getBytes()));
            return jwsObject.serialize();
        } catch (JOSEException e) {
            throw new RuntimeException(e);
        }
    }

    public SignedJWT verifyRefreshToken( String token) throws JOSEException, ParseException{
        JWSVerifier verifier = new MACVerifier(SIGNER_KEY.getBytes());
        SignedJWT signedJWT = SignedJWT.parse(token);

        boolean verified = signedJWT.verify(verifier);
        if (!verified) {
            throw new AppException(Errorcode.INVALID_TOKEN);
        }

        Date expiryTime = signedJWT.getJWTClaimsSet().getExpirationTime();
        if (!(expiryTime.after(new Date()))) {
            throw new AppException(Errorcode.INVALID_TOKEN);
        }

        if (invalidatedRepository.existsById(signedJWT.getJWTClaimsSet().getJWTID())) {
            throw new AppException(Errorcode.INVALID_TOKEN);
        }

        return signedJWT;
    }
}
