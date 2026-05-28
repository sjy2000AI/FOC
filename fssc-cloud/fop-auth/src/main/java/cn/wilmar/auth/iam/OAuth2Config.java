package cn.wilmar.auth.iam;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository;
import org.springframework.security.oauth2.core.AuthorizationGrantType;

@Configuration
public class OAuth2Config {

    private final IamLoginProperties iamProperties;

    public OAuth2Config(IamLoginProperties iamProperties) {
        this.iamProperties = iamProperties;
    }

    @Bean
    public ClientRegistrationRepository clientRegistrationRepository() {
        return new InMemoryClientRegistrationRepository(
                ClientRegistration.withRegistrationId("iam")
                        .clientId(iamProperties.getApiId())
                        .clientSecret(iamProperties.getApiSecret())
//                        .scope("openid", "profile", "email")
                        .authorizationUri(iamProperties.getLoginUrl())
                        .tokenUri(iamProperties.getTokenUrl())
                        .userInfoUri(iamProperties.getTokenUrl())
                        .clientName("iam")
                        .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                        .redirectUri(iamProperties.getRedirectUri())
                        .build()
        );
    }
}
