package com.airportcli.cli;

import com.airportcli.cli.models.Aircraft;
import com.airportcli.cli.models.Airport;
import com.airportcli.cli.models.City;
import com.airportcli.cli.models.Passenger;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

public class ApiService {
    private final String base;
    private final HttpClient client;
    private final ObjectMapper mapper = new ObjectMapper();

    public ApiService(String base) {
        this.base = base;
        this.client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    }

    public List<City> getCities() throws Exception {
        String body = get("/api/cities");
        return mapper.readValue(body, new TypeReference<List<City>>(){});
    }

    public List<Airport> getAirports() throws Exception {
        String body = get("/api/airports");
        return mapper.readValue(body, new TypeReference<List<Airport>>(){});
    }

    public List<Passenger> getPassengers() throws Exception {
        String body = get("/api/passengers");
        return mapper.readValue(body, new TypeReference<List<Passenger>>(){});
    }

    public List<Aircraft> getAircrafts() throws Exception {
        String body = get("/api/aircrafts");
        return mapper.readValue(body, new TypeReference<List<Aircraft>>(){});
    }

    private String get(String path) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(base + path))
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();
        HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
        if (resp.statusCode() >= 200 && resp.statusCode() < 300) return resp.body();
        throw new RuntimeException("HTTP " + resp.statusCode() + " for " + path + ": " + resp.body());
    }
}
