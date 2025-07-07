package sn.clombe.reservation.domain;

import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;

public class CoordonneesTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static Coordonnees getCoordonneesSample1() {
        return new Coordonnees().id(1L);
    }

    public static Coordonnees getCoordonneesSample2() {
        return new Coordonnees().id(2L);
    }

    public static Coordonnees getCoordonneesRandomSampleGenerator() {
        return new Coordonnees().id(longCount.incrementAndGet());
    }
}
