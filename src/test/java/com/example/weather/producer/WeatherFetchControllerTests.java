package com.example.weather.producer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class WeatherFetchControllerTests {
    private WeatherProducer producer;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        producer = mock(WeatherProducer.class);
        mockMvc = MockMvcBuilders
                .standaloneSetup(new WeatherFetchController(producer))
                .build();
    }

    @Test
    void fetchStartsPollingWithExplicitTenant() throws Exception {
        mockMvc.perform(post("/api/weather/fetch")
                        .param("city", "London")
                        .param("tenantId", "tenant-a"))
                .andExpect(status().isOk());

        verify(producer).startPolling("London", "tenant-a");
    }

    @Test
    void fetchUsesDefaultTenant() throws Exception {
        mockMvc.perform(post("/api/weather/fetch").param("city", "Paris"))
                .andExpect(status().isOk());

        verify(producer).startPolling("Paris", "open-meteo");
    }

    @Test
    void stopPollingReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/weather/poll"))
                .andExpect(status().isNoContent());

        verify(producer).stopPolling();
    }
}
