package com.example.sprintapi.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import java.time.LocalDateTime;

@Entity
public class Flight {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String flightNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FlightDirection direction;

    @Column(nullable = false)
    private LocalDateTime scheduledTime;

    @Column(name = "flight_status", nullable = false)
    private String status;

    @ManyToOne(optional = false)
    @JoinColumn(name = "airport_id", nullable = false)
    private Airport airport;

    @ManyToOne(optional = false)
    @JoinColumn(name = "airline_id", nullable = false)
    private Airline airline;

    @ManyToOne(optional = false)
    @JoinColumn(name = "gate_id", nullable = false)
    private Gate gate;

    protected Flight() {
    }

    public Flight(String flightNumber, FlightDirection direction, LocalDateTime scheduledTime,
                  String status, Airport airport, Airline airline, Gate gate) {
        this.flightNumber = flightNumber;
        this.direction = direction;
        this.scheduledTime = scheduledTime;
        this.status = status;
        this.airport = airport;
        this.airline = airline;
        this.gate = gate;
    }

    public Long getId() { return id; }
    public String getFlightNumber() { return flightNumber; }
    public void setFlightNumber(String flightNumber) { this.flightNumber = flightNumber; }
    public FlightDirection getDirection() { return direction; }
    public void setDirection(FlightDirection direction) { this.direction = direction; }
    public LocalDateTime getScheduledTime() { return scheduledTime; }
    public void setScheduledTime(LocalDateTime scheduledTime) { this.scheduledTime = scheduledTime; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Airport getAirport() { return airport; }
    public void setAirport(Airport airport) { this.airport = airport; }
    public Airline getAirline() { return airline; }
    public void setAirline(Airline airline) { this.airline = airline; }
    public Gate getGate() { return gate; }
    public void setGate(Gate gate) { this.gate = gate; }
}
