package sn.clombe.vehicule.domain;

import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class CamionTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static Camion getCamionSample1() {
        return new Camion().id(1L).nbEssieux(1).longueur(1).hauteur(1);
    }

    public static Camion getCamionSample2() {
        return new Camion().id(2L).nbEssieux(2).longueur(2).hauteur(2);
    }

    public static Camion getCamionRandomSampleGenerator() {
        return new Camion()
            .id(longCount.incrementAndGet())
            .nbEssieux(intCount.incrementAndGet())
            .longueur(intCount.incrementAndGet())
            .hauteur(intCount.incrementAndGet());
    }
}
