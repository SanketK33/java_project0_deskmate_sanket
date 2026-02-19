package com.deskmate.service.fakes;

import java.math.BigDecimal;
import java.sql.Connection;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

import com.deskmate.constants.BookingStatus;
import com.deskmate.dao.BookingDao;
import com.deskmate.dao.DeskDao;
import com.deskmate.dao.PaymentDao;
import com.deskmate.model.Booking;   // ✅ FIXED IMPORT
import com.deskmate.model.Desk;
import com.deskmate.model.Payment;

public class FakeDaos {

    // =========================
    // FakeDeskDao
    // =========================
    public static class FakeDeskDao implements DeskDao {

        private final Map<String, Desk> byCode = new HashMap<>();
        private final Map<Long, Desk> byId = new HashMap<>();
        private final AtomicLong ids = new AtomicLong(1);

        public FakeDeskDao seedDesk(String code, boolean active) {
            long id = ids.getAndIncrement();
            Desk desk = new Desk(id, code, code, active, LocalDateTime.now());
            byCode.put(code, desk);
            byId.put(id, desk);
            return this;
        }

        @Override
        public long insertDesk(String code, String name) {
            long id = ids.getAndIncrement();
            Desk desk = new Desk(id, code, name, true, LocalDateTime.now());
            byCode.put(code, desk);
            byId.put(id, desk);
            return id;
        }

        @Override
        public void deactivateDesk(long deskId) {
            Desk desk = byId.get(deskId);
            if (desk != null) {
                desk.setActive(false);
            }
        }

        @Override
        public Optional<Desk> findByCode(String code) {
            return Optional.ofNullable(byCode.get(code));
        }

        
        public Optional<Desk> findById(long deskId) {
            return Optional.ofNullable(byId.get(deskId));
        }

        @Override
        public List<Desk> listActive() {
            return byCode.values()
                    .stream()
                    .filter(Desk::isActive)
                    .toList();
        }

		@Override
		public List<Desk> listActive1() {
			// TODO Auto-generated method stub
			return null;
		}
    }

    // =========================
    // FakeBookingDao
    // =========================
    public static class FakeBookingDao implements BookingDao {

        private final Set<String> unique = new HashSet<>();
        private final Map<Long, Booking> bookings = new HashMap<>();
        private final AtomicLong ids = new AtomicLong(10);

        private BookingStatus lastStatus;

        @Override
        public long insertBooking(Connection conn,
                                  long deskId,
                                  String phone,
                                  LocalDateTime start,
                                  LocalDateTime end,
                                  BigDecimal total,
                                  BookingStatus status) {

            String key = deskId + "|" + start.toString();

            if (!unique.add(key)) {
                throw new RuntimeException("UNIQUE_VIOLATION");
            }

            long id = ids.getAndIncrement();
            lastStatus = status;

            // Create minimal fake booking object (adjust constructor if needed)
            Booking booking = new Booking(id, deskId, phone, start, end, total, status);
            bookings.put(id, booking);

            return id;
        }

        @Override
        public void updateStatus(Connection conn, long bookingId, BookingStatus status) {
            lastStatus = status;

            Booking booking = bookings.get(bookingId);
            if (booking != null) {
                booking.setStatus(status);
            }
        }

        @Override
        public Optional<Booking> findById(long bookingId) {
            return Optional.ofNullable(bookings.get(bookingId));
        }

        public BookingStatus lastStatus() {
            return lastStatus;
        }
    }

    // =========================
    // FakePaymentDao
    // =========================
    public static class FakePaymentDao implements PaymentDao {

        private final Map<Long, Payment> payments = new HashMap<>();

        @Override
        public long insertPayment(Connection conn, Payment payment) {
            payments.put(payment.getBookingId(), payment);
            return 1;
        }

        @Override
        public Optional<Payment> findByBookingId(long bookingId) {
            return Optional.ofNullable(payments.get(bookingId));
        }
    }
}
