package com.airportcli.cli;

import com.airportcli.cli.models.Aircraft;
import com.airportcli.cli.models.Airport;
import com.airportcli.cli.models.City;
import com.airportcli.cli.models.Passenger;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class DataMapperTest {

    @Test
    public void testAirportsByCity() {
        City c1 = new City(); c1.setId(1L); c1.setName("Halifax");
        City c2 = new City(); c2.setId(2L); c2.setName("Toronto");
        Airport a1 = new Airport(); a1.setId(1L); a1.setName("Halifax Stanfield"); a1.setCode("YHZ");
        Airport a2 = new Airport(); a2.setId(2L); a2.setName("Billy Bishop"); a2.setCode("YTZ");
        Airport a3 = new Airport(); a3.setId(3L); a3.setName("Toronto Pearson"); a3.setCode("YYZ");

        Map<City, List<Airport>> m = DataMapper.airportsByCity(List.of(c1,c2), List.of(a1,a2,a3));
        assertTrue(m.get(c1).stream().anyMatch(a -> a.getId().equals(1L)));
        assertTrue(m.get(c2).stream().anyMatch(a -> a.getId().equals(3L)));
    }

    @Test
    public void testAircraftByPassenger() {
        Passenger p1 = new Passenger(); p1.setId(1L); p1.setFirstName("Alice");
        Passenger p2 = new Passenger(); p2.setId(9L); p2.setFirstName("Ghost");
        Aircraft ac1 = new Aircraft(); ac1.setId(1L); ac1.setType("Boeing 737");
        Aircraft ac2 = new Aircraft(); ac2.setId(2L); ac2.setType("A320");

        Map<Passenger, List<Aircraft>> m = DataMapper.aircraftByPassenger(List.of(p1,p2), List.of(ac1,ac2));
        assertTrue(m.get(p1).stream().anyMatch(a -> a.getId().equals(1L)));
        assertTrue(m.get(p2).isEmpty());
    }

    @Test
    public void testAirportsByAircraft() {
        Aircraft ac1 = new Aircraft(); ac1.setId(1L);
        Aircraft ac2 = new Aircraft(); ac2.setId(2L);
        Airport a1 = new Airport(); a1.setId(1L); a1.setName("A1");
        Airport a2 = new Airport(); a2.setId(3L); a2.setName("A3");
        Airport a3 = new Airport(); a3.setId(4L); a3.setName("A4");
        Map<Aircraft, List<Airport>> m = DataMapper.airportsByAircraft(List.of(ac1,ac2), List.of(a1,a2,a3));
        assertTrue(m.get(ac1).stream().anyMatch(a -> a.getId().equals(1L)));
        assertTrue(m.get(ac2).stream().anyMatch(a -> a.getId().equals(4L)));
    }

    @Test
    public void testAirportsUsedByPassengers() {
        Passenger p1 = new Passenger(); p1.setId(1L);
        Aircraft ac1 = new Aircraft(); ac1.setId(1L);
        Airport a1 = new Airport(); a1.setId(1L); a1.setName("A1");
        Airport a2 = new Airport(); a2.setId(3L); a2.setName("A3");
        Map<Passenger, Set<Airport>> m = DataMapper.airportsUsedByPassengers(List.of(p1), List.of(ac1), List.of(a1,a2));
        assertTrue(m.get(p1).stream().anyMatch(a -> a.getId().equals(1L)));
    }
}
