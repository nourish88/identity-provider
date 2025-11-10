package keycloak.social.edevlet;

import com.fasterxml.jackson.databind.JsonNode;
import org.jboss.logging.Logger;
import org.keycloak.broker.oidc.AbstractOAuth2IdentityProvider;
import org.keycloak.broker.oidc.OAuth2IdentityProviderConfig;
import org.keycloak.broker.oidc.mappers.AbstractJsonUserAttributeMapper;
import org.keycloak.broker.provider.BrokeredIdentityContext;
import org.keycloak.broker.provider.IdentityBrokerException;
import org.keycloak.broker.provider.util.SimpleHttp;
import org.keycloak.broker.social.SocialIdentityProvider;
import org.keycloak.events.EventBuilder;
import org.keycloak.models.*;

import java.io.IOException;
import java.util.Iterator;

import org.keycloak.models.KeycloakSession;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpRequest.BodyPublishers;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Map;
import java.util.HashMap;
import java.nio.charset.StandardCharsets;
import java.net.URLEncoder;
import java.util.stream.Collectors;

public class EDevletIdentityProvider extends AbstractOAuth2IdentityProvider<OAuth2IdentityProviderConfig> implements SocialIdentityProvider<OAuth2IdentityProviderConfig> {

    public static final String DEFAULT_SCOPE = "Kimlik-Dogrula ";
    public static String PROFILE_URL = "";

    public EDevletIdentityProvider(KeycloakSession session, OAuth2IdentityProviderConfig config, final IdentityProviderModel model) {
        super(session, config);
        String AUTH_URL = model.getConfig().get("AUTH_URL");
        String TOKEN_URL = model.getConfig().get("TOKEN_URL");
        PROFILE_URL = model.getConfig().get("PROFILE_URL");
        config.setAuthorizationUrl(AUTH_URL);
        config.setTokenUrl(TOKEN_URL);
        // config.setUserInfoUrl(PROFILE_URL);
        // email scope is mandatory in order to resolve the username using the email address
        // if (!config.getDefaultScope().contains(EMAIL_SCOPE)) {
        // 	config.setDefaultScope(config.getDefaultScope() + " " + EMAIL_SCOPE);
        // }
    }

    @Override
    protected boolean supportsExternalExchange() {
        return true;
    }

    @Override
    protected String getProfileEndpointForValidation(EventBuilder event) {
        return "";
        // return PROFILE_URL;
    }

    @Override
    protected BrokeredIdentityContext extractIdentityFromProfile(EventBuilder event, JsonNode profile) {

        BrokeredIdentityContext user = new BrokeredIdentityContext(getJsonProperty(profile, "id"), getConfig());

        user.setFirstName(getFirstMultiLocaleString(profile, "firstName"));
        user.setLastName(getFirstMultiLocaleString(profile, "lastName"));

        user.setIdp(this);

        AbstractJsonUserAttributeMapper.storeUserProfileForMapper(user, profile, getConfig().getAlias());

        return user;
    }


    @Override
    protected BrokeredIdentityContext doGetFederatedIdentity(String accessToken) {
        String ad = "";
        String soyad = "";
        String kimliNo = "";
        try {
            Map<String, String> parameters = new HashMap<>();
            parameters.put("clientId", this.getConfig().getClientId());
            parameters.put("accessToken", accessToken);
            parameters.put("resourceId", "1");
            parameters.put("kapsam", "Ad-Soyad");
            String form = parameters.keySet().stream()
                    .map(key -> key + "=" + URLEncoder.encode(parameters.get(key), StandardCharsets.UTF_8))
                    .collect(Collectors.joining("&"));
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder().uri(URI.create(PROFILE_URL))
                    .headers("Content-Type", "application/x-www-form-urlencoded")
                    .POST(BodyPublishers.ofString(form)).build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            // Process Response
            JsonNode root = new ObjectMapper().readTree(response.body());
            System.out.println(root.toPrettyString());
            JsonNode kullanici = root.get("kullaniciBilgileri");
            ad = kullanici.get("ad").asText();
            soyad = kullanici.get("soyad").asText();
            kimliNo = kullanici.get("kimlikNo").asText();
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (InterruptedException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

//        String cepTelefon = "";
//        String eposta = "";

        // try {

        // 	Map<String, String> parameters = new HashMap<>();
        // 	parameters.put("clientId",this.getConfig().getClientId());
        // 	parameters.put("accessToken", accessToken);
        // 	parameters.put("resourceId", "1");
        // 	// parameters.put("kapsam", "Iletisim-Bilgileri");
        // 	String form = parameters.keySet().stream()
        // 			.map(key -> key + "=" + URLEncoder.encode(parameters.get(key), StandardCharsets.UTF_8))
        // 			.collect(Collectors.joining("&"));
        // 	HttpClient client = HttpClient.newHttpClient();
        // 	HttpRequest request = HttpRequest.newBuilder().uri(URI.create(PROFILE_URL))
        // 			.headers("Content-Type", "application/x-www-form-urlencoded")
        // 			.POST(BodyPublishers.ofString(form)).build();
        // 	HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        //     // Process Response
        //     JsonNode root = new ObjectMapper().readTree(response.body());
        // 	System.out.println(root.toPrettyString());
        //     JsonNode kullanici = root.get("kullaniciBilgileri");

        // 	// JsonNode tel= kullanici.get("cepTelefon");
        // 	// JsonNode email= kullanici.get("eposta");
        // 	// if(tel!=null){
        // 	// 	cepTelefon=tel.asText();
        // 	// }
        // 	// if(email!=null){
        // 	// 	eposta=email.asText();
        // 	// }


        //     // user.setSingleAttribute("tc-kimlik-no", kullanici.get("kimlikNo").asText());
        //     // user.setSingleAttribute("ad-soyad", kullanici.get("ad").asText() + " " + kullanici.get("soyad").asText());
        // } catch (IOException e) {
        //     // TODO Auto-generated catch block
        //     e.printStackTrace();
        // } catch (InterruptedException e) {
        //     // TODO Auto-generated catch block
        //     e.printStackTrace();
        // }


        // System.out.println(accessToken);
        BrokeredIdentityContext broker = new BrokeredIdentityContext(kimliNo, getConfig());
        broker.setFirstName(ad);
        broker.setLastName(soyad);
        broker.setUsername(kimliNo);
        // broker.setEmail(eposta);
        // broker.	setUserAttribute("telefon",cepTelefon);
        return broker;
    }

    @Override
    protected String getDefaultScopes() {
        return DEFAULT_SCOPE;
    }

    private JsonNode doHttpGet(String url, String bearerToken) throws IOException {
        JsonNode response = SimpleHttp.doGet(url, session).header("Authorization", "Bearer " + bearerToken).asJson();

        if (response.hasNonNull("serviceErrorCode")) {
            throw new IdentityBrokerException("Could not obtain response from [" + url + "]. Response from server: " + response);
        }

        return response;
    }

    private String getFirstMultiLocaleString(JsonNode node, String name) {
        JsonNode claim = node.get(name);

        if (claim != null) {
            JsonNode localized = claim.get("localized");

            if (localized != null) {
                Iterator<JsonNode> iterator = localized.iterator();

                if (iterator.hasNext()) {
                    return iterator.next().asText();
                }
            }
        }

        return null;
    }
}