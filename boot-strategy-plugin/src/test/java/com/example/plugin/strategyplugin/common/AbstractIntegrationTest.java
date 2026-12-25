package com.example.plugin.strategyplugin.common;

import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import tools.jackson.databind.json.JsonMapper;

@ActiveProfiles({"test"})
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ContextConfiguration(loader = LgtmTestContextLoader.class)
@AutoConfigureMockMvc
public abstract class AbstractIntegrationTest {

    @LocalServerPort protected int port;

    @Autowired protected MockMvcTester mockMvcTester;
    @Autowired protected JsonMapper jsonMapper;
}
