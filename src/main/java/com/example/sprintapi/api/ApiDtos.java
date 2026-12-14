package com.example.sprintapi.api;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import com.example.sprintapi.model.FlightDirection;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

public final class ApiDtos {
    private ApiDtos() {
    }

    public record CityRequest(
            @NotBlank String name,
            @NotBlank String state,
            @Min(0) long population
    ) { }

    public record CityResponse(
            Long id,
            String name,
            String state,
            long population,
            Set<Long> airportIds,
            Set<Long> passengerIds
    ) { }

    public record PageResponse<T>(
            List<T> content,
            int number,
            int size,
            long totalElements,
            int totalPages,
            boolean first,
            boolean last
    ) { }

    public record AirportRequest(
            @NotBlank String name,
            @NotBlank String code,
            @NotNull Long cityId,
            @NotNull List<Long> aircraftIds
    ) { }

    public record AirportResponse(
            Long id,
            String name,
            String code,
            Long cityId,
            Set<Long> aircraftIds
    ) { }

    public record PassengerRequest(
            @NotBlank String firstName,
            @NotBlank String lastName,
            @NotBlank String phoneNumber,
            @NotNull Long cityId,
            @NotNull List<Long> aircraftIds
    ) { }

    public record PassengerResponse(
            Long id,
            String firstName,
            String lastName,
            String phoneNumber,
            Long cityId,
            Set<Long> aircraftIds
    ) { }

    public record AircraftRequest(
            @NotBlank String type,
            @NotBlank String airlineName,
            @Min(0) int numberOfPassengers,
            @NotNull List<Long> passengerIds,
            @NotNull List<Long> airportIds
    ) { }

    public record AircraftResponse(
            Long id,
            String type,
            String airlineName,
            int numberOfPassengers,
            Set<Long> passengerIds,
            Set<Long> airportIds
    ) { }

    public record AirlineRequest(
            @NotBlank String name,
            @NotBlank String code
    ) { }

    public record AirlineResponse(Long id, String name, String code) { }

    public record GateRequest(
            @NotBlank String gateNumber,
            @NotBlank String terminal,
            @NotNull Long airportId
    ) { }

    public record GateResponse(Long id, String gateNumber, String terminal, Long airportId) { }

    public record FlightRequest(
            @NotBlank String flightNumber,
            @NotNull FlightDirection direction,
            @NotNull LocalDateTime scheduledTime,
            @NotBlank String status,
            @NotNull Long airportId,
            @NotNull Long airlineId,
            @NotNull Long gateId
    ) { }

    public record FlightResponse(
            Long id,
            String flightNumber,
            FlightDirection direction,
            LocalDateTime scheduledTime,
            String status,
            Long airportId,
            Long airlineId,
            String airlineName,
            String airlineCode,
            Long gateId,
            String gateNumber,
            String terminal
    ) { }
}
