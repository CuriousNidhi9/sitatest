package com.nidhichandna.orderservice.client;

import com.nidhichandna.orderservice.exception.UserNotFoundException;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.springframework.web.client.RestClient;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class UserServiceClientTest {

    private MockWebServer mockWebServer;
    private UserServiceClient userServiceClient;

    @Before
    public void setup() throws IOException {
        mockWebServer = new MockWebServer();
        mockWebServer.start();
        String baseUrl = mockWebServer.url("/").toString();
        userServiceClient = new UserServiceClient(baseUrl, RestClient.builder());
    }

    @After
    public void tearDown() throws IOException {
         mockWebServer.shutdown();
    }

    @Test
    public void validateUserExists_shouldSucceed_whenUserFound() {
        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody("{\"id\":1,\"username\":\"john\"}")
                .addHeader("Content-Type", "application/json"));

        assertThatCode(() -> userServiceClient.validateUserExists(1L))
                .doesNotThrowAnyException();
    }

    @Test
    public void validateUserExists_shouldThrow_whenUserNotFound() {
        mockWebServer.enqueue(new MockResponse().setResponseCode(404));

        assertThatThrownBy(() -> userServiceClient.validateUserExists(99L))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessageContaining("User with id 99 not found");
    }
}
