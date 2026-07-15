package org.sixtead.blog_api.domains.health;

import static org.assertj.core.api.Assertions.assertThat;

import io.vertx.core.Vertx;
import io.vertx.core.http.HttpMethod;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.client.WebClient;
import io.vertx.junit5.VertxTestContext;
import org.junit.jupiter.api.Test;
import org.sixtead.blog_api.BaseMainVerticleTest;

public class HealthEndpointTest extends BaseMainVerticleTest {
  @Test
  void health_endpoint(Vertx vertx, VertxTestContext testContext) throws Throwable {
    client = WebClient.create(vertx);

    client
        .request(HttpMethod.GET, 8888, "localhost", "/health")
        .send()
        .onComplete(
            testContext.succeeding(
                res ->
                    testContext.verify(
                        () -> {
                          assertThat(res.statusCode()).isEqualTo(200);
                          assertThat(res.bodyAsJsonObject())
                              .isEqualTo(JsonObject.of("status", "UP"));
                          testContext.completeNow();
                        })));
  }
}
