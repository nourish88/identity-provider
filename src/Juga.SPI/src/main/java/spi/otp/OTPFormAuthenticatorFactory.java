//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package spi.otp;

import java.util.List;

import org.keycloak.Config;
import org.keycloak.authentication.Authenticator;
import org.keycloak.authentication.AuthenticatorFactory;
import org.keycloak.models.AuthenticationExecutionModel;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.KeycloakSessionFactory;
import org.keycloak.provider.ProviderConfigProperty;
import org.keycloak.provider.ProviderConfigurationBuilder;

public class OTPFormAuthenticatorFactory implements AuthenticatorFactory {
    public static final String PROVIDER_ID = "juga-auth-otp-form";
    public static final AuthenticationExecutionModel.Requirement[] REQUIREMENT_CHOICES;

    public OTPFormAuthenticatorFactory() {
    }

    public Authenticator create(KeycloakSession session) {
        return new OTPFormAuthenticator(session);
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
        return "otp";
    }

    @Override
    public boolean isConfigurable() {
        return true;
    }

    public boolean isUserSetupAllowed() {
        return false;
    }

    public AuthenticationExecutionModel.Requirement[] getRequirementChoices() {
        return REQUIREMENT_CHOICES;
    }

    public String getDisplayType() {
        return "JUGA - OTP Form";
    }

    public String getHelpText() {
        return "JUGA - Validates a OTP on a separate OTP form.";
    }

    @Override
    public List<ProviderConfigProperty> getConfigProperties() {

        return ProviderConfigurationBuilder.create()

                .property().name("DB_HOST")
                .type(ProviderConfigProperty.STRING_TYPE)
                .label("DB_HOST")
                .required(true)
                .defaultValue("10.3.75.21")
                .helpText("DB host")
                .add()

                .property().name("DB_PORT")
                .type(ProviderConfigProperty.STRING_TYPE)
                .label("DB_PORT")
                .required(true)
                .defaultValue("1453")
                .helpText("DB port")
                .add()

                .property().name("DB_NAME")
                .type(ProviderConfigProperty.STRING_TYPE)
                .label("DB_NAME")
                .required(true)
                .defaultValue("AS400")
                .helpText("DB name")
                .add()

                .property().name("DB_USER")
                .type(ProviderConfigProperty.STRING_TYPE)
                .label("DB_USER")
                .required(true)
                .defaultValue("klnBTS")
                .helpText("DB user")
                .add()

                .property().name("DB_PASS")
                .type(ProviderConfigProperty.PASSWORD)
                .label("DB_PASS")
                .required(true)
                .defaultValue("")
                .helpText("DB password")
                .add()

                .property().name("OTP_URL")
                .type(ProviderConfigProperty.STRING_TYPE)
                .label("OTP_URL")
                .required(true)
                .defaultValue("")
                .helpText("OTP URL")
                .add()

                .property().name("OTP_SEND_PATH")
                .type(ProviderConfigProperty.STRING_TYPE)
                .label("OTP_SEND_PATH")
                .required(true)
                .defaultValue("")
                .helpText("OTP send path")
                .add()

                .property().name("OTP_VERIFY_PATH")
                .type(ProviderConfigProperty.STRING_TYPE)
                .label("OTP_VERIFY_PATH")
                .required(true)
                .defaultValue("")
                .helpText("OTP verification path")
                .add()

                .property().name("OTP_LIMIT")
                .type(ProviderConfigProperty.STRING_TYPE)
                .label("OTP_LIMIT")
                .required(true)
                .defaultValue("")
                .helpText("Limit to resend OTP")
                .add()

                .property().name("OTP_SUCCESS_CODE")
                .type(ProviderConfigProperty.STRING_TYPE)
                .label("OTP_SUCCESS_CODE")
                .required(true)
                .defaultValue("200")
                .helpText("OTP success code")
                .add()

                .property().name("OTP_METHOD")
                .type(ProviderConfigProperty.STRING_TYPE)
                .label("OTP_METHOD")
                .required(true)
                .defaultValue("1")
                .helpText("OTP METHOD")
                .add()

                .property().name("OTP_VALIDATION_TIME")
                .type(ProviderConfigProperty.STRING_TYPE)
                .label("OTP_VALIDATION_TIME_SEC")
                .required(true)
                .defaultValue("180")
                .helpText("OTP validation time in seconds")
                .add()

                .property().name("OTP_EXCLUDE_USERS")
                .type(ProviderConfigProperty.STRING_TYPE)
                .label("OTP_EXCLUDE_USERS(separate with comma ',')")
                .required(true)
                .defaultValue("")
                .helpText("Usernames to be excluded from OTP validation. Separate with comma ','")
                .add()

                .property().name("APPLICATION_NAME")
                .type(ProviderConfigProperty.STRING_TYPE)
                .label("APPLICATION_NAME")
                .required(true)
                .defaultValue("")
                .helpText("Application name to be used in OTP message")
                .add()

                .property().name("APPLICATION_TOKEN")
                .type(ProviderConfigProperty.STRING_TYPE)
                .label("APPLICATION_TOKEN")
                .required(true)
                .defaultValue("")
                .helpText("Application token to be used in OTP message")
                .add()

                .build();
    }

    static {
        REQUIREMENT_CHOICES = new AuthenticationExecutionModel.Requirement[]{AuthenticationExecutionModel.Requirement.REQUIRED};
    }
}
