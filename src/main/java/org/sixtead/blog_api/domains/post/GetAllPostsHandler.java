package org.sixtead.blog_api.domains.post;

import io.vertx.core.Handler;
import io.vertx.core.json.JsonArray;
import io.vertx.ext.web.RoutingContext;
import org.sixtead.blog_api.domains.post.models.Post;

public class GetAllPostsHandler implements Handler<RoutingContext> {
  private final PostsService postsService;

  public GetAllPostsHandler(PostsService postsService) {
    this.postsService = postsService;
  }

  @Override
  public void handle(RoutingContext event) {
    postsService
        .getAllPosts()
        .map(
            posts -> {
              var postsAsJson = posts.stream().map(Post::toJson).toList();
              return new JsonArray(postsAsJson);
            })
        .onSuccess(posts -> event.response().setStatusCode(200).end(posts.toBuffer()))
        .onFailure(event::fail);
  }
}
