package keycloak.social.edevlet;


import org.keycloak.broker.oidc.OAuth2IdentityProviderConfig;
import org.keycloak.broker.provider.AbstractIdentityProviderFactory;
import org.keycloak.models.IdentityProviderModel;
import org.keycloak.broker.social.SocialIdentityProviderFactory;
import org.keycloak.models.KeycloakSession;
import org.keycloak.provider.ProviderConfigProperty;
import org.keycloak.provider.ProviderConfigurationBuilder;

import java.util.List;

public class EDevletIdentityProviderFactory extends AbstractIdentityProviderFactory<EDevletIdentityProvider>
        implements SocialIdentityProviderFactory<EDevletIdentityProvider> {

    public EDevletIdentityProviderFactory() {
        super();
    }

    public static final String PROVIDER_ID = "edevlet";

    @Override
    public String getName() {
        return "EDevlet";
    }

    @Override
    public EDevletIdentityProvider create(KeycloakSession session, IdentityProviderModel model) {
        return new EDevletIdentityProvider(session, new OAuth2IdentityProviderConfig(model), model);
    }

    @Override
    public OAuth2IdentityProviderConfig createConfig() {
        var config = new OAuth2IdentityProviderConfig();
        config.getConfig().put("useJwksUrl", "true");

        return new OAuth2IdentityProviderConfig();
    }

    @Override
    public List<ProviderConfigProperty> getConfigProperties() {
        List<ProviderConfigProperty> properties = ProviderConfigurationBuilder.create()
                .property().name("AUTH_URL")
                .type(ProviderConfigProperty.STRING_TYPE)
                .label("AUTH_URL")
                .required(true)
                .defaultValue("https://giris.build.turkiye.gov.tr/OAuth2AuthorizationServer/AuthorizationController")
                .add()
                .property().name("TOKEN_URL")
                .type(ProviderConfigProperty.STRING_TYPE)
                .label("TOKEN_URL")
                .required(true)
                .defaultValue("https://giris.build.turkiye.gov.tr/OAuth2AuthorizationServer/AccessTokenController")
                .add()
                .property().name("PROFILE_URL")
                .type(ProviderConfigProperty.STRING_TYPE)
                .label("PROFILE_URL")
                .required(true)
                .defaultValue("https://giris.build.turkiye.gov.tr/OAuth2AuthorizationServer/AuthenticationController")
                .add()
                .build();

        return properties;
    }

    @Override
    public String getId() {
        return PROVIDER_ID;
    }
}