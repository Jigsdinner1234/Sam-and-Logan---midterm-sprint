package com.example.sprintapi;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class OperationsApiIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void managesAirlinesGatesAndAirportSpecificFlights() throws Exception {
        long cityId = create("/api/cities", """
                {"name":"Operations Test City","state":"Test State","population":1000}
                """);
        long airportId = create("/api/airports", """
                {"name":"Operations Test Airport","code":"OPT","cityId":%d,"aircraftIds":[]}
                """.formatted(cityId));
        long otherAirportId = create("/api/airports", """
                {"name":"Other Test Airport","code":"OPY","cityId":%d,"aircraftIds":[]}
                """.formatted(cityId));
        long airlineId = create("/api/airlines", """
                {"name":"Operations Test Air","code":"OTA"}
                """);
        long gateId = create("/api/gates", """
                {"gateNumber":"A1","terminal":"A","airportId":%d}
                """.formatted(airportId));
        long otherGateId = create("/api/gates", """
                {"gateNumber":"B1","terminal":"B","airportId":%d}
                """.formatted(otherAirportId));

        create("/api/flights", """
                {"flightNumber":"OTA200","direction":"DEPARTURE","scheduledTime":"2026-12-14T11:00:00","status":"On time","airportId":%d,"airlineId":%d,"gateId":%d}
                """.formatted(airportId, airlineId, gateId));
        create("/api/flights", """
                {"flightNumber":"OTA100","direction":"ARRIVAL","scheduledTime":"2026-12-14T09:00:00","status":"Landed","airportId":%d,"airlineId":%d,"gateId":%d}
                """.formatted(airportId, airlineId, gateId));

        mockMvc.perform(get("/api/airports/{airportId}/flights", airportId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].flightNumber").value("OTA100"))
                .andExpect(jsonPath("$[0].direction").value("ARRIVAL"))
                .andExpect(jsonPath("$[0].airlineCode").value("OTA"))
                .andExpect(jsonPath("$[0].gateNumber").value("A1"))
                .andExpect(jsonPath("$[1].flightNumber").value("OTA200"));

        mockMvc.perform(post("/api/flights")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"flightNumber":"OTA300","direction":"DEPARTURE","scheduledTime":"2026-12-14T12:00:00","status":"On time","airportId":%d,"airlineId":%d,"gateId":%d}
                                """.formatted(airportId, airlineId, otherGateId)))
                .andExpect(status().isBadRequest());

        mockMvc.perform(put("/api/gates/{id}", gateId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"gateNumber":"A1","terminal":"A","airportId":%d}
                                """.formatted(otherAirportId)))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/api/airports/{airportId}/flights", otherAirportId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    private long create(String path, String body) throws Exception {
        String response = mockMvc.perform(post(path)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(response).get("id").asLong();
    }
}
