package com.emergency.response_system.controller;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.emergency.response_system.model.Location;
import com.emergency.response_system.model.PanicAlertRecord;
import com.emergency.response_system.repository.LocationRepository;
import com.emergency.response_system.repository.PanicAlertRecordRepository;
import com.emergency.response_system.repository.UserRepository;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private LocationRepository locationRepo;

    @Autowired
    private PanicAlertRecordRepository panicRepo;

    @GetMapping("/summary")
    public AdminSummary getSummary() {
        long totalUsers = userRepo.count();
        long totalPanics = panicRepo.count();

        LocalDateTime recentCutoff = LocalDateTime.now().minus(30, ChronoUnit.MINUTES);
        long activeEmergencies = locationRepo.countByPanicTriggeredTrueAndTriggeredAtAfter(recentCutoff);

        List<PanicAlertRecord> recentPanics = panicRepo.findTop5ByOrderByTriggeredAtDesc();
        List<Location> recentLocationLogs = locationRepo.findTop10ByOrderByTriggeredAtDesc();

        int riskScore = (int) Math.min(100, activeEmergencies * 20 + Math.min(50, totalPanics));
        int nearbyHelpers = computeNearbyHelpers(recentPanics);

        return new AdminSummary(totalUsers, activeEmergencies, totalPanics, riskScore, nearbyHelpers,
                recentPanics.stream().map(PanicEvent::from).collect(Collectors.toList()),
                recentLocationLogs.stream().map(LocationLog::from).collect(Collectors.toList()));
    }

    private int computeNearbyHelpers(List<PanicAlertRecord> recentPanics) {
        if (recentPanics.isEmpty()) {
            return 0;
        }

        PanicAlertRecord latest = recentPanics.get(0);
        List<Location> locations = locationRepo.findAll();
        return (int) locations.stream()
                .filter(loc -> getDistanceKm(latest.getLatitude(), latest.getLongitude(), loc.getLatitude(), loc.getLongitude()) <= 1.0)
                .count();
    }

    private double getDistanceKm(double lat1, double lon1, double lat2, double lon2) {
        double R = 6371;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

    public static record AdminSummary(long totalUsers,
                                       long activeEmergencies,
                                       long totalPanics,
                                       int riskScore,
                                       int nearbyHelpers,
                                       List<PanicEvent> recentPanics,
                                       List<LocationLog> recentLocationLogs) {}

    public static record PanicEvent(long id, double latitude, double longitude, LocalDateTime triggeredAt) {
        static PanicEvent from(PanicAlertRecord record) {
            return new PanicEvent(record.getId(), record.getLatitude(), record.getLongitude(), record.getTriggeredAt());
        }
    }

    public static record LocationLog(long id, double latitude, double longitude, LocalDateTime triggeredAt, boolean panicTriggered) {
        static LocationLog from(Location location) {
            return new LocationLog(location.getId(), location.getLatitude(), location.getLongitude(), location.getTriggeredAt(), location.isPanicTriggered());
        }
    }
}
