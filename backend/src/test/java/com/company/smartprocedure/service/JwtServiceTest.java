package com.company.smartprocedure.service;

import com.company.smartprocedure.security.AgentPrincipal;
import com.company.smartprocedure.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    @Test
    void jwtRoundTripAndTamperDetection() {
        var jwt = new JwtService();
        ReflectionTestUtils.setField(jwt, "secret", "test-secret-for-unit-test");
        ReflectionTestUtils.setField(jwt, "expirationHours", 8L);
        var agent = new AgentPrincipal("agent@company.local", "Agent Test", "Service Client", "AGENT");

        String token = jwt.issue(agent);
        var parsed = jwt.parse(token);
        assertEquals(agent.email(), parsed.email());
        assertEquals("Service Client", parsed.department());

        var tampered = token.substring(0, token.length() - 2) + "xx";
        assertThrows(IllegalArgumentException.class, () -> jwt.parse(tampered));
    }
}
