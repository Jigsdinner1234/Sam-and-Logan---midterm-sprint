package com.example.sprintapi.api;

import com.example.sprintapi.api.ApiDtos.AirlineRequest;
import com.example.sprintapi.api.ApiDtos.AirlineResponse;
import com.example.sprintapi.api.ApiDtos.FlightRequest;
import com.example.sprintapi.api.ApiDtos.FlightResponse;
import com.example.sprintapi.api.ApiDtos.GateRequest;
import com.example.sprintapi.api.ApiDtos.GateResponse;
import com.example.sprintapi.service.OperationsService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = {"http://localhost:5173", "http://127.0.0.1:5173"})
public class OperationsController {
    private final OperationsService service;

    public OperationsController(OperationsService service) {
        this.service = service;
    }

    @GetMapping("/airlines")
    public List<AirlineResponse> airlines() { return service.allAirlines(); }

    @GetMapping("/airlines/{id}")
    public AirlineResponse airline(@PathVariable Long id) { return service.airline(id); }

    @PostMapping("/airlines")
    @ResponseStatus(HttpStatus.CREATED)
    public AirlineResponse createAirline(@Valid @RequestBody AirlineRequest request) {
        return service.createAirline(request);
    }

    @PutMapping("/airlines/{id}")
    public AirlineResponse updateAirline(@PathVariable Long id, @Valid @RequestBody AirlineRequest request) {
        return service.updateAirline(id, request);
    }

    @DeleteMapping("/airlines/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAirline(@PathVariable Long id) { service.deleteAirline(id); }

    @GetMapping("/gates")
    public List<GateResponse> gates() { return service.allGates(); }

    @GetMapping("/gates/{id}")
    public GateResponse gate(@PathVariable Long id) { return service.gate(id); }

    @PostMapping("/gates")
    @ResponseStatus(HttpStatus.CREATED)
    public GateResponse createGate(@Valid @RequestBody GateRequest request) {
        return service.createGate(request);
    }

    @PutMapping("/gates/{id}")
    public GateResponse updateGate(@PathVariable Long id, @Valid @RequestBody GateRequest request) {
        return service.updateGate(id, request);
    }

    @DeleteMapping("/gates/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteGate(@PathVariable Long id) { service.deleteGate(id); }

    @GetMapping("/flights")
    public List<FlightResponse> flights() { return service.allFlights(); }

    @GetMapping("/flights/{id}")
    public FlightResponse flight(@PathVariable Long id) { return service.flight(id); }

    @GetMapping("/airports/{airportId}/flights")
    public List<FlightResponse> flightsAtAirport(@PathVariable Long airportId) {
        return service.flightsAtAirport(airportId);
    }

    @PostMapping("/flights")
    @ResponseStatus(HttpStatus.CREATED)
    public FlightResponse createFlight(@Valid @RequestBody FlightRequest request) {
        return service.createFlight(request);
    }

    @PutMapping("/flights/{id}")
    public FlightResponse updateFlight(@PathVariable Long id, @Valid @RequestBody FlightRequest request) {
        return service.updateFlight(id, request);
    }

    @DeleteMapping("/flights/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteFlight(@PathVariable Long id) { service.deleteFlight(id); }
}
