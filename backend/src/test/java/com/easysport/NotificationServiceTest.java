package com.easysport;

import com.easysport.entity.Booking;
import com.easysport.entity.Court;
import com.easysport.entity.Payment;
import com.easysport.entity.Tournament;
import com.easysport.entity.TournamentMatch;
import com.easysport.entity.TournamentTeam;
import com.easysport.entity.User;
import com.easysport.entity.UserNotification;
import com.easysport.repository.BookingRepository;
import com.easysport.repository.TournamentRepository;
import com.easysport.repository.UserNotificationRepository;
import com.easysport.repository.UserRepository;
import com.easysport.service.BookingRules;
import com.easysport.service.NotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

class NotificationServiceTest {

    private UserNotificationRepository notifRepo;
    private BookingRepository bookingRepo;
    private TournamentRepository tournamentRepo;
    private UserRepository userRepo;
    private Clock clock;
    private NotificationService service;

    @BeforeEach
    void setUp() {
        notifRepo = mock(UserNotificationRepository.class);
        bookingRepo = mock(BookingRepository.class);
        tournamentRepo = mock(TournamentRepository.class);
        userRepo = mock(UserRepository.class);
        // Fixed time: 2026-11-24 10:00:00 UTC (17:00:00 Vietnam time)
        clock = Clock.fixed(Instant.parse("2026-11-24T10:00:00Z"), BookingRules.ZONE);
        service = new NotificationService(notifRepo, bookingRepo, tournamentRepo, userRepo, clock);
    }

    @Test
    void createNotification_dedupKeyExists_doesNotSave() {
        when(notifRepo.existsByDedupKey("dup_key")).thenReturn(true);

        UserNotification result = service.createNotification(
                "u1", "SYSTEM", "Title", "Body", null, "dup_key");

        assertNull(result);
        verify(notifRepo, never()).save(any());
    }

    @Test
    void createNotification_newKey_savesSuccessfully() {
        when(notifRepo.existsByDedupKey("new_key")).thenReturn(false);
        when(notifRepo.save(any(UserNotification.class))).thenAnswer(inv -> inv.getArgument(0));

        UserNotification result = service.createNotification(
                "u1", "SYSTEM", "Title", "Body", null, "new_key");

        assertNotNull(result);
        assertEquals("u1", result.getUserId());
        assertEquals("Title", result.getTitle());
        verify(notifRepo).save(any(UserNotification.class));
    }

    @Test
    void markRead_matchesUser_updatesReadAt() {
        UserNotification n = new UserNotification("n1", "u1", "SYSTEM", "T", "B", null, "k1", LocalDateTime.now(clock));
        when(notifRepo.findById("n1")).thenReturn(Optional.of(n));

        boolean ok = service.markRead("n1", "u1");

        assertTrue(ok);
        assertTrue(n.isRead());
        verify(notifRepo).save(n);
    }

    @Test
    void markRead_differentUser_returnsFalse() {
        UserNotification n = new UserNotification("n1", "u1", "SYSTEM", "T", "B", null, "k1", LocalDateTime.now(clock));
        when(notifRepo.findById("n1")).thenReturn(Optional.of(n));

        boolean ok = service.markRead("n1", "u2");

        assertFalse(ok);
        assertFalse(n.isRead());
        verify(notifRepo, never()).save(any());
    }

    @Test
    void markAllRead_updatesAllUnread() {
        UserNotification n1 = new UserNotification("n1", "u1", "SYSTEM", "T1", "B1", null, "k1", LocalDateTime.now(clock));
        UserNotification n2 = new UserNotification("n2", "u1", "SYSTEM", "T2", "B2", null, "k2", LocalDateTime.now(clock));
        when(notifRepo.findUnreadByUserId("u1")).thenReturn(List.of(n1, n2));

        service.markAllRead("u1");

        assertTrue(n1.isRead());
        assertTrue(n2.isRead());
        verify(notifRepo).saveAll(any());
    }

