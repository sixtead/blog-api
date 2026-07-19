package org.sixtead.blog_api.domains.post;

import static org.assertj.core.api.Assertions.assertThat;

import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.http.HttpHeaders;
import io.vertx.core.http.HttpMethod;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.client.HttpResponse;
import io.vertx.ext.web.client.WebClient;
import io.vertx.junit5.VertxTestContext;
import java.util.Random;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.assertj.core.api.InstanceOfAssertFactories;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullSource;
import org.sixtead.blog_api.BaseMainVerticleTest;
import org.sixtead.blog_api.common.Regex;

public class SinglePostsEndpointTest extends BaseMainVerticleTest {

  static JsonObject VALID_POST =
      new JsonObject().put("title", "My article").put("content", "My content");

  static Stream<Arguments> invalidJsons() {
    return Stream.of(
        Arguments.of(new JsonObject()),
        Arguments.of(VALID_POST.copy().put("title", null)),
        Arguments.of(VALID_POST.copy().put("title", "")),
        Arguments.of(VALID_POST.copy().put("content", null)),
        Arguments.of(VALID_POST.copy().put("content", "")),
        Arguments.of(VALID_POST.copy().put("not-supported-field", "")));
  }

  @Test
  void create_post(Vertx vertx, VertxTestContext testContext) throws Throwable {
    client = WebClient.create(vertx);

    client
        .request(HttpMethod.POST, 8888, "localhost", "/posts")
        .sendJsonObject(VALID_POST)
        .onComplete(
            testContext.succeeding(
                response ->
                    testContext.verify(
                        () -> {
                          assertThat(response.statusCode()).isEqualTo(201);
                          assertThat(response.getHeader(HttpHeaders.LOCATION))
                              .matches(
                                  Pattern.compile(
                                      "http://localhost:8888/posts/%s".formatted(Regex.UUID)));
                          assertThat(response.bodyAsJsonObject())
                              .asInstanceOf(InstanceOfAssertFactories.type(JsonObject.class))
                              .satisfies(
                                  body -> {
                                    assertThat(body.fieldNames())
                                        .containsExactlyInAnyOrder("id", "title", "content");
                                    var bodyCopy = body.copy();
                                    bodyCopy.remove("id");
                                    assertThat(bodyCopy).isEqualTo(VALID_POST);
                                  });

                          testContext.completeNow();
                        })));
  }

  @ParameterizedTest
  @NullSource
  @MethodSource("invalidJsons")
  void create_post_with_invalid_json(JsonObject argument, Vertx vertx, VertxTestContext testContext)
      throws Throwable {
    client = WebClient.create(vertx);

    client
        .request(HttpMethod.POST, 8888, "localhost", "/posts")
        .sendJsonObject(argument)
        .onComplete(
            testContext.succeeding(
                response ->
                    testContext.verify(
                        () -> {
                          assertThat(response.statusCode()).isEqualTo(400);

                          testContext.completeNow();
                        })));
  }

  @Test
  void get_post_200(Vertx vertx, VertxTestContext testContext) throws Throwable {
    client = WebClient.create(vertx);

    client
        .request(HttpMethod.POST, 8888, "localhost", "/posts")
        .sendJsonObject(VALID_POST)
        .compose(
            res -> {
              var post = res.bodyAsJsonObject();

              return Future.all(
                  Future.succeededFuture(post),
                  client
                      .request(HttpMethod.GET, 8888, "localhost", "/posts/" + post.getString("id"))
                      .send());
            })
        .onComplete(
            testContext.succeeding(
                composite ->
                    testContext.verify(
                        () -> {
                          var post = (JsonObject) composite.resultAt(0);
                          var response = (HttpResponse<Buffer>) composite.resultAt(1);

                          assertThat(response.statusCode()).isEqualTo(200);
                          assertThat(response.bodyAsJsonObject()).isEqualTo(post);

                          testContext.completeNow();
                        })));
  }

  @Test
  void get_post_404_not_uuid(Vertx vertx, VertxTestContext testContext) throws Throwable {
    client = WebClient.create(vertx);

    client
        .request(HttpMethod.GET, 8888, "localhost", "/posts/" + new Random().nextInt())
        .send()
        .onComplete(
            testContext.succeeding(
                response ->
                    testContext.verify(
                        () -> {
                          assertThat(response.statusCode()).isEqualTo(404);
                          testContext.completeNow();
                        })));
  }

  @Test
  void get_post_404_uuid(Vertx vertx, VertxTestContext testContext) throws Throwable {
    client = WebClient.create(vertx);

    client
        .request(HttpMethod.GET, 8888, "localhost", "/posts/" + UUID.randomUUID())
        .send()
        .onComplete(
            testContext.succeeding(
                response ->
                    testContext.verify(
                        () -> {
                          assertThat(response.statusCode()).isEqualTo(404);
                          testContext.completeNow();
                        })));
  }
}
