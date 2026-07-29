package org.sixtead.blog_api.domains.post;

import static org.assertj.core.api.Assertions.assertThat;

import io.vertx.core.CompositeFuture;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.http.HttpMethod;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.client.HttpResponse;
import io.vertx.junit5.VertxTestContext;
import java.util.Comparator;
import java.util.List;
import org.apache.commons.lang3.RandomStringUtils;
import org.junit.jupiter.api.Test;
import org.sixtead.blog_api.BaseMainVerticleTest;
import org.sixtead.blog_api.domains.post.models.Post;

public class MultiplePostsEndpointTest extends BaseMainVerticleTest {

  @Test
  void a00_empty_list(Vertx vertx, VertxTestContext testContext) throws Throwable {
    client
        .request(HttpMethod.GET, 8888, "localhost", "/posts")
        .send()
        .onComplete(
            testContext.succeeding(
                response ->
                    testContext.verify(
                        () -> {
                          assertThat(response.statusCode()).isEqualTo(200);
                          assertThat(response.bodyAsJsonArray()).isEqualTo(JsonArray.of());
                          testContext.completeNow();
                        })));
  }

  @Test
  void a01_all_posts(Vertx vertx, VertxTestContext testContext) throws Throwable {
    Future.all(createPost(), createPost())
        .map(CompositeFuture::<Post>list)
        .compose(
            posts ->
                Future.all(
                    Future.succeededFuture(posts),
                    client
                        .request(HttpMethod.GET, 8888, "localhost", "/posts")
                        .send()
                        .map(HttpResponse::bodyAsJsonArray)))
        .onComplete(
            testContext.succeeding(
                composite ->
                    testContext.verify(
                        () -> {
                          var expectedPosts = composite.<List<Post>>resultAt(0);
                          var actualPosts = composite.<JsonArray>resultAt(1);

                          assertThat(actualPosts)
                              .containsExactlyElementsOf(
                                  new JsonArray(
                                      expectedPosts.stream()
                                          .map(Post::toJson)
                                          .sorted(
                                              Comparator.comparing(json -> json.getString("title")))
                                          .toList()));

                          testContext.completeNow();
                        })));
  }

  private Future<Post> createPost() {
    return client
        .request(HttpMethod.POST, 8888, "localhost", "/posts")
        .sendJsonObject(
            new JsonObject()
                .put("title", RandomStringUtils.insecure().nextAlphabetic(5))
                .put("content", RandomStringUtils.insecure().nextAlphabetic(10)))
        .map(response -> new Post(response.bodyAsJsonObject()));
  }
}
