package be.kdg.konnectandgo.service;

import be.kdg.konnectandgo.domain.*;
import be.kdg.konnectandgo.repository.TravelGroupRepository;
import be.kdg.konnectandgo.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

@ExtendWith(MockitoExtension.class)
class AnalyticsServiceTest {

    private static final double BASELINE = 0.21;
    private static final double DELTA    = 0.001;

    @Mock private UserRepository userRepository;
    @Mock private TravelGroupRepository travelGroupRepository;

    private AnalyticsService service;

    @BeforeEach
    void setUp() {
        service = new AnalyticsService(userRepository, travelGroupRepository);
    }

    private TravelGroup group(TransportType transport, VehicleType vehicle, double km, int memberCount) {
        TravelGroup g = new TravelGroup();
        g.setTransportType(transport);
        g.setVehicleType(vehicle);
        g.setDistanceKm(km);
        List<TravelGroupMember> members = new java.util.ArrayList<>();
        for (int i = 0; i < memberCount; i++) members.add(new TravelGroupMember());
        g.setMembers(members);
        return g;
    }

    @Test
    void carPetrolDiesel_singleMember_savesNothing() {
        TravelGroup g = group(TransportType.CAR, VehicleType.PETROL_DIESEL, 10.0, 1);
        assertThat(service.co2SavedForTrip(g)).isCloseTo(0.0, within(DELTA));
    }

    @Test
    void carPetrolDiesel_twoMembers_savesOneCarEquivalent() {
        TravelGroup g = group(TransportType.CAR, VehicleType.PETROL_DIESEL, 10.0, 2);
        assertThat(service.co2SavedForTrip(g)).isCloseTo(2.1, within(DELTA));
    }

    @Test
    void carHybrid_twoMembers_savesMore() {
        TravelGroup g = group(TransportType.CAR, VehicleType.HYBRID, 10.0, 2);
        assertThat(service.co2SavedForTrip(g)).isCloseTo(3.0, within(DELTA));
    }

    @Test
    void carElectric_twoMembers_savesEvenMore() {
        TravelGroup g = group(TransportType.CAR, VehicleType.ELECTRIC, 10.0, 2);
        assertThat(service.co2SavedForTrip(g)).isCloseTo(3.7, within(DELTA));
    }

    @Test
    void carElectric_savesMoreThanHybrid_savesMoreThanPetrol() {
        TravelGroup petrol   = group(TransportType.CAR, VehicleType.PETROL_DIESEL, 10.0, 3);
        TravelGroup hybrid   = group(TransportType.CAR, VehicleType.HYBRID,        10.0, 3);
        TravelGroup electric = group(TransportType.CAR, VehicleType.ELECTRIC,      10.0, 3);

        double savedPetrol   = service.co2SavedForTrip(petrol);
        double savedHybrid   = service.co2SavedForTrip(hybrid);
        double savedElectric = service.co2SavedForTrip(electric);

        assertThat(savedElectric).isGreaterThan(savedHybrid);
        assertThat(savedHybrid).isGreaterThan(savedPetrol);
    }

    @Test
    void busPetrolDiesel_savesNothing() {
        TravelGroup g = group(TransportType.BUS, VehicleType.PETROL_DIESEL, 10.0, 3);
        assertThat(service.co2SavedForTrip(g)).isCloseTo(0.0, within(DELTA));
    }

    @Test
    void busElectric_savesCorrectly() {
        TravelGroup g = group(TransportType.BUS, VehicleType.ELECTRIC, 10.0, 3);
        assertThat(service.co2SavedForTrip(g)).isCloseTo(4.8, within(DELTA));
    }

    @Test
    void tramElectric_savesCorrectly() {
        TravelGroup g = group(TransportType.TRAM, VehicleType.ELECTRIC, 8.0, 2);
        assertThat(service.co2SavedForTrip(g)).isCloseTo(2.56, within(DELTA));
    }

    @Test
    void trainHybrid_savesCorrectly() {
        TravelGroup g = group(TransportType.TRAIN, VehicleType.HYBRID, 20.0, 3);
        assertThat(service.co2SavedForTrip(g)).isCloseTo(5.4, within(DELTA));
    }

    @Test
    void bicycle_alwaysFullBaselineSaving() {
        TravelGroup g = group(TransportType.BICYCLE, VehicleType.ELECTRIC, 10.0, 2);
        assertThat(service.co2SavedForTrip(g)).isCloseTo(4.2, within(DELTA));
    }

    @Test
    void walk_alwaysFullBaselineSaving() {
        TravelGroup g = group(TransportType.WALK, VehicleType.PETROL_DIESEL, 5.0, 1);
        assertThat(service.co2SavedForTrip(g)).isCloseTo(1.05, within(DELTA));
    }

    @Test
    void bicycle_vehicleTypeDoesNotChangeResult() {
        TravelGroup electric = group(TransportType.BICYCLE, VehicleType.ELECTRIC, 10.0, 2);
        TravelGroup petrol   = group(TransportType.BICYCLE, VehicleType.PETROL_DIESEL, 10.0, 2);
        assertThat(service.co2SavedForTrip(electric))
                .isCloseTo(service.co2SavedForTrip(petrol), within(DELTA));
    }

    @Test
    void noVehicleType_fallsBackToCo2Usage() {
        TravelGroup g = group(TransportType.BUS, null, 10.0, 2);
        g.setCo2Usage(0.089);
        assertThat(service.co2SavedForTrip(g)).isCloseTo(2.42, within(DELTA));
    }
}
