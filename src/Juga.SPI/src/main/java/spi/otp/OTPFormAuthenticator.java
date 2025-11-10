//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package spi.otp;

import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.core.Response;

import java.util.*;
import java.util.logging.Logger;

import model.AuthenticationContext;
import model.SendOTPResponse;
import org.keycloak.authentication.AuthenticationFlowContext;
import org.keycloak.authentication.AuthenticationFlowError;
import org.keycloak.authentication.Authenticator;
import org.keycloak.authentication.CredentialValidator;
import org.keycloak.authentication.RequiredActionFactory;
import org.keycloak.authentication.RequiredActionProvider;
import org.keycloak.authentication.requiredactions.UpdateTotp;
import org.keycloak.credential.CredentialProvider;
import org.keycloak.credential.OTPCredentialProvider;
import org.keycloak.forms.login.LoginFormsProvider;
import org.keycloak.models.*;
import org.keycloak.models.UserModel.RequiredAction;
import org.keycloak.sessions.AuthenticationSessionModel;
import service.OTPService;
import service.SessionService;
import service.UserService;
import spi.AbstractUsernameFormAuthenticator;

public class OTPFormAuthenticator extends AbstractUsernameFormAuthenticator implements Authenticator, CredentialValidator<OTPCredentialProvider> {
    private String APPLICATION_NAME;
    private String APPLICATION_TOKEN;
    private String OTP_URL;
    private String OTP_SEND_PATH;
    private String OTP_VERIFY_PATH;
    private int OTP_SUCCESS_CODE;
    private int OTP_VALIDATION_TIME;
    private int OTP_LIMIT = 10;
    private String DB_HOST = "";
    private String DB_PORT = "";
    private String DB_NAME = "";
    private String DB_USER = "";
    private String DB_PASS;
    private OTPService otpService;
    private UserService userService;
    private String SMS_TYPE_OTP = "1";

    private String OTP_EXCLUDE_USERS = "*";

    private final KeycloakSession session;

    public OTPFormAuthenticator(KeycloakSession session) {
        this.session = session;
    }

    public void action(AuthenticationFlowContext context) {
        defineParameters(context);
        this.validateOTP(context);
    }


