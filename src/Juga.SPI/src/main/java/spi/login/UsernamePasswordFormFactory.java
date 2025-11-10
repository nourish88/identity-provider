//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package spi.login;

import java.util.List;

import org.keycloak.Config;
import org.keycloak.authentication.Authenticator;
import org.keycloak.authentication.AuthenticatorFactory;
import org.keycloak.models.AuthenticationExecutionModel;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.KeycloakSessionFactory;
import org.keycloak.models.AuthenticationExecutionModel.Requirement;
import org.keycloak.provider.ProviderConfigProperty;
import org.keycloak.provider.ProviderConfigurationBuilder;

public class UsernamePasswordFormFactory implements AuthenticatorFactory {
    public static final String PROVIDER_ID = "juga-auth-username-password-form";
    //public static final UsernamePasswordForm SINGLETON = new UsernamePasswordForm();
    public static final AuthenticationExecutionModel.Requirement[] REQUIREMENT_CHOICES;

    public UsernamePasswordFormFactory() {
    }

    public Authenticator create(KeycloakSession session) {
        return new UsernamePasswordForm();
    }

    public void init(Config.Scope config) {
    }

    public void postInit(KeycloakSessionFactory factory) {
    }

    public void close() {
    }

    public String getId() {
        return PROVIDER_ID;
    }

    public String getReferenceCategory() {
        return "password";
    }

    public boolean isConfigurable() {
        return true;
    }

    public AuthenticationExecutionModel.Requirement[] getRequirementChoices() {
        return REQUIREMENT_CHOICES;
    }

    public String getDisplayType() {
        return "JUGA - Username Password Form";
    }

    public String getHelpText() {
        return "JUGA - Validates a username and password from spi.login form.";
    }

    @Override
    public List<ProviderConfigProperty> getConfigProperties() {

        return ProviderConfigurationBuilder.create()
                .property().name("PROJECT_CODES")
                .type(ProviderConfigProperty.STRING_TYPE)
                .label("PROJECT_CODES(separate with comma ',')")
                .required(true)
                .defaultValue("*")
                .helpText("Project Codes to be checked for user roles & projects. Separate with comma ','")
                .add()
                .build();
    }

    public boolean isUserSetupAllowed() {
        return false;
    }

    static {
        REQUIREMENT_CHOICES = new AuthenticationExecutionModel.Requirement[]{Requirement.REQUIRED};
    }
}
