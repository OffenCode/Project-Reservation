package sn.clombe.vehicule.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class VehiculeTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static Vehicule getVehiculeSample1() {
        return new Vehicule().id(1L).matricule("matricule1").marque("marque1").annee(1).proprietaireId(1L);
    }

    public static Vehicule getVehiculeSample2() {
        return new Vehicule().id(2L).matricule("matricule2").marque("marque2").annee(2).proprietaireId(2L);
    }

    public static Vehicule getVehiculeRandomSampleGenerator() {
        return new Vehicule()
            .id(longCount.incrementAndGet())
            .matricule(UUID.randomUUID().toString())
            .marque(UUID.randomUUID().toString())
            .annee(intCount.incrementAndGet())
            .proprietaireId(longCount.incrementAndGet());
    }
}
