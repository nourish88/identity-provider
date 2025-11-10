package util;


import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

public class HttpUtil {
    private static HttpUtil INSTANCE;

    public static HttpUtil getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new HttpUtil();
        }
        return INSTANCE;
    }

    public HttpResponse<String> get(URI url) throws IOException {
        return get(url, null);
    }

    public HttpResponse<String> get(URI url, Map<String, String> headers) throws IOException {
        return fetch("GET", url, null, headers);
    }

    public HttpResponse<String> post(URI url, String body) throws IOException {
        return post(url, body, null);
    }

    public HttpResponse<String> postJson(URI url, Object obj) throws IOException {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

        String jsonStr = objectMapper.writeValueAsString(obj);
        Map<String, String> headers = Map.of("Content-Type", "application/json;charset=UTF-8");
        return post(url, jsonStr, headers);
    }

    public HttpResponse<String> postForm(URI url, Map<String, String> params) throws IOException {

        return postForm(url, params, null);
    }

    public HttpResponse<String> postForm(URI url, Map<String, String> params, Map<String, String> headers) throws IOException {
        if (headers == null) {
            headers = new HashMap<>();
        }
        headers.put("Content-Type", "application/x-www-form-urlencoded");
        String body = params.keySet().stream()
                .map(key -> URLEncoder.encode(key, StandardCharsets.UTF_8) + "=" + URLEncoder.encode(params.get(key), StandardCharsets.UTF_8))
                .collect(Collectors.joining("&"));
        return post(url, body, headers);
    }


    public HttpResponse<String> post(URI url, String body, Map<String, String> headers) throws IOException {
        return fetch("POST", url, body, headers);
    }

    public HttpResponse<String> fetch(String method, URI url, String body, Map<String, String> headers) throws IOException {
        String[] headersArr = null;
        if (headers != null) {
            headersArr = headers
                    .entrySet()
                    .stream()
                    .map(e -> e.getKey() + "," + e.getValue())
                    .collect(Collectors.joining(","))
                    .split(",");
        }
        HttpRequest request = HttpRequest.newBuilder()
                .uri(url)
                .headers(headersArr)
                .timeout(Duration.ofSeconds(10))
                .method(method, HttpRequest.BodyPublishers.ofString(body))
                .build();
        HttpResponse<String> response = null;
        try {
            HttpClient.Builder builder = HttpClient.newBuilder();
            response = builder.build().send(request, HttpResponse.BodyHandlers.ofString());
        } catch (InterruptedException e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
        return response;

    }
}
