package com.example.sprintapi.repository;

import com.example.sprintapi.model.Flight;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FlightRepository extends JpaRepository<Flight, Long> {
    List<Flight> findAllByOrderByScheduledTimeAsc();
    List<Flight> findByAirportIdOrderByScheduledTimeAsc(Long airportId);
    boolean existsByGateIdAndAirportIdNot(Long gateId, Long airportId);
}
