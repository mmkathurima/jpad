package io.jpad;

import tools.jackson.databind.json.JsonMapper;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

public class WebsiteUploader {
    private static final String UPLOAD_URL = "http://jpad.io/upload";
    private static final String PASSWORD_CHECK_URL = "http://jpad.io/login-check";

    static boolean validLogin(String username, char[] password) throws IOException {
        Map<String, Object> m = new HashMap<>();
        m.put("username", username);
        m.put("password", password);
        String r = post("http://jpad.io/login-check", m);
        try {
            return (Integer.parseInt(r) == 1);
        } catch (NumberFormatException e) {

            return false;
        }
    }

    static UploadResult post(String username, String password, Snip snip) throws IOException {
        Map<String, Object> m = snip.toMap();
        m.put("username", username);
        m.put("password", password);
        String json = post("http://jpad.io/upload", m);
        JsonMapper jsonMapper = new JsonMapper();
        System.out.println(json);
        return jsonMapper.readValue(json, UploadResult.class);
    }

    private static String post(String websiteUrl, Map<String, Object> params) throws IOException {
        URL url = new URL(websiteUrl);
        StringBuilder postData = new StringBuilder();
        for (Map.Entry<String, Object> param : params.entrySet()) {
            if (postData.length() != 0) postData.append('&');
            postData.append(URLEncoder.encode(param.getKey(), StandardCharsets.UTF_8));
            postData.append('=');
            Object o = param.getValue();
            if (o instanceof char[]) {
                o = new String((char[]) o);
            }
            postData.append(URLEncoder.encode(String.valueOf(o), StandardCharsets.UTF_8));
        }
        byte[] postDataBytes = postData.toString().getBytes(StandardCharsets.UTF_8);

        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
        conn.setRequestProperty("Content-Length", String.valueOf(postDataBytes.length));
        conn.setDoOutput(true);
        try (BufferedOutputStream bos = new BufferedOutputStream(conn.getOutputStream())) {
            bos.write(postDataBytes);
            bos.flush();
        }

        try (InputStream stream = conn.getInputStream();
             InputStreamReader isr = new InputStreamReader(stream, StandardCharsets.UTF_8);
             BufferedReader br = new BufferedReader(isr)) {
            return br.lines().collect(Collectors.joining());
        }
    }
}


/* Location:              C:\Users\Admin\Downloads\jpad\jpad.jar!\io\jpad\WebsiteUploader.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */