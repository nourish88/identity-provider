package mapper;

import org.keycloak.models.*;
import org.keycloak.protocol.oidc.OIDCLoginProtocol;
import org.keycloak.protocol.oidc.mappers.*;
import org.keycloak.provider.ProviderConfigProperty;
import org.keycloak.representations.AccessToken;
import org.keycloak.provider.ProviderConfigurationBuilder;

import java.sql.*;
import java.util.*;

// import com.microsoft.sqlserver.jdbc.SQLServerDriver;

public class CustomOIDCProtocolMapper extends AbstractOIDCProtocolMapper
        implements OIDCAccessTokenMapper, OIDCIDTokenMapper, UserInfoTokenMapper {

    public static final String PROVIDER_ID = "oidc-customprotocolmapper";

    private static final List<ProviderConfigProperty> configProperties;
    public static final String MAPPER_TYPE = "mappertype";
    public static final String DB_HOST_KEY = "db:host";
    public static final String DB_DATABASE_KEY = "db:database";
    public static final String DB_USERNAME_KEY = "db:username";
    public static final String DB_PASSWORD_KEY = "db:password";
    public static final String DB_PORT_KEY = "db:port";

    public static final String DB_PROJECT_ID_KEY = "db:projectid";

    /**
     * Maybe you want to have config fields for your Mapper
     */

    static {
        configProperties = ProviderConfigurationBuilder.create()
                // AttributeType
                // Not Implemented Yet :)
                .property().name(MAPPER_TYPE)
                .type(ProviderConfigProperty.LIST_TYPE)
                .label("Mapping Type")
                .helpText("Attribute type to add JWT Token")
                .defaultValue("Profile")
                .options("Roles", "Projects", "User Code", "Identity Number", "User Details")
                .add()
                // Connection Host
                .property().name(DB_HOST_KEY)
                .type(ProviderConfigProperty.STRING_TYPE)
                .label("Database Host")
                .defaultValue("localhost")
                .helpText("Host of the connection")
                .add()

                // Connection Database
                .property().name(DB_DATABASE_KEY)
                .type(ProviderConfigProperty.STRING_TYPE)
                .label("Database Name")
                .defaultValue("")
                .add()

                // DB Username
                .property().name(DB_USERNAME_KEY)
                .type(ProviderConfigProperty.STRING_TYPE)
                .label("Database Username")
                .add()

                // DB Password
                .property().name(DB_PASSWORD_KEY)
                .type(ProviderConfigProperty.PASSWORD)
                .label("Database Password")
                .add()

                // DB Port
                .property().name(DB_PORT_KEY)
                .type(ProviderConfigProperty.STRING_TYPE)
                .label("Database Port")
                .defaultValue("1433")
                .add()

                .property().name(DB_PROJECT_ID_KEY)
                .type(ProviderConfigProperty.STRING_TYPE)
                .label("Project Codes(separate with comma ',')")
                .helpText("Project Codes for filtering")
                .defaultValue("")
                .add()
                .build();
    }

    @Override
    public List<ProviderConfigProperty> getConfigProperties() {
        return configProperties;
    }

    @Override
    public String getDisplayCategory() {
        return "Token Mapper";
    }

    @Override
    public String getDisplayType() {
        return "Juga Claim Mapper";
    }

    @Override
    public String getId() {
        return PROVIDER_ID;
    }

    @Override
    public String getHelpText() {
        return "This custom mapper provides custom role claims for JWT token.";
    }

    public AccessToken transformAccessToken(final AccessToken token, final ProtocolMapperModel mappingModel,
                                            final KeycloakSession keycloakSession, final UserSessionModel userSession,
                                            final ClientSessionContext clientSessionCtx) {

        try {
            String projectCodes = "*";
            try {
                projectCodes = mappingModel.getConfig().get(DB_PROJECT_ID_KEY);
                if (projectCodes == null) {
                    projectCodes = "*";
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            String url = "jdbc:sqlserver://" + mappingModel.getConfig().get(DB_HOST_KEY) + ":" + mappingModel.getConfig().get(DB_PORT_KEY) + ";databaseName=" + mappingModel.getConfig().get(DB_DATABASE_KEY);
            Properties info = new java.util.Properties();

            if (mappingModel.getConfig().get(DB_USERNAME_KEY) != null) {
                info.put("user", mappingModel.getConfig().get(DB_USERNAME_KEY));
            }
            if (mappingModel.getConfig().get(DB_PASSWORD_KEY) != null) {
                info.put("password", mappingModel.getConfig().get(DB_PASSWORD_KEY));
            }
            //info.put("encrypt", true);
            info.put("trustServerCertificate", "true");
            info.put("loginTimeout", "1");
            info.put("queryTimeout", "1");
            info.put("cancelQueryTimeout", "1");
            info.put("socketTimeout", "2500");
            info.put("lockTimeout", "2500");

            String userid = userSession.getLoginUsername();
            if (mappingModel.getConfig().get(MAPPER_TYPE).equals("Roles")) {
                List<String> roleArray = new ArrayList<>();
                String query = "SELECT distinct YTK.LNKGENEL+YTK.LNKOZL AS LINK FROM BTS.dbo.KLNYTKPRJ KYP INNER JOIN BTS.dbo.PRJTML PT ON KYP.PRJKOD=PT.PRJKOD  INNER JOIN BTS.dbo.KLNYTKTML YTK  ON YTK.KLNADI=KYP.KLNADI INNER JOIN AS400.dbo.PRSKMLTML PRS  ON PRS.TCKMLNMR=YTK.KLNTC   WHERE PRS.PBIK = '" + userid + "'";
                if (projectCodes != null && !projectCodes.equals("*") && projectCodes.length() > 0) {
                    query = "SELECT distinct YTK.LNKGENEL+YTK.LNKOZL AS LINK FROM BTS.dbo.KLNYTKPRJ KYP INNER JOIN BTS.dbo.PRJTML PT ON KYP.PRJKOD=PT.PRJKOD  INNER JOIN BTS.dbo.KLNYTKTML YTK  ON YTK.KLNADI=KYP.KLNADI INNER JOIN AS400.dbo.PRSKMLTML PRS  ON PRS.TCKMLNMR=YTK.KLNTC   WHERE PRS.PBIK = '" + userid + "' AND KYP.PRJKOD IN (" + projectCodes + ")";
                }
                try (Connection conn = DriverManager.getConnection(url, info)) {
                    Statement stmt = conn.createStatement();
                    ResultSet rs = stmt.executeQuery(query);
                    while (rs.next()) {
                        String role = rs.getString("LINK");
                        String[] roleIds = role.split(";|\\,");
                        Collections.addAll(roleArray, roleIds);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }

                token.getOtherClaims().put("user_roles", roleArray.toArray());
            }
			
			 if (mappingModel.getConfig().get(MAPPER_TYPE).equals("User Details")) {
    String userDetail = "";
    String query = "SELECT  [IdentityNumber]"
            + "      ,[UserId]"
            + "      ,[Soyad]"
            + "      ,[Ad]"
            + "      ,[Duty]"
            + "      ,[InstutionalUserName]"
            + "      ,[UnitName]"
            + "      ,[UnitCode]"
            + "      ,[InstutionalUnitCode]"
            + "      ,[InstutionalUnitName]"
            + "      ,[Rank]"
            + "      ,[CityCode]"
            + "      ,[ProvinceCode]"
            + "      ,[City]"
            + "      ,[Province]"
            + "  FROM [AS400].[dbo].[UserDetailsView]"
            + "  WHERE UserId = '" + userid + "'";
            
    try (Connection conn = DriverManager.getConnection(url, info)) {
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(query);
        if (rs.next()) {
            StringBuilder jsonBuilder = new StringBuilder();
            jsonBuilder.append("{");
            jsonBuilder.append("\"IdentityNumber\":\"").append(rs.getString("IdentityNumber")).append("\",");
            jsonBuilder.append("\"UserId\":\"").append(rs.getString("UserId")).append("\",");
            jsonBuilder.append("\"Surname\":\"").append(rs.getString("Soyad")).append("\",");
            jsonBuilder.append("\"Name\":\"").append(rs.getString("Ad")).append("\",");
            jsonBuilder.append("\"Duty\":\"").append(rs.getString("Duty")).append("\",");
            jsonBuilder.append("\"InstutionalUserName\":\"").append(rs.getString("InstutionalUserName")).append("\",");
            jsonBuilder.append("\"UnitName\":\"").append(rs.getString("UnitName")).append("\",");
            jsonBuilder.append("\"UnitCode\":\"").append(rs.getString("UnitCode")).append("\",");
            jsonBuilder.append("\"InstutionalUnitCode\":\"").append(rs.getString("InstutionalUnitCode")).append("\",");
            jsonBuilder.append("\"InstutionalUnitName\":\"").append(rs.getString("InstutionalUnitName")).append("\",");
            jsonBuilder.append("\"Rank\":\"").append(rs.getString("Rank")).append("\",");
            jsonBuilder.append("\"CityCode\":\"").append(rs.getString("CityCode")).append("\",");
            jsonBuilder.append("\"ProvinceCode\":\"").append(rs.getString("ProvinceCode")).append("\",");
            jsonBuilder.append("\"City\":\"").append(rs.getString("City")).append("\",");
            jsonBuilder.append("\"Province\":\"").append(rs.getString("Province")).append("\"");
            jsonBuilder.append("}");
            userDetail = jsonBuilder.toString();
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
    token.getOtherClaims().put("user_details", userDetail);
}
            if (mappingModel.getConfig().get(MAPPER_TYPE).equals("Projects")) {
                List<String> projects = new ArrayList<>();
                String query = "SELECT PT.PRJKOD as PRJKOD FROM BTS.dbo.KLNYTKPRJ KYP INNER JOIN BTS.dbo.PRJTML PT ON KYP.PRJKOD=PT.PRJKOD  INNER JOIN BTS.dbo.KLNYTKTML YTK  ON YTK.KLNADI=KYP.KLNADI INNER JOIN AS400.dbo.PRSKMLTML PRS  ON PRS.TCKMLNMR=YTK.KLNTC WHERE PRS.PBIK = '" + userid + "'";
                if (projectCodes != null && !projectCodes.equals("*") && projectCodes.length() > 0) {
                    query = "SELECT PT.PRJKOD as PRJKOD FROM BTS.dbo.KLNYTKPRJ KYP INNER JOIN BTS.dbo.PRJTML PT ON KYP.PRJKOD=PT.PRJKOD  INNER JOIN BTS.dbo.KLNYTKTML YTK  ON YTK.KLNADI=KYP.KLNADI INNER JOIN AS400.dbo.PRSKMLTML PRS  ON PRS.TCKMLNMR=YTK.KLNTC WHERE PRS.PBIK = '" + userid + "' AND PT.PRJKOD IN (" + projectCodes + ")";
                }
                try (Connection conn2 = DriverManager.getConnection(url, info)) {
                    Statement stmt = conn2.createStatement();
                    ResultSet rs2 = stmt.executeQuery(query);
                    while (rs2.next()) {
                        projects.add(rs2.getString("PRJKOD"));
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                token.getOtherClaims().put("user_projects", projects.toArray());
            }
            if (mappingModel.getConfig().get(MAPPER_TYPE).equals("User Code")) {
                token.getOtherClaims().put("user_code", "UserCode");
            }
            if (mappingModel.getConfig().get(MAPPER_TYPE).equals("Identity Number")) {
                String prop = "";
                try (Connection conn3 = DriverManager.getConnection(url, info)) {
                    Statement stmt3 = conn3.createStatement();
                    ResultSet rs3 = stmt3.executeQuery("SELECT TCKMLNMR FROM dbo.PRSKMLTML where PBIK= '" + userid + "'");

                    while (rs3.next()) {
                        prop = rs3.getString("TCKMLNMR");
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                token.getOtherClaims().put("identity_number", prop);

            }
        } catch (
                ClassNotFoundException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

        setClaim(token, mappingModel, userSession, keycloakSession, clientSessionCtx);
        return token;
    }

    public static ProtocolMapperModel create(final String name, final boolean accessToken, final boolean idToken,
                                             final boolean userInfo) {
        final ProtocolMapperModel mapper = new ProtocolMapperModel();
        mapper.setName(name);
        mapper.setProtocolMapper(PROVIDER_ID);
        mapper.setProtocol(OIDCLoginProtocol.LOGIN_PROTOCOL);
        final Map<String, String> config = new HashMap<String, String>();
        config.put(OIDCAttributeMapperHelper.INCLUDE_IN_ACCESS_TOKEN, "true");
        config.put(OIDCAttributeMapperHelper.INCLUDE_IN_ID_TOKEN, "true");
        mapper.setConfig(config);
        return mapper;
    }

}
