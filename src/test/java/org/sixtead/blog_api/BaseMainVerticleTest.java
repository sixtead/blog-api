package org.sixtead.blog_api;

import com.github.dockerjava.api.model.PortBinding;
import io.vertx.core.Vertx;
import io.vertx.ext.web.client.WebClient;
import io.vertx.junit5.VertxExtension;
import io.vertx.junit5.VertxTestContext;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

@ExtendWith(VertxExtension.class)
@Timeout(value = 2, unit = TimeUnit.SECONDS)
public abstract class BaseMainVerticleTest {
  protected static WebClient client;

  static PostgreSQLContainer CONTAINER;

  static {
    CONTAINER =
        new PostgreSQLContainer(DockerImageName.parse("postgres:18-alpine"))
            .withDatabaseName("blog-api")
            .withUsername("blog-api-user")
            .withPassword("blog-api-password")
            .withReuse(true)
            .withCreateContainerCmdModifier(
                createContainerCmd ->
                    createContainerCmd
                        .getHostConfig()
                        .withPortBindings(PortBinding.parse("15432:5432")));
    CONTAINER.start();
  }

  @BeforeAll
  static void setup(Vertx vertx, VertxTestContext testContext) {
    client = WebClient.create(vertx);

    vertx
        .deployVerticle(new MainVerticle())
        .onComplete(testContext.succeeding(id -> testContext.completeNow()));
  }

  @BeforeEach
  void deploy_verticle(Vertx vertx, VertxTestContext testContext) {
    testContext.completeNow();
  }
}
