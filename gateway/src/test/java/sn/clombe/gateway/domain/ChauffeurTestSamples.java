package sn.clombe.gateway.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class ChauffeurTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static Chauffeur getChauffeurSample1() {
        return new Chauffeur().id(1L).numeroPermis("numeroPermis1").adresse("adresse1").telephone("telephone1");
    }

    public static Chauffeur getChauffeurSample2() {
        return new Chauffeur().id(2L).numeroPermis("numeroPermis2").adresse("adresse2").telephone("telephone2");
    }

    public static Chauffeur getChauffeurRandomSampleGenerator() {
        return new Chauffeur()
            .id(longCount.incrementAndGet())
            .numeroPermis(UUID.randomUUID().toString())
            .adresse(UUID.randomUUID().toString())
            .telephone(UUID.randomUUID().toString());
    }
}