    @Test
    void getUnreadCount_returnsCorrectCount() {
        when(notifRepo.countByUserIdAndReadAtIsNull("u1")).thenReturn(5L);

        long count = service.getUnreadCount("u1");

        assertEquals(5L, count);
    }

    @Test
    void createBookingConfirmedNotif_createsWithCorrectDedupKey() {
        when(notifRepo.existsByDedupKey(anyString())).thenReturn(false);
        when(notifRepo.save(any(UserNotification.class))).thenAnswer(inv -> inv.getArgument(0));

        Booking booking = new Booking();
        booking.setId("b100");
        booking.setUserId("u1");
        booking.setCourtName("Sân bóng MIC Nguyễn Trãi");
        booking.setTimeRange("18:00 - 19:30");
        booking.setDateLabel("24/11/2026");

        service.createBookingConfirmedNotif(booking);

        verify(notifRepo).save(argThat(n ->
                n.getDedupKey().equals("BOOKING_CONFIRMED:b100")
                        && n.getTitle().equals("Đặt sân thành công!")
                        && n.getBookingId().equals("b100")
        ));
    }

    @Test
    void createPaymentReceivedNotif_formatsAmountProperly() {
        when(notifRepo.existsByDedupKey(anyString())).thenReturn(false);
        when(notifRepo.save(any(UserNotification.class))).thenAnswer(inv -> inv.getArgument(0));

        Booking booking = new Booking();
        booking.setId("b100");
        booking.setUserId("u1");
        booking.setCourtName("Sân Thành Phát");

        Payment payment = new Payment();
        payment.setId("p200");
        payment.setAmount(150000);
        payment.setPaymentMethod("QR_TRANSFER");

        service.createPaymentReceivedNotif(booking, payment);

        verify(notifRepo).save(argThat(n ->
                n.getDedupKey().equals("PAYMENT:p200")
                        && n.getTitle().equals("Xác nhận thanh toán")
                        && n.getBody().contains("150.000 đ")
        ));
    }

    @Test
    void createHoldExpiredNotif_createsWithExpiredTypeAndDedupKey() {
        when(notifRepo.existsByDedupKey(anyString())).thenReturn(false);
        when(notifRepo.save(any(UserNotification.class))).thenAnswer(inv -> inv.getArgument(0));

        Booking booking = new Booking();
        booking.setId("b_exp");
        booking.setUserId("u1");
        booking.setCourtName("Sân Hoàng Gia");
        booking.setTimeRange("19:00 - 20:30");
        booking.setDateLabel("24/11/2026");

        service.createHoldExpiredNotif(booking);

        verify(notifRepo).save(argThat(n ->
                n.getType().equals("HOLD_EXPIRED")
                        && n.getDedupKey().equals("HOLD_EXPIRED:b_exp")
                        && n.getBookingId().equals("b_exp")
        ));
    }

    @Test
    void scheduleReminder1h_notifiesForPaidAndDepositPaidBookingsInOneHour() {
        // Vietnam time now: 17:00
        // Match start: 18:00 (60 minutes away -> in 45..75 min window)
        Booking paidBooking = new Booking();
        paidBooking.setId("b_remind_1");
        paidBooking.setUserId("u1");
        paidBooking.setCourtName("Sân MIC");
        paidBooking.setFieldDetail("Sân 7");
        paidBooking.setTimeRange("18:00 - 19:30");
        paidBooking.setDateLabel("Hôm nay, 24/11/2026");
        paidBooking.setStatus("PAID");

        Booking depositBooking = new Booking();
        depositBooking.setId("b_remind_2");
        depositBooking.setUserId("u2");
        depositBooking.setCourtName("Sân Thành Phát");
        depositBooking.setTimeRange("18:00 - 19:30");
        depositBooking.setDateLabel("24/11/2026");
        depositBooking.setStatus("DEPOSIT_PAID");

        when(bookingRepo.findByStatusIn(anyList())).thenReturn(List.of(paidBooking, depositBooking));
        when(notifRepo.existsByDedupKey(anyString())).thenReturn(false);

        service.scheduleReminder1h();

        var captor = org.mockito.ArgumentCaptor.forClass(UserNotification.class);
        verify(notifRepo, times(2)).save(captor.capture());
        List<UserNotification> saved = captor.getAllValues();
        assertTrue(saved.stream().anyMatch(n ->
                n.getDedupKey().equals("REMINDER_1H:b_remind_1")
                        && n.getType().equals("REMINDER_1H")
                        && n.getTitle().contains("1 giờ")
        ));
        assertTrue(saved.stream().anyMatch(n ->
                n.getDedupKey().equals("REMINDER_1H:b_remind_2")
                        && n.getType().equals("REMINDER_1H")
        ));
    }

