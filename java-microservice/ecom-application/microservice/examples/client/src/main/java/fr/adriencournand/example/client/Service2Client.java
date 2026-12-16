package fr.adriencournand.example.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.OAuth2AuthorizeRequest;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

/**
 * This class is responsible of fetching the data from the resource server
 * Service2Client
 */
@Service
public class Service2Client {
    private final RestTemplate rest;
    private final OAuth2AuthorizedClientManager manager;

    @Value("${service2.url}")
    String service2Url;

    public Service2Client(RestTemplate rest, OAuth2AuthorizedClientManager manager) {
        this.rest = rest;
        this.manager = manager;
    }

    public String fetchData() {
        // var authRequest = OAuth2AuthorizeRequest
        // // Get client ID from the configuration : keycloak-client.client-id
        // .withClientRegistrationId("keycloak-client")
        // // Just a random name
        // .principal("machine")
        // .build();

        // var client = manager.authorize(authRequest);
        // String token = client.getAccessToken().getTokenValue();

        // HttpHeaders header = new HttpHeaders();
        // header.setBearerAuth(token);

        // var resp = rest.exchange("http://localhost:8082" + "/data", HttpMethod.GET,
        // new HttpEntity<>(header),
        // String.class);

        // return resp.getBody();

        // Created by the spring framework anytime an authenticated requested is
        // performed
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String incomingToken = null;

        if (auth instanceof JwtAuthenticationToken jwtAuthenticationToken) {
            incomingToken = jwtAuthenticationToken.getToken().getTokenValue();
        }

        HttpHeaders header = new HttpHeaders();
        header.setBearerAuth(incomingToken);

        var resp = rest.exchange("http://localhost:8082" + "/data", HttpMethod.GET,
                new HttpEntity<>(header),
                String.class);

        return resp.getBody();
    }
}
