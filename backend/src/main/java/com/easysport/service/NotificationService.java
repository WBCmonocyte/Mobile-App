package com.easysport.service;

import com.easysport.entity.Booking;
import com.easysport.entity.Payment;
import com.easysport.entity.RecurringPackage;
import com.easysport.entity.Tournament;
import com.easysport.entity.TournamentMatch;
import com.easysport.entity.TournamentTeam;
import com.easysport.entity.User;
import com.easysport.entity.UserNotification;
import com.easysport.repository.BookingRepository;
import com.easysport.repository.TournamentRepository;
import com.easysport.repository.UserNotificationRepository;
import com.easysport.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);
    private static final int MAX_NOTIFICATIONS = 50;
    private static final Pattern DD_MM_YYYY = Pattern.compile("(\\d{2}/\\d{2}/\\d{4})");
    private static final Pattern YYYY_MM_DD = Pattern.compile("(\\d{4}-\\d{2}-\\d{2})");
    private static final Pattern HH_MM = Pattern.compile("(\\d{1,2}:\\d{2})");

    private final UserNotificationRepository notifRepo;
    private final BookingRepository bookingRepository;
    private final TournamentRepository tournamentRepository;
    private final UserRepository userRepository;
    private final Clock clock;

    public NotificationService(UserNotificationRepository notifRepo,
                               BookingRepository bookingRepository,
                               Clock clock) {
        this(notifRepo, bookingRepository, null, null, clock);
    }

    @Autowired
    public NotificationService(UserNotificationRepository notifRepo,
                               BookingRepository bookingRepository,
                               @Autowired(required = false) TournamentRepository tournamentRepository,
                               @Autowired(required = false) UserRepository userRepository,
                               Clock clock) {
        this.notifRepo = notifRepo;
        this.bookingRepository = bookingRepository;
        this.tournamentRepository = tournamentRepository;
        this.userRepository = userRepository;
        this.clock = clock;
    }

    // ── Core CRUD ────────────────────────────────────────────────────────────

    /**
     * Idempotent: bỏ qua nếu dedupKey đã tồn tại.
     */
    @Transactional
    public UserNotification createNotification(String userId, String type,
                                               String title, String body,
                                               String bookingId, String dedupKey) {
        if (userId == null || userId.isBlank()) {
            return null;
        }
        if (dedupKey != null && notifRepo.existsByDedupKey(dedupKey)) {
            log.debug("Notification already exists for dedupKey={}", dedupKey);
            return null;
        }
        UserNotification n = new UserNotification(
                UUID.randomUUID().toString(), userId, type, title, body,
                bookingId, dedupKey, LocalDateTime.now(clock));
        return notifRepo.save(n);
    }

    @Transactional
    public boolean markRead(String notifId, String userId) {
        return notifRepo.findById(notifId).map(n -> {
            if (!n.getUserId().equals(userId)) return false;
            if (n.getReadAt() == null) {
                n.setReadAt(LocalDateTime.now(clock));
                notifRepo.save(n);
            }
            return true;
        }).orElse(false);
    }

    @Transactional
    public void markAllRead(String userId) {
        List<UserNotification> unread = notifRepo.findUnreadByUserId(userId);
        LocalDateTime now = LocalDateTime.now(clock);
        for (UserNotification n : unread) {
            n.setReadAt(now);
        }
        notifRepo.saveAll(unread);
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(String userId) {
        return notifRepo.countByUserIdAndReadAtIsNull(userId);
    }

    @Transactional(readOnly = true)
    public List<UserNotification> getNotifications(String userId) {
        return notifRepo.findByUserIdOrderByCreatedAtDesc(userId,
                PageRequest.of(0, MAX_NOTIFICATIONS));
    }

    // ── Domain event helpers ──────────────────────────────────────────────────

    @Transactional
    public void createBookingConfirmedNotif(Booking booking) {
        if (booking == null || booking.getUserId() == null) return;
        String dedupKey = "BOOKING_CONFIRMED:" + booking.getId();
        String timeRange = booking.getTimeRange() != null ? booking.getTimeRange() : "";
        String dateLabel = booking.getDateLabel() != null ? booking.getDateLabel() : "";
        String body = String.format(
                "Lịch đặt tại %s (%s, %s) đã được xác nhận thành công.",
                booking.getCourtName(), timeRange, dateLabel);
        createNotification(booking.getUserId(), "BOOKING_CONFIRMED",
                "Đặt sân thành công!", body, booking.getId(), dedupKey);
    }

    @Transactional
    public void createPaymentReceivedNotif(Booking booking, Payment payment) {
        if (booking == null || payment == null || booking.getUserId() == null) return;
        String dedupKey = "PAYMENT:" + payment.getId();
        String amount = payment.getAmount() != null
                ? String.format("%,d đ", payment.getAmount()).replace(",", ".") : "?";
        String methodText = switch (payment.getPaymentMethod() != null ? payment.getPaymentMethod().toUpperCase() : "") {
            case "WALLET" -> "qua Ví EasySport";
            case "CASH_ON_SITE" -> "tiền cọc 30% qua VietQR/SePay";
            default -> "qua VietQR/SePay";
        };
        String body = String.format(
                "Hệ thống đã ghi nhận thanh toán %s (%s) cho sân %s.",
                amount, methodText, booking.getCourtName() != null ? booking.getCourtName() : "EasySport");
        createNotification(booking.getUserId(), "PAYMENT_RECEIVED",
                "Xác nhận thanh toán", body, booking.getId(), dedupKey);
    }

    @Transactional
    public void createHoldExpiredNotif(Booking booking) {
        if (booking == null || booking.getUserId() == null) return;
        String dedupKey = "HOLD_EXPIRED:" + booking.getId();
        String courtName = booking.getCourtName() != null ? booking.getCourtName() : "Sân thể thao";
        String timeRange = booking.getTimeRange() != null ? booking.getTimeRange() : "";
        String dateLabel = booking.getDateLabel() != null ? booking.getDateLabel() : "";
        String body = String.format(
                "Đơn đặt sân tại %s (%s, %s) đã hết thời gian giữ chỗ thanh toán 5 phút và được tự động hủy. Khung giờ đã mở lại.",
                courtName, timeRange, dateLabel);
        createNotification(booking.getUserId(), "HOLD_EXPIRED",
                "Hết thời gian giữ chỗ thanh toán", body, booking.getId(), dedupKey);
    }

    @Transactional
    public void createRecurringHoldExpiredNotif(RecurringPackage pkg, String referenceBookingId) {
        if (pkg == null || pkg.getUserId() == null) return;
        String dedupKey = "HOLD_EXPIRED_PKG:" + pkg.getId();
        String body = String.format(
                "Gói lịch cố định %d buổi tại %s (%s, bắt đầu %s) đã hết thời gian giữ chỗ do chưa hoàn tất thanh toán.",
                pkg.getTotalSessions(), pkg.getCourtName(), pkg.getTimeRange(), pkg.getStartDate());
        createNotification(pkg.getUserId(), "HOLD_EXPIRED",
                "Hết thời gian giữ chỗ lịch cố định", body, referenceBookingId, dedupKey);
    }

    @Transactional
    public void createRecurringConfirmedNotif(String userId, String packageId, String courtName,
                                              String fieldDetail, String timeRange, String startDate,
                                              int totalSessions, String referenceBookingId) {
        String dedupKey = "RECURRING_CONFIRMED:" + packageId;
        String body = String.format(
                "Gói cố định %d buổi tại %s (%s · %s, bắt đầu %s) đã được xác nhận thành công.",
                totalSessions, courtName, fieldDetail, timeRange, startDate);
        createNotification(userId, "RECURRING_CONFIRMED",
                "Xác nhận lịch cố định", body, referenceBookingId, dedupKey);
    }

    @Transactional
    public void createRecurringRescheduledNotif(String userId, String sessionId, String courtName,
                                                String oldDate, String newDate, String timeRange,
                                                String replacementBookingId) {
        String dedupKey = "RECURRING_SLID:" + sessionId + ":" + newDate;
        String body = String.format(
                "Buổi ngày %s tại %s (%s) đã được chốt lịch bù sang ngày %s.",
                oldDate, courtName, timeRange, newDate);
        createNotification(userId, "RECURRING_RESCHEDULED",
                "Đã chốt lịch bù", body, replacementBookingId, dedupKey);
    }

    @Transactional
    public void createMakeupBookedNotif(String userId, String creditId, String courtName,
                                        String dateLabel, String timeRange, String bookingId) {
        String dedupKey = "MAKEUP_BOOKED:" + creditId;
        String body = String.format(
                "Đã đặt bù thành công tại %s (%s, ngày %s) từ quyền buổi còn dư.",
                courtName, timeRange, dateLabel);
        createNotification(userId, "RECURRING_MAKEUP",
                "Đặt lịch bù thành công", body, bookingId, dedupKey);
    }

    @Transactional
    public void createWeatherPostponeNotif(String userId, String sessionId, String courtName,
                                           String sessionDate, String timeRange, String bookingId) {
        String dedupKey = "WEATHER_APPROVED:" + sessionId;
        String body = String.format(
                "Chủ sân đã xác nhận hoãn buổi ngày %s tại %s (%s) do thời tiết. Bạn có thể chọn Trượt lịch hoặc Giữ 1 buổi còn dư trong Lịch cố định.",
                sessionDate, courtName, timeRange);
        createNotification(userId, "WEATHER_POSTPONED",
                "Xác nhận hoãn do thời tiết", body, bookingId, dedupKey);
    }

    @Transactional
    public void createWalletRefundNotif(String userId, String walletTxId, int amount,
                                        String reason, String referenceBookingId) {
        String dedupKey = "WALLET_REFUND:" + walletTxId;
        String formatted = String.format("%,d đ", amount).replace(",", ".");
        String body = String.format(
                "Ví EasySport vừa nhận +%s (%s).",
                formatted, reason != null && !reason.isBlank() ? reason : "Hoàn tiền đặt sân");
        createNotification(userId, "WALLET_REFUND",
                "Tiền đã vào Ví EasySport", body, referenceBookingId, dedupKey);
    }

    @Transactional
    public void notifyTournamentForAllUsers(Tournament tournament) {
        if (tournament == null || userRepository == null) return;
        String prefix = "TOURNAMENT:" + tournament.getId() + ":";
        Set<String> existingKeys = new HashSet<>(notifRepo.findDedupKeysByPrefix(prefix));
        List<User> users = userRepository.findByRole("USER");
        if (users == null || users.isEmpty()) return;

        String courtName = tournament.getCourt() != null && tournament.getCourt().getName() != null
                ? tournament.getCourt().getName() : "Hệ thống sân EasySport";
        String startText = tournament.getStartsAt() != null
                ? tournament.getStartsAt().format(DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy"))
                : "sắp tới";
        String title = "Giải đấu mới: " + tournament.getTitle();
        String body = String.format(
                "Giải đấu \"%s\" sắp khởi tranh tại %s (%s, tối đa %d đội). Vào mục Tin nổi bật để xem chi tiết!",
                tournament.getTitle(), courtName, startText,
                tournament.getMaxTeams() != null ? tournament.getMaxTeams() : 16);

        LocalDateTime now = LocalDateTime.now(clock);
        for (User u : users) {
            if (Boolean.TRUE.equals(u.getLocked())) continue;
            String dedupKey = prefix + u.getId();
            if (existingKeys.contains(dedupKey)) continue;
            notifRepo.save(new UserNotification(
                    UUID.randomUUID().toString(),
                    u.getId(),
                    "TOURNAMENT",
                    title,
                    body,
                    null,
                    dedupKey,
                    now
            ));
            existingKeys.add(dedupKey);
        }
    }

    @Transactional
    public void notifyTournamentMatchesForParticipants(
            Tournament tournament,
            List<TournamentTeam> teams,
            List<TournamentMatch> matches
    ) {
        if (tournament == null || teams == null || matches == null) return;
        java.util.Map<String, TournamentTeam> teamsById = new java.util.HashMap<>();
        for (TournamentTeam team : teams) {
            teamsById.put(team.getId(), team);
        }

        String courtName = tournament.getCourt() != null && tournament.getCourt().getName() != null
                ? tournament.getCourt().getName() : "Sân thi đấu";
        for (TournamentMatch match : matches) {
            if (match.getScheduledAt() == null || match.getScheduledAt().isBlank()) continue;
            Set<String> participantIds = new HashSet<>();
            TournamentTeam home = teamsById.get(match.getHomeTeamId());
            TournamentTeam away = teamsById.get(match.getAwayTeamId());
            if (home != null && home.getCaptainUserId() != null) participantIds.add(home.getCaptainUserId());
            if (away != null && away.getCaptainUserId() != null) participantIds.add(away.getCaptainUserId());
            if (participantIds.isEmpty()) continue;

            String homeName = match.getHomeTeamName() != null ? match.getHomeTeamName() : "Đội chưa xác định";
            String awayName = match.getAwayTeamName() != null ? match.getAwayTeamName() : "Đội chưa xác định";
            String body = String.format(
                    "Giải \"%s\": %s gặp %s vào %s tại %s. Lịch được công bố trước trận để đội chuẩn bị.",
                    tournament.getTitle(), homeName, awayName, match.getScheduledAt(), courtName);
            for (String userId : participantIds) {
                createNotification(
                        userId,
                        "TOURNAMENT_MATCH",
                        "Đã có lịch thi đấu giải " + tournament.getTitle(),
                        body,
                        null,
                        "TOURNAMENT_MATCH:" + match.getId() + ":" + userId
                );
            }
        }
    }

    /**
     * Chạy mỗi phút; tạo thông báo nhắc 1h trước giờ bắt đầu cho booking đã thanh toán/cọc/xác nhận.
     * Chỉ tạo một lần theo dedup_key ("REMINDER_1H:<bookingId>").
     */
    @Scheduled(fixedDelay = 60_000)
    @Transactional
    public void scheduleReminder1h() {
        LocalDateTime now = LocalDateTime.now(clock);
        List<String> eligibleStatuses = List.of("PAID", "DEPOSIT_PAID", "CONFIRMED");
        List<Booking> candidates = bookingRepository.findByStatusIn(eligibleStatuses);
        if (candidates == null || candidates.isEmpty()) {
            return;
        }
        for (Booking b : candidates) {
            if (b.getUserId() == null || b.getTimeRange() == null || b.getDateLabel() == null) continue;
            try {
                LocalDate bookingDate = parseBookingDate(b.getDateLabel());
                LocalTime startTimeOnly = parseStartTime(b.getTimeRange());
                if (bookingDate == null || startTimeOnly == null) continue;

                LocalDateTime startTime = bookingDate.atTime(startTimeOnly);
                long minutesUntil = Duration.between(now, startTime).toMinutes();
                if (minutesUntil >= 45 && minutesUntil <= 75) { // ~1h trước trận đấu
                    String dedupKey = "REMINDER_1H:" + b.getId();
                    String startStr = startTimeOnly.format(DateTimeFormatter.ofPattern("HH:mm"));
                    String fieldInfo = b.getFieldDetail() != null && !b.getFieldDetail().isBlank()
                            ? " · " + b.getFieldDetail() : "";
                    String body = String.format(
                            "Trận đấu của bạn tại %s%s sẽ bắt đầu lúc %s (còn khoảng 1 giờ nữa). Đừng quên chuẩn bị đồ nhé!",
                            b.getCourtName(), fieldInfo, startStr);
                    createNotification(b.getUserId(), "REMINDER_1H",
                            "Nhắc nhở lịch đấu (còn 1 giờ)", body, b.getId(), dedupKey);
                }
            } catch (Exception e) {
                log.warn("Cannot parse timeRange/date for booking {}: {}", b.getId(), e.getMessage());
            }
        }
    }

    /**
     * Quét định kỳ các giải đấu sắp tới để gửi thông báo cho người chơi (idempotent theo từng user & tournament).
     */
    @Scheduled(fixedDelay = 300_000, initialDelay = 15_000)
    @Transactional
    public void scheduleTournamentNotifications() {
        if (tournamentRepository == null || userRepository == null) return;
        LocalDateTime now = LocalDateTime.now(clock);
        List<Tournament> upcoming = tournamentRepository.findUpcomingTournaments(now);
        if (upcoming == null || upcoming.isEmpty()) return;
        for (Tournament t : upcoming) {
            notifyTournamentForAllUsers(t);
        }
    }

    private LocalDate parseBookingDate(String dateLabel) {
        if (dateLabel == null || dateLabel.isBlank()) return null;
        Matcher ddmmyyyy = DD_MM_YYYY.matcher(dateLabel);
        if (ddmmyyyy.find()) {
            try {
                return LocalDate.parse(ddmmyyyy.group(1), DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            } catch (Exception ignored) {}
        }
        Matcher yyyymmdd = YYYY_MM_DD.matcher(dateLabel);
        if (yyyymmdd.find()) {
            try {
                return LocalDate.parse(yyyymmdd.group(1));
            } catch (Exception ignored) {}
        }
        return null;
    }

    private LocalTime parseStartTime(String timeRange) {
        if (timeRange == null || timeRange.isBlank()) return null;
        String firstSlot = timeRange.split(",")[0].trim();
        Matcher m = HH_MM.matcher(firstSlot);
        if (!m.find()) return null;
        String raw = m.group(1);
        if (raw.length() == 4) raw = "0" + raw;
        return LocalTime.parse(raw, DateTimeFormatter.ofPattern("HH:mm"));
    }
}
