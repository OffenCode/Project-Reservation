package sn.clombe.reservation.domain;

import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class ReservationTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static Reservation getReservationSample1() {
        return new Reservation().id(1L).heureDepart(1).heureArrivee(1).produitId(1L).vehiculeId(1L);
    }

    public static Reservation getReservationSample2() {
        return new Reservation().id(2L).heureDepart(2).heureArrivee(2).produitId(2L).vehiculeId(2L);
    }

    public static Reservation getReservationRandomSampleGenerator() {
        return new Reservation()
            .id(longCount.incrementAndGet())
            .heureDepart(intCount.incrementAndGet())
            .heureArrivee(intCount.incrementAndGet())
            .produitId(longCount.incrementAndGet())
            .vehiculeId(longCount.incrementAndGet());
    }
}
