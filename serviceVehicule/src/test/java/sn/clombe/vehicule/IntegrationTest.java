package sn.clombe.vehicule;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.boot.test.context.SpringBootTest;
import sn.clombe.vehicule.config.AsyncSyncConfiguration;
import sn.clombe.vehicule.config.EmbeddedKafka;
import sn.clombe.vehicule.config.EmbeddedSQL;
import sn.clombe.vehicule.config.JacksonConfiguration;
import sn.clombe.vehicule.config.TestSecurityConfiguration;

/**
 * Base composite annotation for integration tests.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SpringBootTest(
    classes = { ServiceVehiculeApp.class, JacksonConfiguration.class, AsyncSyncConfiguration.class, TestSecurityConfiguration.class }
)
@EmbeddedSQL
@EmbeddedKafka
public @interface IntegrationTest {
}
