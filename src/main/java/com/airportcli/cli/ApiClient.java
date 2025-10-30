package com.airportcli.cli;

import com.airportcli.cli.models.*;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;
import java.lang.reflect.Type;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;

/**
 * Handles communication with the Spring Boot API via HTTP GET requests.
 */
public class ApiClient {
    private static final String BASE_URL = "http://localhost:8080/api/";
    private final Gson gson = new Gson();

    // Generic method to send a GET request and parse the response
    private <T> List<T> getListFromApi(String endpoint, Type typeOfT) {
        try {
            URL url = new URL(BASE_URL + endpoint);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Accept", "application/json");

            if (connection.getResponseCode() != 200) {
                throw new IOException("Failed: HTTP error code : " + connection.getResponseCode());
            }

            try (BufferedReader br = new BufferedReader(new InputStreamReader(connection.getInputStream()))) {
                return gson.fromJson(br, typeOfT);
            } finally {
                connection.disconnect();
            }

        } catch (IOException e) {
            System.err.println("Error fetching data from " + endpoint + ": " + e.getMessage());
            return List.of(); // Return empty list on failure
        }
    }

    public List<City> getCities() {
        Type type = new TypeToken<List<City>>() {}.getType();
        return getListFromApi("cities", type);
    }

    public List<Airport> getAirports() {
        Type type = new TypeToken<List<Airport>>() {}.getType();
        return getListFromApi("airports", type);
    }

    public List<Passenger> getPassengers() {
        Type type = new TypeToken<List<Passenger>>() {}.getType();
        return getListFromApi("passengers", type);
    }

    public List<Aircraft> getAircrafts() {
        Type type = new TypeToken<List<Aircraft>>() {}.getType();
        return getListFromApi("aircrafts", type);
    }
}
