package client;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import model.SendOTPRequest;
import model.SendOTPResponse;
import model.VerifyOTPRequest;
import model.VerifyOTPResponse;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface IOTPClient {
    @POST
    SendOTPResponse sendOTP(SendOTPRequest request);

    @POST
    VerifyOTPResponse verifyOTP(VerifyOTPRequest request);
}
