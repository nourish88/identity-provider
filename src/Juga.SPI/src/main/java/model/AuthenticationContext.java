package model;

import lombok.*;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Getter
@Setter
public class AuthenticationContext {
    private String projectCodes;
    private String state;
    private int otpLimit;
    private Date otpTime;

}
