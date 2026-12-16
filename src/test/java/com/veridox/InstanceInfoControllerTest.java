package com.veridox;

import com.veridox.controller.InstanceInfoController;
import com.veridox.service.TokenBlacklistService;
import com.veridox.service.UserDetailsServiceImpl;
import com.veridox.util.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(InstanceInfoController.class)
@AutoConfigureMockMvc(addFilters = false)
@TestPropertySource(properties = {
        "HOST_INSTANCE_ID=i-0123456789abcdef0",
        "HOST_AVAILABILITY_ZONE=ap-southeast-2a",
        "HOST_PRIVATE_IP=10.0.11.42"
})
public class InstanceInfoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtUtil jwtUtil;

    @MockitoBean
    private UserDetailsServiceImpl userDetailsService;

    @MockitoBean
    private TokenBlacklistService tokenBlacklistService;

    @Test
    public void testGetInstanceInfoReturnsHostMetadata() throws Exception {
        mockMvc.perform(get("/api/instance-info"))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(jsonPath("$.instanceId").value("i-0123456789abcdef0"))
                .andExpect(jsonPath("$.availabilityZone").value("ap-southeast-2a"))
                .andExpect(jsonPath("$.privateIp").value("10.0.11.42"))
                .andExpect(jsonPath("$.containerHostname").isNotEmpty())
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }
}
