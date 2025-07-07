package sn.clombe.reservation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.boot.test.context.SpringBootTest;
import sn.clombe.reservation.config.AsyncSyncConfiguration;
import sn.clombe.reservation.config.EmbeddedKafka;
import sn.clombe.reservation.config.EmbeddedSQL;
import sn.clombe.reservation.config.JacksonConfiguration;
import sn.clombe.reservation.config.TestSecurityConfiguration;

/**
 * Base composite annotation for integration tests.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SpringBootTest(
    classes = { ServiceReservationApp.class, JacksonConfiguration.class, AsyncSyncConfiguration.class, TestSecurityConfiguration.class }
)
@EmbeddedSQL
@EmbeddedKafka
public @interface IntegrationTest {
}
