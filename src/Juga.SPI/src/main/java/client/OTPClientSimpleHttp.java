package client;

import jakarta.ws.rs.WebApplicationException;
import lombok.SneakyThrows;
import model.SendOTPRequest;
import model.SendOTPResponse;
import model.VerifyOTPRequest;
import model.VerifyOTPResponse;
import org.keycloak.broker.provider.util.SimpleHttp;
import org.keycloak.models.KeycloakSession;

public class OTPClientSimpleHttp implements IOTPClient {
    private final KeycloakSession session;
    private final String baseUrl;
    private final String verifyPath;
    private final String sendPath;

    public OTPClientSimpleHttp(KeycloakSession session, String baseUrl, String sendPath, String verifyPath) {
        this.baseUrl = baseUrl;
        this.sendPath = sendPath;
        this.verifyPath = verifyPath;
        this.session = session;
    }

    @Override
    @SneakyThrows
    public SendOTPResponse sendOTP(SendOTPRequest request) {
        String url = String.format("%s%s", baseUrl, sendPath);
        try (SimpleHttp.Response response = SimpleHttp.doPost(url, session).connectionRequestTimeoutMillis(5000).connectTimeoutMillis(5000).socketTimeOutMillis(5000).json(request).asResponse()) {
            if (response.getStatus() == 404) {
                throw new WebApplicationException(response.getStatus());
            }
            return response.asJson(SendOTPResponse.class);
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }

    }

    @Override
    @SneakyThrows
    public VerifyOTPResponse verifyOTP(VerifyOTPRequest request) {
        String url = String.format("%s%s", baseUrl, verifyPath);
        try (SimpleHttp.Response response = SimpleHttp.doPost(url, session).connectionRequestTimeoutMillis(5000).connectTimeoutMillis(5000).socketTimeOutMillis(5000).json(request).asResponse()) {
            if (response.getStatus() == 404) {
                throw new WebApplicationException(response.getStatus());
            }
            return response.asJson(VerifyOTPResponse.class);
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }
}
