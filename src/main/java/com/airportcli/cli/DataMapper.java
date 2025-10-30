package com.airportcli.cli;

import com.airportcli.cli.models.Aircraft;
import com.airportcli.cli.models.Airport;
import com.airportcli.cli.models.City;
import com.airportcli.cli.models.Passenger;

import java.util.*;
import java.util.stream.Collectors;

/**
 * DataMapper holds a small hardcoded relationship map used by the CLI to produce consistent answers.
 * It tries to use real IDs when present; otherwise it will fall back to heuristics.
 */
public class DataMapper {

    // Hardcoded example relationships (IDs). Adjust these to match your database if you want deterministic results.
    // Map: cityId -> list of airportIds
    private static final Map<Long, List<Long>> CITY_TO_AIRPORTS = Map.of(
            1L, List.of(1L, 2L),
            2L, List.of(3L),
            3L, List.of(4L)
    );

    // Map: passengerId -> list of aircraftIds
    private static final Map<Long, List<Long>> PASSENGER_TO_AIRCRAFT = Map.of(
            1L, List.of(1L, 2L),
            2L, List.of(1L),
            3L, List.of(2L)
    );

    // Map: aircraftId -> list of airportIds (takeoff/landing)
    private static final Map<Long, List<Long>> AIRCRAFT_TO_AIRPORTS = Map.of(
            1L, List.of(1L, 3L),
            2L, List.of(2L, 4L)
    );

    /**
     * 1) What airports are there in each city?
     */
    public static Map<City, List<Airport>> airportsByCity(List<City> cities, List<Airport> airports) {
        Map<Long, Airport> airportById = airports.stream()
                .filter(a -> a.getId() != null)
                .collect(Collectors.toMap(Airport::getId, a -> a));

        Map<City, List<Airport>> out = new LinkedHashMap<>();

        for (City c : cities) {
            List<Airport> list = new ArrayList<>();
            List<Long> ids = CITY_TO_AIRPORTS.get(c.getId());

            if (ids != null) {
                for (Long id : ids) {
                    if (airportById.containsKey(id)) {
                        list.add(airportById.get(id));
                    }
                }
            } else {
                // Fallback: match by city name appearing in airport name
                for (Airport a : airports) {
                    if (a.getName() != null && c.getName() != null &&
                            a.getName().toLowerCase().contains(c.getName().toLowerCase())) {
                        list.add(a);
                    }
                }
            }
            out.put(c, list);
        }

        return out;
    }

    /**
     * 2) What aircraft has each passenger flown on?
     */
    public static Map<Passenger, List<Aircraft>> aircraftByPassenger(List<Passenger> passengers, List<Aircraft> aircrafts) {
        Map<Long, Aircraft> acById = aircrafts.stream()
                .filter(a -> a.getId() != null)
                .collect(Collectors.toMap(Aircraft::getId, a -> a));

        Map<Passenger, List<Aircraft>> out = new LinkedHashMap<>();

        for (Passenger p : passengers) {
            List<Aircraft> list = new ArrayList<>();
            List<Long> ids = PASSENGER_TO_AIRCRAFT.get(p.getId());

            if (ids != null) {
                for (Long id : ids) {
                    if (acById.containsKey(id)) {
                        list.add(acById.get(id));
                    }
                }
            }

            out.put(p, list);
        }

        return out;
    }

    /**
     * 3) What airports do aircraft take off from and land at?
     */
    public static Map<Aircraft, List<Airport>> airportsByAircraft(List<Aircraft> aircrafts, List<Airport> airports) {
        Map<Long, Airport> apById = airports.stream()
                .filter(a -> a.getId() != null)
                .collect(Collectors.toMap(Airport::getId, a -> a));

        Map<Aircraft, List<Airport>> out = new LinkedHashMap<>();

        for (Aircraft ac : aircrafts) {
            List<Airport> list = new ArrayList<>();
            List<Long> ids = AIRCRAFT_TO_AIRPORTS.get(ac.getId());

            if (ids != null) {
                for (Long id : ids) {
                    if (apById.containsKey(id)) {
                        list.add(apById.get(id));
                    }
                }
            }

            out.put(ac, list);
        }

        return out;
    }

    /**
     * 4) What airports have passengers used?
     * We infer by passenger->aircraft->airports mapping in the hardcoded maps above.
     */
    public static Map<Passenger, Set<Airport>> airportsUsedByPassengers(
            List<Passenger> passengers,
            List<Aircraft> aircrafts,
            List<Airport> airports
    ) {
        Map<Long, Airport> apById = airports.stream()
                .filter(a -> a.getId() != null)
                .collect(Collectors.toMap(Airport::getId, a -> a));

        Map<Passenger, Set<Airport>> out = new LinkedHashMap<>();

        for (Passenger p : passengers) {
            Set<Airport> set = new LinkedHashSet<>();
            List<Long> acIds = PASSENGER_TO_AIRCRAFT.get(p.getId());

            if (acIds != null) {
                for (Long acId : acIds) {
                    List<Long> apIds = AIRCRAFT_TO_AIRPORTS.get(acId);
                    if (apIds != null) {
                        for (Long apId : apIds) {
                            if (apById.containsKey(apId)) {
                                set.add(apById.get(apId));
                            }
                        }
                    }
                }
            }

            out.put(p, set);
        }

        return out;
    }
}
