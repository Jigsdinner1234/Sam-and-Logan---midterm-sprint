package com.example.sprintapi.service;

import com.example.sprintapi.api.ApiDtos.AirlineRequest;
import com.example.sprintapi.api.ApiDtos.AirlineResponse;
import com.example.sprintapi.api.ApiDtos.FlightRequest;
import com.example.sprintapi.api.ApiDtos.FlightResponse;
import com.example.sprintapi.api.ApiDtos.GateRequest;
import com.example.sprintapi.api.ApiDtos.GateResponse;
import com.example.sprintapi.model.Airline;
import com.example.sprintapi.model.Airport;
import com.example.sprintapi.model.Flight;
import com.example.sprintapi.model.Gate;
import com.example.sprintapi.repository.AirlineRepository;
import com.example.sprintapi.repository.AirportRepository;
import com.example.sprintapi.repository.FlightRepository;
import com.example.sprintapi.repository.GateRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class OperationsService {
    private final AirlineRepository airlines;
    private final AirportRepository airports;
    private final GateRepository gates;
    private final FlightRepository flights;

    public OperationsService(AirlineRepository airlines, AirportRepository airports,
                             GateRepository gates, FlightRepository flights) {
        this.airlines = airlines;
        this.airports = airports;
        this.gates = gates;
        this.flights = flights;
    }

    @Transactional(readOnly = true)
    public List<AirlineResponse> allAirlines() {
        return airlines.findAll().stream().map(this::airlineResponse).toList();
    }

    @Transactional(readOnly = true)
    public AirlineResponse airline(Long id) {
        return airlineResponse(require(airlines, id, "Airline"));
    }

    public AirlineResponse createAirline(AirlineRequest request) {
        return airlineResponse(airlines.save(new Airline(request.name(), request.code())));
    }

    public AirlineResponse updateAirline(Long id, AirlineRequest request) {
        Airline airline = require(airlines, id, "Airline");
        airline.setName(request.name());
        airline.setCode(request.code());
        return airlineResponse(airlines.save(airline));
    }

    public void deleteAirline(Long id) {
        airlines.delete(require(airlines, id, "Airline"));
    }

    @Transactional(readOnly = true)
    public List<GateResponse> allGates() {
        return gates.findAll().stream().map(this::gateResponse).toList();
    }

    @Transactional(readOnly = true)
    public GateResponse gate(Long id) {
        return gateResponse(require(gates, id, "Gate"));
    }

    public GateResponse createGate(GateRequest request) {
        Airport airport = require(airports, request.airportId(), "Airport");
        return gateResponse(gates.save(new Gate(request.gateNumber(), request.terminal(), airport)));
    }

    public GateResponse updateGate(Long id, GateRequest request) {
        Gate gate = require(gates, id, "Gate");
        Airport airport = require(airports, request.airportId(), "Airport");
        if (!gate.getAirport().getId().equals(airport.getId())
                && flights.existsByGateIdAndAirportIdNot(id, airport.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "A gate assigned to flights cannot be moved to another airport.");
        }
        gate.setGateNumber(request.gateNumber());
        gate.setTerminal(request.terminal());
        gate.setAirport(airport);
        return gateResponse(gates.save(gate));
    }

    public void deleteGate(Long id) {
        gates.delete(require(gates, id, "Gate"));
    }

    @Transactional(readOnly = true)
    public List<FlightResponse> allFlights() {
        return flights.findAllByOrderByScheduledTimeAsc().stream().map(this::flightResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<FlightResponse> flightsAtAirport(Long airportId) {
        require(airports, airportId, "Airport");
        return flights.findByAirportIdOrderByScheduledTimeAsc(airportId).stream()
                .map(this::flightResponse).toList();
    }

    @Transactional(readOnly = true)
    public FlightResponse flight(Long id) {
        return flightResponse(require(flights, id, "Flight"));
    }

    public FlightResponse createFlight(FlightRequest request) {
        return flightResponse(flights.save(flightFrom(request)));
    }

    public FlightResponse updateFlight(Long id, FlightRequest request) {
        Flight flight = require(flights, id, "Flight");
        Flight updated = flightFrom(request);
        flight.setFlightNumber(updated.getFlightNumber());
        flight.setDirection(updated.getDirection());
        flight.setScheduledTime(updated.getScheduledTime());
        flight.setStatus(updated.getStatus());
        flight.setAirport(updated.getAirport());
        flight.setAirline(updated.getAirline());
        flight.setGate(updated.getGate());
        return flightResponse(flights.save(flight));
    }

    public void deleteFlight(Long id) {
        flights.delete(require(flights, id, "Flight"));
    }

    private Flight flightFrom(FlightRequest request) {
        Airport airport = require(airports, request.airportId(), "Airport");
        Gate gate = require(gates, request.gateId(), "Gate");
        if (!gate.getAirport().getId().equals(airport.getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "The selected gate does not belong to the selected airport.");
        }
        Airline airline = require(airlines, request.airlineId(), "Airline");
        return new Flight(request.flightNumber(), request.direction(), request.scheduledTime(),
                request.status(), airport, airline, gate);
    }

    private AirlineResponse airlineResponse(Airline airline) {
        return new AirlineResponse(airline.getId(), airline.getName(), airline.getCode());
    }

    private GateResponse gateResponse(Gate gate) {
        return new GateResponse(gate.getId(), gate.getGateNumber(), gate.getTerminal(),
                gate.getAirport().getId());
    }

    private FlightResponse flightResponse(Flight flight) {
        return new FlightResponse(flight.getId(), flight.getFlightNumber(), flight.getDirection(),
                flight.getScheduledTime(), flight.getStatus(), flight.getAirport().getId(),
                flight.getAirline().getId(), flight.getAirline().getName(), flight.getAirline().getCode(),
                flight.getGate().getId(), flight.getGate().getGateNumber(), flight.getGate().getTerminal());
    }

    private <T> T require(org.springframework.data.jpa.repository.JpaRepository<T, Long> repository,
                          Long id, String label) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, label + " " + id + " was not found"));
    }
}
