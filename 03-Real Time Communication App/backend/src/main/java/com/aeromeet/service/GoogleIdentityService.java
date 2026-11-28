package com.aeromeet.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.server.ResponseStatusException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Map;

@Service
public class GoogleIdentityService {
    private final RestClient http=RestClient.builder().requestFactory(requestFactory()).build();
    private final String clientId;
    public GoogleIdentityService(@Value("${app.google-client-id:}") String clientId){this.clientId=clientId;}

    private static SimpleClientHttpRequestFactory requestFactory(){
        var factory=new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000);
        factory.setReadTimeout(5000);
        return factory;
    }

    public GoogleProfile verify(String idToken){
        if(clientId.isBlank())throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Google sign-in is not configured on the server");
        try{
            String encoded=URLEncoder.encode(idToken,StandardCharsets.UTF_8);
            Map<?,?> claims=http.get().uri("https://oauth2.googleapis.com/tokeninfo?id_token="+encoded).retrieve().body(Map.class);
            if(claims==null)throw new IllegalArgumentException("Empty token response");
            String audience=String.valueOf(claims.get("aud"));
            String issuer=String.valueOf(claims.get("iss"));
            String email=String.valueOf(claims.get("email"));
            String subject=String.valueOf(claims.get("sub"));
            String verified=String.valueOf(claims.get("email_verified"));
            long expires=Long.parseLong(String.valueOf(claims.get("exp")));
            if(!clientId.equals(audience)||!(issuer.equals("accounts.google.com")||issuer.equals("https://accounts.google.com"))||!"true".equalsIgnoreCase(verified)||email.isBlank()||subject.isBlank()||expires<=Instant.now().getEpochSecond())throw new IllegalArgumentException("Google token claims did not pass validation");
            Object nameClaim=claims.get("name");
            String name=nameClaim==null||nameClaim.toString().isBlank()?email.substring(0,email.indexOf('@')):nameClaim.toString();
            return new GoogleProfile(email.toLowerCase(),name);
        }catch(Exception ex){
            if(ex instanceof ResponseStatusException status)throw status;
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Google identity token is invalid or expired");
        }
    }
    public record GoogleProfile(String email,String name){}
}
