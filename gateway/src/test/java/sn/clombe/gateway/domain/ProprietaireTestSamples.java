package sn.clombe.gateway.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class ProprietaireTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static Proprietaire getProprietaireSample1() {
        return new Proprietaire().id(1L).ninea("ninea1").adresse("adresse1").telephone("telephone1");
    }

    public static Proprietaire getProprietaireSample2() {
        return new Proprietaire().id(2L).ninea("ninea2").adresse("adresse2").telephone("telephone2");
    }

    public static Proprietaire getProprietaireRandomSampleGenerator() {
        return new Proprietaire()
            .id(longCount.incrementAndGet())
            .ninea(UUID.randomUUID().toString())
            .adresse(UUID.randomUUID().toString())
            .telephone(UUID.randomUUID().toString());
    }
}
