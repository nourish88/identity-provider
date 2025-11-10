package service;

import client.OTPClientSimpleHttp;
import model.SendOTPRequest;
import model.SendOTPResponse;
import model.VerifyOTPRequest;
import model.VerifyOTPResponse;
import org.keycloak.models.KeycloakSession;

public class OTPService {
    private OTPClientSimpleHttp client;
    private String appname;
    private String token;

    public OTPService(KeycloakSession session,
                      String baseURL,
                      String sendPath,
                      String verifyPath,
                      String appname,
                      String token) {
        this(new OTPClientSimpleHttp(session, baseURL, sendPath, verifyPath), appname, token);
    }

    private OTPService(OTPClientSimpleHttp client, String appname, String token) {
        this.client = client;
        this.appname = appname;
        this.token = token;
    }

    public SendOTPResponse sendOTP(String userid, String gsmnumber) {
        try {
            SendOTPRequest request = SendOTPRequest.builder()
                    .appname(appname)
                    .token(token)
                    .gsm_number(gsmnumber)
                    .userid(userid)
                    .build();
            return client.sendOTP(request);
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }

    public VerifyOTPResponse verifyOTP(String code, String userid) {
        try {
            VerifyOTPRequest request = VerifyOTPRequest.builder()
                    .appname(appname)
                    .token(token)
                    .userid(userid).code(code)
                    .build();
            return client.verifyOTP(request);
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }
}
