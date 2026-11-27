package com.comp2000hk.bookingx.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.comp2000hk.bookingx.model.RequestStatus;
import com.comp2000hk.bookingx.util.Dates;

import org.junit.Test;

import java.time.LocalDate;
import java.time.LocalTime;

public class RepositoryTest {
    @Test
    public void vincentIsTheOnlyAccount() {
        assertNotNull(Accounts.find("vincent@companyx.com"));
        assertNotNull(Accounts.find(" Vincent@CompanyX.com "));
        assertNull(Accounts.find("chris@companyx.com"));
        assertNull(Accounts.find(""));
    }

    @Test
    public void wongOverlapsMichaelAndChrisDoesNot() {
        Repository repository = new Repository();
        assertNotNull(repository.findOverlap(
                "mr4",
                Dates.DEMO_TODAY,
                LocalTime.of(11, 30),
                LocalTime.of(13, 0)));
        assertNull(repository.findOverlap(
                "mr2",
                Dates.DEMO_TODAY,
                LocalTime.of(14, 0),
                LocalTime.of(15, 30)));
        assertNull(repository.findOverlap(
                "mr4",
                Dates.DEMO_TODAY,
                LocalTime.of(12, 30),
                LocalTime.of(13, 30)));
    }

    @Test
    public void approvingChrisRequestCreatesTheBooking() {
        Repository repository = new Repository();
        BookingDraft draft = new BookingDraft(
                "mr2",
                Dates.DEMO_TODAY,
                LocalTime.of(14, 0),
                LocalTime.of(15, 30),
                "Chris",
                null,
                "Client workshop",
                "#20261121-0001\nNeed the whiteboard");
        BookingResult result = repository.confirmBookingRequest("20261121-0001", draft);
        assertTrue(result.ok());
        assertEquals(RequestStatus.APPROVED, repository.findRequest("20261121-0001").status);
        assertEquals(2, repository.pendingCount());
    }

    @Test
    public void overlapLeavesTheRequestPending() {
        Repository repository = new Repository();
        BookingDraft draft = new BookingDraft(
                "mr4",
                Dates.DEMO_TODAY,
                LocalTime.of(11, 30),
                LocalTime.of(13, 0),
                "A. Wong",
                null,
                "Sprint planning",
                "");
        BookingResult result = repository.confirmBookingRequest("20261121-0002", draft);
        assertNotNull(result.conflict);
        assertEquals(RequestStatus.PENDING, repository.findRequest("20261121-0002").status);
    }

    @Test
    public void approvingZoeReleasesTheSeminar() {
        Repository repository = new Repository();
        assertNotNull(repository.booking("b5"));
        assertTrue(repository.approveCancellation("20261118-0001"));
        assertNull(repository.booking("b5"));
        assertEquals(RequestStatus.APPROVED, repository.findRequest("20261118-0001").status);
    }

    @Test
    public void rejectNeedsAPendingRequest() {
        Repository repository = new Repository();
        assertTrue(repository.reject("20261121-0002"));
        assertFalse(repository.reject("20261121-0002"));
        assertEquals(RequestStatus.REJECTED, repository.findRequest("20261121-0002").status);
    }

    @Test
    public void demoDayIsSaturday21November2026() {
        assertEquals("21 Nov 2026 (Sat)", Dates.heading(Dates.DEMO_TODAY));
        assertEquals(LocalDate.of(2026, 11, 21), Dates.DEMO_TODAY);
    }
}
