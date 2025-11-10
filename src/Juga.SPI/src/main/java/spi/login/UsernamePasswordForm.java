//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package spi.login;

import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.core.Response;
import model.AuthenticationContext;
import org.keycloak.authentication.AuthenticationFlowContext;
import org.keycloak.authentication.Authenticator;
import org.keycloak.forms.login.LoginFormsProvider;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.RealmModel;
import org.keycloak.models.UserModel;
import org.keycloak.services.managers.AuthenticationManager;
import service.SessionService;
import spi.AbstractUsernameFormAuthenticator;

import java.util.Map;

public class UsernamePasswordForm extends AbstractUsernameFormAuthenticator implements Authenticator {
    public UsernamePasswordForm() {
    }

    public void action(AuthenticationFlowContext context) {
        MultivaluedMap<String, String> formData = context.getHttpRequest().getDecodedFormParameters();
        if (formData.containsKey("cancel")) {
            context.cancelLogin();
        } else if (this.validateForm(context, formData)) {
            context.success();
        }
    }

    protected boolean validateForm(AuthenticationFlowContext context, MultivaluedMap<String, String> formData) {
        return this.validateUserAndPassword(context, formData);
    }

    public void authenticate(AuthenticationFlowContext context) {
        AuthenticationContext authenticationContext = null;
        try {
            authenticationContext = new AuthenticationContext();
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (authenticationContext == null) {
            throw new RuntimeException("SPI JUGA - UsernamePassword Form - Empty Authentication Context");
        }
        MultivaluedMap<String, String> formData = new MultivaluedHashMap<>();
        String loginHint = context.getAuthenticationSession().getClientNote("login_hint");
        String rememberMeUsername = AuthenticationManager.getRememberMeUsername(context.getSession());
        if (context.getUser() != null) {
            LoginFormsProvider form = context.form();
            form.setAttribute("usernameHidden", true);
            form.setAttribute("registrationDisabled", true);
            context.getAuthenticationSession().setAuthNote("USER_SET_BEFORE_USERNAME_PASSWORD_AUTH", "true");
        } else {
            context.getAuthenticationSession().removeAuthNote("USER_SET_BEFORE_USERNAME_PASSWORD_AUTH");
            if (loginHint != null || rememberMeUsername != null) {
                if (loginHint != null) {
                    formData.add("username", loginHint);
                } else {
                    formData.add("username", rememberMeUsername);
                    formData.add("rememberMe", "on");
                }
            }
        }

        String projectCodes = "*";
        try {
            final Map<String, String> config = context.getAuthenticatorConfig().getConfig();
            projectCodes = config.get("PROJECT_CODES");
            if(projectCodes == null){
                projectCodes = "*";
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        authenticationContext.setProjectCodes(projectCodes);
        authenticationContext.setOtpLimit(0);
        authenticationContext.setState("LOGIN");
        SessionService.set(context.getAuthenticationSession(), authenticationContext);

        Response challengeResponse = this.challenge(context, formData);
        context.challenge(challengeResponse);
    }

    public boolean requiresUser() {
        return false;
    }

    protected Response challenge(AuthenticationFlowContext context, MultivaluedMap<String, String> formData) {
        LoginFormsProvider forms = context.form();
        if (!formData.isEmpty()) {
            forms.setFormData(formData);
        }

        return forms.createLoginUsernamePassword();
    }

    public boolean configuredFor(KeycloakSession session, RealmModel realm, UserModel user) {
        return true;
    }

    public void setRequiredActions(KeycloakSession session, RealmModel realm, UserModel user) {
    }

    public void close() {
    }
}
