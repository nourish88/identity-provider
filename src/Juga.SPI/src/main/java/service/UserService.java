package service;

import org.keycloak.provider.ProviderConfigProperty;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserService {
    String url = "";
    java.util.Properties info = new java.util.Properties();

    public UserService(String dbHost, String dbPort, String dbName,
                       String dbUser, String dbPass) throws ClassNotFoundException {
        Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        this.url = "jdbc:sqlserver://" + dbHost + ":" + dbPort + ";databaseName=" + dbName;
        info = new java.util.Properties();

        if (dbUser != null) {
            info.put("user", dbUser);
        }
        if (dbPass != null) {
            info.put("password", dbPass);
        }
        //info.put("encrypt", true);
        info.put("trustServerCertificate", "true");
        info.put("loginTimeout", "1");
        info.put("queryTimeout", "1");
        info.put("cancelQueryTimeout", "1");
        info.put("socketTimeout", "2500");
        info.put("lockTimeout", "2500");
    }

    public List<String> getProjects(String projectCodes, String userid) {
        List<String> projectArray = new ArrayList<>();
        String query = "SELECT PT.PRJKOD as PRJKOD FROM BTS.dbo.KLNYTKPRJ KYP INNER JOIN BTS.dbo.PRJTML PT ON KYP.PRJKOD=PT.PRJKOD  INNER JOIN BTS.dbo.KLNYTKTML YTK  ON YTK.KLNADI=KYP.KLNADI INNER JOIN AS400.dbo.PRSKMLTML PRS  ON PRS.TCKMLNMR=YTK.KLNTC WHERE PRS.PBIK = '" + userid + "'";
        if (projectCodes != null && !projectCodes.equals("*") && projectCodes.length() > 0) {
            query = "SELECT PT.PRJKOD as PRJKOD FROM BTS.dbo.KLNYTKPRJ KYP INNER JOIN BTS.dbo.PRJTML PT ON KYP.PRJKOD=PT.PRJKOD  INNER JOIN BTS.dbo.KLNYTKTML YTK  ON YTK.KLNADI=KYP.KLNADI INNER JOIN AS400.dbo.PRSKMLTML PRS  ON PRS.TCKMLNMR=YTK.KLNTC WHERE PRS.PBIK = '" + userid + "' AND PT.PRJKOD IN (" + projectCodes + ")";
        }
        try (Connection conn2 = DriverManager.getConnection(url, info)) {
            Statement stmt2 = conn2.createStatement();
            ResultSet rs2 = stmt2.executeQuery(query);
            while (rs2.next()) {
                String projectCode = rs2.getString("PRJKOD");
                projectArray.add(projectCode);
            }
            return projectArray;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public String getProperty(String property, String userid) {
        try (Connection conn = DriverManager.getConnection(url, info)) {
            String prop = "";
            Statement stmt3 = conn.createStatement();
            ResultSet rs3 = stmt3.executeQuery("SELECT " + property + "  FROM dbo.PRSKMLTML where PBIK= '" + userid + "'");

            while (rs3.next()) {
                prop = rs3.getString(property);
            }
            return prop;
//            token.getOtherClaims().put("identity_number", identityNumber);

        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
