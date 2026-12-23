
package com.tcs.ecommerce.common.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class MockIdentityClient {

    private final RestClient restClient;

    public MockIdentityClient(
            RestClient.Builder builder,
            @Value("${identity.base-url}") String baseUrl
    ) {
        this.restClient = builder.baseUrl(baseUrl).build();
    }

    public AuthenticatedUser getCurrentUser(String token) {
        System.out.println("The token is " + token);

        return restClient.get()
                .uri("/api/identity/me")
                .header(HttpHeaders.AUTHORIZATION, token)
                .retrieve()
                .body(AuthenticatedUser.class);
    }
}
