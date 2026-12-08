package bg.mechano.auth.web.exception;

import bg.mechano.auth.web.dto.ApiErrorResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;
    private MockHttpServletRequest request;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();

        request = new MockHttpServletRequest();
        request.setRequestURI("/auth/test");
        request.setMethod("POST");
    }

    @Test
    void handleConflict_shouldReturn409() {
        ConflictException exception =
                new ConflictException("Username already exists.");

        ResponseEntity<ApiErrorResponse> response =
                handler.handleConflict(exception, request);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(409, response.getBody().status());
        assertEquals("Conflict", response.getBody().error());
        assertEquals("Username already exists.", response.getBody().message());
        assertEquals("/auth/test", response.getBody().path());
    }

    @Test
    void handleAuthenticationFailed_shouldReturn401() {
        AuthenticationFailedException exception =
                new AuthenticationFailedException("Invalid credentials.");

        ResponseEntity<ApiErrorResponse> response =
                handler.handleAuthenticationFailed(exception, request);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(401, response.getBody().status());
        assertEquals("Unauthorized", response.getBody().error());
        assertEquals("Invalid credentials.", response.getBody().message());
    }

    @Test
    void handleDataIntegrity_shouldNotExposeDatabaseDetails() {
        RuntimeException rootCause =
                new RuntimeException("duplicate key violates auth.users_username_key");

        DataIntegrityViolationException exception =
                new DataIntegrityViolationException("Database error", rootCause);

        ResponseEntity<ApiErrorResponse> response =
                handler.handleDataIntegrity(exception, request);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Request conflicts with existing data.", response.getBody().message());
        assertFalse(response.getBody().message().contains("auth.users"));
        assertFalse(response.getBody().message().contains("username_key"));
    }

    @Test
    void handleGeneric_shouldNotExposeInternalDetails() {
        RuntimeException exception =
                new RuntimeException("database password=secret");

        ResponseEntity<ApiErrorResponse> response =
                handler.handleGeneric(exception, request);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(500, response.getBody().status());
        assertEquals("An unexpected error occurred.", response.getBody().message());
        assertFalse(response.getBody().message().contains("password"));
        assertFalse(response.getBody().message().contains("secret"));
    }
}