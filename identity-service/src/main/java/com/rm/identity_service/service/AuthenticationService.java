package com.rm.identity_service.service;

import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.rm.identity_service.dto.request.AuthenticationRequest;
import com.rm.identity_service.dto.request.IntrospectRequest;
import com.rm.identity_service.dto.response.AuthenticationResponse;
import com.rm.identity_service.dto.response.IntrospectResponse;
import com.rm.identity_service.entity.User;
import com.rm.identity_service.enums.ErrorCode;
import com.rm.identity_service.exception.AppException;
import com.rm.identity_service.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.weaver.ast.Var;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.parameters.P;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.text.ParseException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Objects;
import java.util.StringJoiner;
import java.util.UUID;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
@Slf4j
public class AuthenticationService {
    UserRepository userRepository;
    PasswordEncoder passwordEncoder;

    @NonFinal
    @Value("${jwt.expire-time}")
    protected long EXPIRE_TIME;
    @NonFinal
    @Value("${jwt.refresh-time}")
    protected long REFRESH_TIME;
    @NonFinal
    @Value("${jwt.signer-key}")
    protected String SIGNER_KEY;

    //introspect a token
    public IntrospectResponse introspect (IntrospectRequest request) {
        var token = request.getToken();
        boolean isValid = true;
        try{
            verifyToken(token);
        } catch (ParseException | JOSEException e) {
            isValid = false;
        }
        return IntrospectResponse.builder()
                .valid(isValid)
                .build();
    }

    //authenticate
    public AuthenticationResponse authenticate (AuthenticationRequest request) throws JOSEException {
        //check if user existed
        var user = userRepository
                .findByUsername(request.getUsername())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        //check password
        boolean authenticated = passwordEncoder.matches(request.getPassword(), user.getPassword());
        if(!authenticated) throw new AppException(ErrorCode.UNAUTHENTICATED);

        // gen token
        var token = generateToken(user);
        return AuthenticationResponse.builder()
                .token(token)
                .isAuthenticated(true)
                .build();
    }

    //generate token
    private String generateToken(User user) throws JOSEException {
        //make Header with alg HS512
        JWSHeader jwsHeader = new JWSHeader(JWSAlgorithm.HS512);
        // prepare claimsSet
       JWTClaimsSet claimsSet = new JWTClaimsSet.Builder()
               .subject(user.getUsername())
               .issuer("resource-mn")
               .issueTime(new Date())
               .expirationTime(new Date(Instant.now().plus(EXPIRE_TIME,ChronoUnit.HOURS).toEpochMilli()))
               .claim("scope", buildScope(user))
               .build();
        //Convert the claimsSet to Json, wrap it inside a payload object,
        //representing the data would be signed and included in JWT.
        Payload payload = new Payload(claimsSet.toJSONObject());

        //Combine the header and payload to JWSObject
        JWSObject jwsObject = new JWSObject(jwsHeader, payload);
        //sign JWSObject with key, then convert it into a compact format JWT
        // by using serialize();
        JWSSigner signer = new MACSigner(SIGNER_KEY);
        jwsObject.sign(signer);
        return jwsObject.serialize();
    }

    //verify token
    private SignedJWT verifyToken(String token) throws JOSEException, ParseException {
        //call JWSVerifier with key
        JWSVerifier verifier = new MACVerifier(SIGNER_KEY);
        // parse the token into signedJWT object
        SignedJWT signedJWT = SignedJWT.parse(token);
        //get claimsSet
        Date expireTime = signedJWT.getJWTClaimsSet().getExpirationTime();
        //compare
        var verify = signedJWT.verify(verifier);
        var isExpired = expireTime.after(new Date());
        if(!(verify && isExpired))
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        return signedJWT;
    }

    //refresh token

    //handle logout

    //Build a scope format for user's role
    private String buildScope(User user) {
        StringJoiner stringJoiner = new StringJoiner(" ");
        if(!CollectionUtils.isEmpty(user.getRoles())){
            user.getRoles().forEach(role -> stringJoiner.add("ROLE_" + role.getRoleType()));
        }
        return stringJoiner.toString();
    }
}
