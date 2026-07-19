package org.sixtead.blog_api.domains.post;

import io.vertx.core.Handler;
import io.vertx.ext.web.RoutingContext;
import java.util.UUID;
import java.util.regex.Pattern;
import org.sixtead.blog_api.common.Regex;
import org.sixtead.blog_api.domains.post.models.PostId;

public class GetPostHandler implements Handler<RoutingContext> {
  public static final String ID = "postId";
  private final PostsService postsService;

  public GetPostHandler(PostsService postsService) {
    this.postsService = postsService;
  }

  @Override
  public void handle(RoutingContext event) {
    String id = event.pathParam(ID);

    if (Pattern.compile(Regex.UUID).matcher(id).matches()) {
      var postId = new PostId(UUID.fromString(id));

      postsService
          .getPost(postId)
          .onSuccess(
              post -> {
                if (post == null) {
                  event.response().setStatusCode(404).end();
                } else {
                  event.response().setStatusCode(200).end(post.toJson().toBuffer());
                }
              })
          .onFailure(event::fail);
    } else {
      event.response().setStatusCode(404).end();
    }
  }
}
