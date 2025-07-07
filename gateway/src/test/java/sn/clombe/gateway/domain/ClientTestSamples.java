package sn.clombe.gateway.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class ClientTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static Client getClientSample1() {
        return new Client().id(1L).ninea("ninea1").registreCommerce(1).adresse("adresse1").telephone("telephone1");
    }

    public static Client getClientSample2() {
        return new Client().id(2L).ninea("ninea2").registreCommerce(2).adresse("adresse2").telephone("telephone2");
    }

    public static Client getClientRandomSampleGenerator() {
        return new Client()
            .id(longCount.incrementAndGet())
            .ninea(UUID.randomUUID().toString())
            .registreCommerce(intCount.incrementAndGet())
            .adresse(UUID.randomUUID().toString())
            .telephone(UUID.randomUUID().toString());
    }
}
