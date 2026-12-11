package com.jeetbangoria.restfulbooker.tests;

import com.jeetbangoria.restfulbooker.client.AuthClient;
import com.jeetbangoria.restfulbooker.client.BookingClient;
import com.jeetbangoria.restfulbooker.model.Booking;
import com.jeetbangoria.restfulbooker.model.BookingResponse;
import io.restassured.RestAssured;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeSuite;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Shared plumbing for the API tests: clients, a lazily-fetched auth token and
 * automatic cleanup of any booking a test creates, so the suite leaves the
 * shared demo API the way it found it.
 */
public abstract class BaseTest {

    protected final AuthClient authClient = new AuthClient();
    protected final BookingClient bookingClient = new BookingClient();

    private static volatile String sharedToken;
    private final List<Integer> createdBookingIds = new CopyOnWriteArrayList<>();

    @BeforeSuite
    public void enableFailureLogging() {
        // Dumps the full request and response whenever a verification fails.
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    /** Auth token, fetched once per suite run and shared across tests. */
    protected String token() {
        if (sharedToken == null) {
            synchronized (BaseTest.class) {
                if (sharedToken == null) {
                    sharedToken = authClient.tokenForDefaultUser();
                }
            }
        }
        return sharedToken;
    }

    /** Creates a booking and registers it for cleanup after the test. Returns the parsed response. */
    protected BookingResponse createBooking(Booking booking) {
        BookingResponse created = bookingClient.create(booking)
                .then()
                .statusCode(200)
                .extract()
                .as(BookingResponse.class);
        registerForCleanup(created.getBookingid());
        return created;
    }

    /** Registers an existing booking id for cleanup after the test. */
    protected void registerForCleanup(int bookingId) {
        createdBookingIds.add(bookingId);
    }

    @AfterMethod(alwaysRun = true)
    public void deleteCreatedBookings() {
        for (int id : createdBookingIds) {
            try {
                bookingClient.delete(id, token());
            } catch (RuntimeException ignored) {
                // Best-effort cleanup; the API is shared and periodically wiped anyway.
            }
        }
        createdBookingIds.clear();
    }
}
