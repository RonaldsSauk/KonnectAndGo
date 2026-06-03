package be.kdg.konnectandgo.service;

import be.kdg.konnectandgo.domain.Event;
import be.kdg.konnectandgo.domain.EventType;
import be.kdg.konnectandgo.domain.TransportType;
import be.kdg.konnectandgo.domain.TravelGroup;
import be.kdg.konnectandgo.domain.User;
import be.kdg.konnectandgo.repository.TravelGroupRepository;
import be.kdg.konnectandgo.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AnalyticsService {

    private static final double CAR_BASELINE_CO2_PER_KM = 0.21;
    private static final double FALLBACK_TRIP_KM = 10.0;

    private final UserRepository userRepository;
    private final TravelGroupRepository travelGroupRepository;

    public AnalyticsService(UserRepository userRepository, TravelGroupRepository travelGroupRepository) {
        this.userRepository = userRepository;
        this.travelGroupRepository = travelGroupRepository;
    }

    @Transactional(readOnly = true)
    public UserStats buildUserStats(User user) {
        Long userId = user.getUserId();
        List<TravelGroup> created = travelGroupRepository.findByHostUserId(userId);
        List<TravelGroup> joined = travelGroupRepository.findJoinedByUserId(userId);

        List<TravelGroup> all = new ArrayList<>(created.size() + joined.size());
        all.addAll(created);
        all.addAll(joined);

        List<TravelGroup> countable = all.stream()
                .filter(g -> shouldCountForUser(g, userId))
                .collect(Collectors.toList());

        double totalCo2 = countable.stream().mapToDouble(this::co2SavedForTrip).sum();

        long accountAgeDays = 0;
        if (user.getCreatedAt() != null) {
            accountAgeDays = ChronoUnit.DAYS.between(
                    user.getCreatedAt().atZone(ZoneId.systemDefault()).toLocalDate(),
                    LocalDate.now());
            if (accountAgeDays < 0) accountAgeDays = 0;
        }

        return new UserStats(
                created.size(),
                joined.size(),
                totalCo2,
                accountAgeDays,
                co2SavedLastSixMonths(countable)
        );
    }

    private boolean shouldCountForUser(TravelGroup g, Long userId) {
        if (!g.isFinished()) return true;
        if (g.getMembers() == null) return false;
        return g.getMembers().stream()
                .filter(m -> m.getUser().getUserId().equals(userId))
                .findFirst()
                .map(m -> Boolean.TRUE.equals(m.getConfirmed()))
                .orElse(false);
    }

    private double co2SavedForTrip(TravelGroup g) {
        if (g.getTransportType() == null) return 0.0;
        double km = g.getDistanceKm() != null && g.getDistanceKm() > 0
                ? g.getDistanceKm() : FALLBACK_TRIP_KM;
        int size = g.getMembers() == null ? 1 : Math.max(g.getMembers().size(), 1);

        boolean isZeroEmission = g.getTransportType() == TransportType.WALK
                              || g.getTransportType() == TransportType.BICYCLE;

        // For zero-emission transports, use actual value (even if 0)
        // For others, default to petrol baseline if not set
        double actualCo2 = (isZeroEmission || g.getCo2Usage() > 0)
            ? g.getCo2Usage()
            : CAR_BASELINE_CO2_PER_KM;

        if (g.getTransportType() == TransportType.CAR) {
            // N solo petrol cars vs 1 vehicle (type-specific emission)
            return km * (size * CAR_BASELINE_CO2_PER_KM - actualCo2);
        }
        // Each person saved a solo petrol car minus the actual per-person emission
        double saving = Math.max(CAR_BASELINE_CO2_PER_KM - actualCo2, 0.0);
        return saving * km * size;
    }

    private Map<String, Double> co2SavedLastSixMonths(List<TravelGroup> trips) {
        Map<YearMonth, Double> byMonth = new LinkedHashMap<>();
        YearMonth now = YearMonth.now();
        for (int i = 5; i >= 0; i--) {
            byMonth.put(now.minusMonths(i), 0.0);
        }

        for (TravelGroup g : trips) {
            Instant created = g.getCreatedAt();
            if (created == null) continue;
            YearMonth ym = YearMonth.from(created.atZone(ZoneId.systemDefault()).toLocalDate());
            if (byMonth.containsKey(ym)) {
                byMonth.merge(ym, co2SavedForTrip(g), Double::sum);
            }
        }

        Map<String, Double> result = new LinkedHashMap<>();
        for (Map.Entry<YearMonth, Double> e : byMonth.entrySet()) {
            result.put(e.getKey().getMonth().name().substring(0, 1)
                            + e.getKey().getMonth().name().substring(1).toLowerCase(),
                    Math.round(e.getValue() * 100.0) / 100.0);
        }
        return result;
    }

    public record UserStats(
            int tripsCreated,
            int tripsTaken,
            double totalCo2Saved,
            long accountAgeDays,
            Map<String, Double> co2ByMonth
    ) {
        public int totalTrips() {
            return tripsCreated + tripsTaken;
        }
    }

    @Transactional(readOnly = true)
    public AdminStats buildAdminStats() {
        List<TravelGroup> all = travelGroupRepository.findAllWithDetails();

        return new AdminStats(
                globalCo2ByMonth(all),
                globalCo2ByDay(all),
                globalCo2ByQuarter(all),
                transportDistribution(all),
                averageGroupSize(all),
                activityPopularity(all)
        );
    }

    private Map<String, Double> globalCo2ByMonth(List<TravelGroup> groups) {
        Map<YearMonth, Double> buckets = new LinkedHashMap<>();
        YearMonth now = YearMonth.now();
        for (int i = 5; i >= 0; i--) buckets.put(now.minusMonths(i), 0.0);

        for (TravelGroup g : groups) {
            if (g.getCreatedAt() == null) continue;
            YearMonth ym = YearMonth.from(g.getCreatedAt().atZone(ZoneId.systemDefault()));
            if (buckets.containsKey(ym)) buckets.merge(ym, co2SavedForTrip(g), Double::sum);
        }

        Map<String, Double> result = new LinkedHashMap<>();
        buckets.forEach((ym, v) -> result.put(monthLabel(ym), round2(v)));
        return result;
    }

    private Map<String, Double> globalCo2ByDay(List<TravelGroup> groups) {
        Map<LocalDate, Double> buckets = new LinkedHashMap<>();
        LocalDate today = LocalDate.now();
        for (int i = 29; i >= 0; i--) buckets.put(today.minusDays(i), 0.0);

        for (TravelGroup g : groups) {
            if (g.getCreatedAt() == null) continue;
            LocalDate d = g.getCreatedAt().atZone(ZoneId.systemDefault()).toLocalDate();
            if (buckets.containsKey(d)) buckets.merge(d, co2SavedForTrip(g), Double::sum);
        }

        Map<String, Double> result = new LinkedHashMap<>();
        buckets.forEach((d, v) -> result.put(d.getDayOfMonth() + "/" + d.getMonthValue(), round2(v)));
        return result;
    }

    private Map<String, Double> globalCo2ByQuarter(List<TravelGroup> groups) {
        record Quarter(int year, int q) {}
        Map<Quarter, Double> buckets = new LinkedHashMap<>();
        LocalDate today = LocalDate.now();
        for (int i = 3; i >= 0; i--) {
            LocalDate d = today.minusMonths((long) i * 3);
            buckets.put(new Quarter(d.getYear(), (d.getMonthValue() - 1) / 3 + 1), 0.0);
        }

        for (TravelGroup g : groups) {
            if (g.getCreatedAt() == null) continue;
            LocalDate d = g.getCreatedAt().atZone(ZoneId.systemDefault()).toLocalDate();
            Quarter q = new Quarter(d.getYear(), (d.getMonthValue() - 1) / 3 + 1);
            if (buckets.containsKey(q)) buckets.merge(q, co2SavedForTrip(g), Double::sum);
        }

        Map<String, Double> result = new LinkedHashMap<>();
        buckets.forEach((q, v) -> result.put("Q" + q.q() + " " + q.year(), round2(v)));
        return result;
    }

    private Map<String, Long> transportDistribution(List<TravelGroup> groups) {
        Map<String, Long> dist = new LinkedHashMap<>();
        for (TransportType t : TransportType.values()) dist.put(label(t), 0L);
        groups.stream()
                .filter(g -> g.getTransportType() != null)
                .forEach(g -> dist.merge(label(g.getTransportType()), 1L, Long::sum));
        dist.entrySet().removeIf(e -> e.getValue() == 0);
        return dist;
    }

    private double averageGroupSize(List<TravelGroup> groups) {
        if (groups.isEmpty()) return 0.0;
        double avg = groups.stream()
                .mapToInt(g -> g.getMembers() == null ? 0 : g.getMembers().size())
                .average().orElse(0.0);
        return round2(avg);
    }

    private List<EventPopularity> activityPopularity(List<TravelGroup> groups) {
        Map<Event, Long> counts = new LinkedHashMap<>();
        for (TravelGroup g : groups) {
            Event e = g.getStartEvent() != null ? g.getStartEvent() : g.getDestEvent();
            if (e == null) continue;
            long members = g.getMembers() == null ? 0 : g.getMembers().size();
            counts.merge(e, members, Long::sum);
        }
        return counts.entrySet().stream()
                .sorted(Map.Entry.<Event, Long>comparingByValue().reversed())
                .map(en -> new EventPopularity(
                        en.getKey().getDescription() != null ? en.getKey().getDescription() :
                                (en.getKey().getLocation() != null ? en.getKey().getLocation().getAddress() : "Unknown"),
                        en.getValue(),
                        en.getKey().getEventType()))
                .collect(Collectors.toList());
    }

    private String monthLabel(YearMonth ym) {
        String name = ym.getMonth().name();
        return name.charAt(0) + name.substring(1).toLowerCase();
    }

    private String label(TransportType t) {
        return switch (t) {
            case CAR -> "Car";
            case BUS -> "Bus";
            case TRAM -> "Tram";
            case TRAIN -> "Train";
            case BICYCLE -> "Bicycle";
            case WALK -> "Walk";
        };
    }

    private double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }

    public record AdminStats(
            Map<String, Double> co2ByMonth,
            Map<String, Double> co2ByDay,
            Map<String, Double> co2ByQuarter,
            Map<String, Long> transportDistribution,
            double averageGroupSize,
            List<EventPopularity> activityPopularity
    ) {}

    public record EventPopularity(String name, long memberCount, EventType eventType) {}
}