    public void authenticate(AuthenticationFlowContext context) {
        AuthenticationContext authenticationContext = null;
        try {
            authenticationContext = SessionService.getAuthenticationContext(context.getAuthenticationSession());
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (authenticationContext == null) {
            throw new RuntimeException("SPI JUGA - OTP Form - Empty Authentication Context");
        }
        if (!"LOGIN".equals(authenticationContext.getState())) {
            throw new RuntimeException("SPI JUGA - OTP Form - Wrong State");
        }

        defineParameters(context);
        try {
            if (authenticationContext.getOtpLimit() >= OTP_LIMIT) {
                throw new RuntimeException("SPI JUGA - OTP Form - Exceed OTP LIMIT");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            context.resetFlow();
        }


        var userid = context.getUser().getUsername();
        try {
            if (OTP_EXCLUDE_USERS.contains(userid)) {
                context.success();
                return;
            }
        } catch (Exception ex) {
            //ex.printStackTrace();
        }
        if (this.otpService == null) {
            this.otpService = new OTPService(this.session, OTP_URL, OTP_SEND_PATH, OTP_VERIFY_PATH, APPLICATION_NAME, APPLICATION_TOKEN);
        }
        if (this.userService == null) {
            try {
                this.userService = new UserService(DB_HOST, DB_PORT, DB_NAME, DB_USER, DB_PASS);
            } catch (Exception ex) {
                ex.printStackTrace();
                throw new RuntimeException("SPI JUGA - OTP Form - User Service Not Define");
            }
        }
        String gsmnumber = "";
        try {
            gsmnumber = userService.getProperty("CEPTLF", userid);
            int trialGSM = 0;
            while (gsmnumber == null && trialGSM < 5) {
                gsmnumber = userService.getProperty("CEPTLF", userid);
                trialGSM++;
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        if (gsmnumber == null) {
            gsmnumber = "";
        }

        String projectCodes = authenticationContext.getProjectCodes();
        if (projectCodes != null && !projectCodes.equals("*")) {
            List<String> projects = userService.getProjects(projectCodes, userid);
            int trialProjects = 0;
            while (projects == null && trialProjects < 5) {
                projects = userService.getProjects(projectCodes, userid);
                trialProjects++;
            }

            if (projects == null || projects.isEmpty()) {
                throw new RuntimeException("SPI JUGA - OTP Form - Not Found Project");
            }
        }
        if (isOTPResendValid(authenticationContext)) {
            var result = sendOtp(authenticationContext, userid, gsmnumber);
            SessionService.set(context.getAuthenticationSession(), authenticationContext);
            if (result == null || result.getCode() != OTP_SUCCESS_CODE) {
                UserModel userModel = context.getUser();
                context.getEvent().user(userModel).error("invalid_user_credentials");
                Response challengeResponse = this.challenge(context, "OTP gönderim işleminiz başarısız oldu, lütfen tekrar deneyiniz!", "totp");
                context.failureChallenge(AuthenticationFlowError.INVALID_CREDENTIALS, challengeResponse);
                return;
            }
        }

        Response challengeResponse = this.challenge(context, null);
        context.challenge(challengeResponse);
    }

    public void validateOTP(AuthenticationFlowContext context) {
        AuthenticationContext authenticationContext = null;
        try {
            authenticationContext = SessionService.getAuthenticationContext(context.getAuthenticationSession());
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (authenticationContext == null) {
            throw new RuntimeException("SPI JUGA - OTP Form - Empty Authentication Context");
        }
        if (!authenticationContext.getState().equals("LOGIN")) {
            throw new RuntimeException("SPI JUGA - OTP Form - Wrong State");
        }
        String gsmnumber = "";
        var userid = context.getUser().getUsername();
        if (this.otpService == null) {
            this.otpService = new OTPService(this.session, OTP_URL, OTP_SEND_PATH, OTP_VERIFY_PATH, APPLICATION_NAME, APPLICATION_TOKEN);
        }
        if (this.userService == null) {
            try {
                this.userService = new UserService(DB_HOST, DB_PORT, DB_NAME, DB_USER, DB_PASS);
            } catch (Exception ex) {
                ex.printStackTrace();
                throw new RuntimeException("SPI JUGA - OTP Form - User Service Not Define");
            }
        }

        try {
            gsmnumber = userService.getProperty("CEPTLF", userid);
            int trialGSM = 0;
            while (gsmnumber == null && trialGSM < 5) {
                gsmnumber = userService.getProperty("CEPTLF", userid);
                trialGSM++;
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        if (gsmnumber == null) {
            gsmnumber = "";
        }

        MultivaluedMap<String, String> inputData = context.getHttpRequest().getDecodedFormParameters();
        String otp = inputData.getFirst("otp");
        UserModel userModel = context.getUser();
        boolean userEnabled = this.enabledUser(context, userModel);
        if (userEnabled) {
            context.getAuthenticationSession().removeAuthNote("SESSION_INVALID");
        }

        if ("true".equals(context.getAuthenticationSession().getAuthNote("SESSION_INVALID"))) {
            context.getEvent().user(context.getUser()).error("invalid_authentication_session");
        } else if (!userEnabled) {
            context.getAuthenticationSession().setAuthNote("SESSION_INVALID", "true");
        } else if (otp == null) {
            Response challengeResponse = this.challenge(context, null);
            context.challenge(challengeResponse);
        } else if (!otp.matches("\\d{1,10}")) {
            context.getEvent().user(userModel).error("invalid_user_credentials");
            Response challengeResponse = this.challenge(context, "invalidTotpMessage", "totp");
            context.failureChallenge(AuthenticationFlowError.INVALID_CREDENTIALS, challengeResponse);
        } else if (!isOTPTimeValid(authenticationContext)) {
            if (isOTPResendValid(authenticationContext)) {
                var result = sendOtp(authenticationContext, userid, gsmnumber);
                SessionService.set(context.getAuthenticationSession(), authenticationContext);
                if (result == null || result.getCode() != OTP_SUCCESS_CODE) {
                    context.getEvent().user(userModel).error("invalid_user_credentials");
                    Response challengeResponse = this.challenge(context, "OTP zaman aşımından kaynaklı tekrar gönderim işleminiz başarısız oldu, lütfen tekrar deneyiniz!", "totp");
                    context.failureChallenge(AuthenticationFlowError.INVALID_CREDENTIALS, challengeResponse);
                    return;
                }
            }
            context.getEvent().user(userModel).error("invalid_user_credentials");
            Response challengeResponse = this.challenge(context, "OTP kod süreniz doldu, lütfen gönderilen yeni kodu giriniz!", "totp");
            context.failureChallenge(AuthenticationFlowError.INVALID_CREDENTIALS, challengeResponse);
        } else {
            var verifyOtp = otpService.verifyOTP(otp, userid);
            boolean valid = verifyOtp.getCode() == OTP_SUCCESS_CODE;
            if (!valid) {
                if (isOTPResendValid(authenticationContext)) {
                    var result = sendOtp(authenticationContext, userid, gsmnumber);
                    SessionService.set(context.getAuthenticationSession(), authenticationContext);
                    if (result == null || result.getCode() != OTP_SUCCESS_CODE) {
                        context.getEvent().user(userModel).error("invalid_user_credentials");
                        Response challengeResponse = this.challenge(context, "OTP gönderim işleminiz başarısız oldu, lütfen tekrar deneyiniz!", "totp");
                        context.failureChallenge(AuthenticationFlowError.INVALID_CREDENTIALS, challengeResponse);
                        return;
                    }
                }
                SessionService.set(context.getAuthenticationSession(), authenticationContext);
                context.getEvent().user(userModel).error("invalid_user_credentials");
                Response challengeResponse = this.challenge(context, "invalidTotpMessage", "totp");
                context.failureChallenge(AuthenticationFlowError.INVALID_CREDENTIALS, challengeResponse);
            } else {
                context.success();
            }
        }
    }

    public boolean requiresUser() {
        return true;
    }

    protected String disabledByBruteForceError() {
        return "invalidTotpMessage";
    }

    protected String disabledByBruteForceFieldError() {
        return "totp";
    }

    protected Response createLoginForm(LoginFormsProvider form) {
        return form.createLoginTotp();
    }

    public boolean configuredFor(KeycloakSession session, RealmModel realm, UserModel user) {
        return true;
        //return user.credentialManager().isConfiguredFor(this.getCredentialProvider(session).getType());
    }

    public void setRequiredActions(KeycloakSession session, RealmModel realm, UserModel user) {
        AuthenticationSessionModel authenticationSession = session.getContext().getAuthenticationSession();
        if (!authenticationSession.getRequiredActions().contains(RequiredAction.CONFIGURE_TOTP.name())) {
            authenticationSession.addRequiredAction(RequiredAction.CONFIGURE_TOTP);
        }

    }

    public List<RequiredActionFactory> getRequiredActions(KeycloakSession session) {
        return Collections.singletonList((UpdateTotp) session.getKeycloakSessionFactory().getProviderFactory(RequiredActionProvider.class, RequiredAction.CONFIGURE_TOTP.name()));
    }

    public void close() {
    }

    public OTPCredentialProvider getCredentialProvider(KeycloakSession session) {
        return (OTPCredentialProvider) session.getProvider(CredentialProvider.class, "keycloak-otp");
    }

    private SendOTPResponse sendOtp(AuthenticationContext authenticationContext, String userid, String gsmnumber) {
        if (authenticationContext.getOtpLimit() >= OTP_LIMIT) {
            throw new RuntimeException("SPI JUGA - OTP Form - Exceed OTP LIMIT");
        }

        var respose = this.otpService.sendOTP(userid, gsmnumber);
        int trial = 0;
        while ((respose == null || respose.getCode() != OTP_SUCCESS_CODE) && trial < 3) {
            respose = this.otpService.sendOTP(userid, gsmnumber);
            trial++;
        }

        authenticationContext.setOtpTime(new Date());
        authenticationContext.setOtpLimit(authenticationContext.getOtpLimit() + 1);

        return respose;
    }

    private boolean isOTPTimeValid(AuthenticationContext authenticationContext) {
        Date now = new Date();
        long diff = now.getTime() - authenticationContext.getOtpTime().getTime();
//        System.out.println("JUGA LOG - " + diff);
//        System.out.println("JUGA LOG - " + OTP_VALIDATION_TIME);
        return diff <= OTP_VALIDATION_TIME;
    }

    private boolean isOTPResendValid(AuthenticationContext authenticationContext) {
        try {
            Date now = new Date();
            long diff = now.getTime() - authenticationContext.getOtpTime().getTime();
            return diff > 2500;
        } catch (Exception e) {
            return true;
        }
    }

    private void defineParameters(AuthenticationFlowContext context) {
        try {
            // Configuration init
            final Map<String, String> config = context.getAuthenticatorConfig().getConfig();

            APPLICATION_NAME = config.get("APPLICATION_NAME");
            APPLICATION_TOKEN = config.get("APPLICATION_TOKEN");

            OTP_URL = config.get("OTP_URL");
            OTP_SEND_PATH = config.get("OTP_SEND_PATH");
            OTP_VERIFY_PATH = config.get("OTP_VERIFY_PATH");
            try {
                OTP_LIMIT = Integer.parseInt(config.get("OTP_LIMIT"));
            } catch (Exception e) {
            }
            try {
                OTP_SUCCESS_CODE = Integer.parseInt(config.get("OTP_SUCCESS_CODE"));
            } catch (Exception e) {
            }
            try {
                OTP_VALIDATION_TIME = Integer.parseInt(config.get("OTP_VALIDATION_TIME")) * 1000; //ms
            } catch (Exception e) {
            }
            OTP_EXCLUDE_USERS = config.get("OTP_EXCLUDE_USERS");
            SMS_TYPE_OTP = config.get("OTP_METHOD");
            SMS_TYPE_OTP = SMS_TYPE_OTP == null ? "1" : SMS_TYPE_OTP;
            DB_HOST = config.get("DB_HOST");
            DB_PORT = config.get("DB_PORT");
            DB_NAME = config.get("DB_NAME");
            DB_USER = config.get("DB_USER");
            DB_PASS = config.get("DB_PASS");
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("SPI JUGA - OTP Form - Config Properties Error");
        }
    }
}