    @Test
    void scheduleTournamentNotifications_notifiesActiveUsersOncePerTournament() {
        Court court = new Court();
        court.setId("c1");
        court.setName("Sân Thành Phát");
        Tournament t = new Tournament(
                "t1",
                court,
                "Giải Bóng Đá Mùa Đông",
                LocalDateTime.of(2026, 12, 1, 8, 0),
                LocalDateTime.of(2026, 12, 1, 18, 0),
                8,
                false
        );

        User activeUser = new User("u1", "0901234567", "hash", "Nguyễn Văn A", "a@test.vn", "HCM", "USER");
        User lockedUser = new User("u2", "0909999999", "hash", "User Locked", "b@test.vn", "HCM", "USER");
        lockedUser.setLocked(true);

        when(tournamentRepo.findUpcomingTournaments(any())).thenReturn(List.of(t));
        when(notifRepo.findDedupKeysByPrefix("TOURNAMENT:t1:")).thenReturn(List.of());
        when(userRepo.findByRole("USER")).thenReturn(List.of(activeUser, lockedUser));

        service.scheduleTournamentNotifications();

        verify(notifRepo, times(1)).save(argThat(n ->
                n.getUserId().equals("u1")
                        && n.getType().equals("TOURNAMENT")
                        && n.getDedupKey().equals("TOURNAMENT:t1:u1")
                        && n.getTitle().contains("Giải Bóng Đá Mùa Đông")
        ));
    }

    @Test
    void notifyTournamentMatchesForParticipants_sendsScheduleToBothCaptains() {
        Court court = new Court();
        court.setName("Sân Thành Phát");
        Tournament tournament = new Tournament(
                "t1", court, "Giải mùa đông",
                LocalDateTime.of(2026, 12, 1, 8, 0),
                LocalDateTime.of(2026, 12, 1, 18, 0),
                8, false
        );
        TournamentTeam home = new TournamentTeam();
        home.setId("team-home");
        home.setCaptainUserId("u1");
        TournamentTeam away = new TournamentTeam();
        away.setId("team-away");
        away.setCaptainUserId("u2");
        TournamentMatch match = new TournamentMatch();
        match.setId("match-1");
        match.setHomeTeamId("team-home");
        match.setHomeTeamName("Đội nhà");
        match.setAwayTeamId("team-away");
        match.setAwayTeamName("Đội khách");
        match.setScheduledAt("01/12 · 08:00");
        when(notifRepo.existsByDedupKey(anyString())).thenReturn(false);
        when(notifRepo.save(any(UserNotification.class))).thenAnswer(inv -> inv.getArgument(0));

        service.notifyTournamentMatchesForParticipants(tournament, List.of(home, away), List.of(match));

        var captor = org.mockito.ArgumentCaptor.forClass(UserNotification.class);
        verify(notifRepo, times(2)).save(captor.capture());
        assertEquals(
                java.util.Set.of("u1", "u2"),
                captor.getAllValues().stream().map(UserNotification::getUserId).collect(java.util.stream.Collectors.toSet())
        );
        assertTrue(captor.getAllValues().stream().allMatch(n ->
                n.getType().equals("TOURNAMENT_MATCH")
                        && n.getBody().contains("01/12 · 08:00")
                        && n.getBody().contains("Đội nhà gặp Đội khách")
        ));
    }
}
