package com.example.brownmilk.data;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

/** Внешнее API Open-Meteo (без ключа). Вызывать только из фонового потока. */
public final class WeatherApi {
    private static final String URL_MOSCOW =
            "https://api.open-meteo.com/v1/forecast?latitude=55.75&longitude=37.62&current=temperature_2m";

    private WeatherApi() {}

    public static Double temperature() {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(URL_MOSCOW).openConnection();
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);
            BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            StringBuilder body = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) body.append(line);
            reader.close();
            return new JSONObject(body.toString()).getJSONObject("current").getDouble("temperature_2m");
        } catch (Exception e) {
            return null;
        } finally {
            if (connection != null) connection.disconnect();
        }
    }
}
