package com.airportcli.cli;

import com.airportcli.cli.models.*;
import java.util.*;

public class CliApp {

    public static void main(String[] args) {
        ApiClient client = new ApiClient();
        try (Scanner sc = new Scanner(System.in)) {
            System.out.println("=== Airport Management CLI ===");
            System.out.println("Fetching data from API...");
            
            // Fetch data once at start
            List<City> cities = client.getCities();
            List<Airport> airports = client.getAirports();
            List<Passenger> passengers = client.getPassengers();
            List<Aircraft> aircrafts = client.getAircrafts();
            
            if (cities.isEmpty() && airports.isEmpty() && passengers.isEmpty() && aircrafts.isEmpty()) {
                System.out.println("No data received from API. Please ensure the server is running on port 8080.");
                sc.close();
                return;
            }
            
            int choice = -1;
            while (choice != 0) {
                System.out.println("\nSelect a question to answer:");
                System.out.println("1. What airports are there in each city?");
                System.out.println("2. What aircraft has each passenger flown on?");
                System.out.println("3. What airports do aircraft take off from and land at?");
                System.out.println("4. What airports have passengers used?");
                System.out.println("0. Exit");
                System.out.print("Enter choice: ");
                
                try {
                    choice = Integer.parseInt(sc.nextLine());
                } catch (NumberFormatException e) {
                    System.out.println("Invalid input. Please enter a number 0-4.");
                    continue;
                }
                
                switch (choice) {
                    case 1 -> showAirportsByCity(cities, airports);
                    case 2 -> showAircraftByPassenger(passengers, aircrafts);
                    case 3 -> showAirportsByAircraft(aircrafts, airports);
                    case 4 -> showAirportsUsedByPassengers(passengers, aircrafts, airports);
                    case 0 -> System.out.println("Exiting CLI...");
                    default -> System.out.println("Invalid option. Please choose 0-4.");
                }
            }
        }
    }

    private static void showAirportsByCity(List<City> cities, List<Airport> airports) {
        Map<City, List<Airport>> map = DataMapper.airportsByCity(cities, airports);
        System.out.println("\n=== Airports in Each City ===");
        for (Map.Entry<City, List<Airport>> entry : map.entrySet()) {
            System.out.println(entry.getKey().getName() + " → " +
                    (entry.getValue().isEmpty() ? "No airports" :
                            String.join(", ", getAirportNames(entry.getValue()))));
        }
    }

    private static void showAircraftByPassenger(List<Passenger> passengers, List<Aircraft> aircrafts) {
        Map<Passenger, List<Aircraft>> map = DataMapper.aircraftByPassenger(passengers, aircrafts);
        System.out.println("\n=== Aircraft Each Passenger Has Flown On ===");
        for (Map.Entry<Passenger, List<Aircraft>> entry : map.entrySet()) {
            System.out.println(entry.getKey().getFirstName() + " " + entry.getKey().getLastName() + " → " +
                    (entry.getValue().isEmpty() ? "No aircraft" :
                            String.join(", ", getAircraftNames(entry.getValue()))));
        }
    }

    private static void showAirportsByAircraft(List<Aircraft> aircrafts, List<Airport> airports) {
        Map<Aircraft, List<Airport>> map = DataMapper.airportsByAircraft(aircrafts, airports);
        System.out.println("\n=== Airports Used by Each Aircraft (Takeoff/Landing) ===");
        for (Map.Entry<Aircraft, List<Airport>> entry : map.entrySet()) {
            System.out.println(entry.getKey().getAirlineName() + " " + entry.getKey().getType() + " → " +
                    (entry.getValue().isEmpty() ? "No airports" :
                            String.join(", ", getAirportNames(entry.getValue()))));
        }
    }

    private static void showAirportsUsedByPassengers(List<Passenger> passengers, List<Aircraft> aircrafts, List<Airport> airports) {
        Map<Passenger, Set<Airport>> map = DataMapper.airportsUsedByPassengers(passengers, aircrafts, airports);
        System.out.println("\n=== Airports Used by Each Passenger ===");
        for (Map.Entry<Passenger, Set<Airport>> entry : map.entrySet()) {
            System.out.println(entry.getKey().getFirstName() + " " + entry.getKey().getLastName() + " → " +
                    (entry.getValue().isEmpty() ? "No airports" :
                            String.join(", ", getAirportNames(entry.getValue()))));
        }
    }

    private static List<String> getAirportNames(Collection<Airport> airports) {
        List<String> names = new ArrayList<>();
        for (Airport a : airports) {
            names.add(a.getName());
        }
        return names;
    }

    private static List<String> getAircraftNames(Collection<Aircraft> aircrafts) {
        List<String> names = new ArrayList<>();
        for (Aircraft a : aircrafts) {
            names.add(a.getType() + " (" + a.getAirlineName() + ")");
        }
        return names;
    }
}
