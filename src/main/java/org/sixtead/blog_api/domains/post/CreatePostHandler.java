package org.sixtead.blog_api.domains.post;

import io.vertx.core.Handler;
import io.vertx.core.http.HttpHeaders;
import io.vertx.ext.web.RoutingContext;
import io.vertx.ext.web.validation.RequestParameters;
import io.vertx.ext.web.validation.ValidationHandler;
import org.sixtead.blog_api.domains.post.models.CreatePostPayload;

public class CreatePostHandler implements Handler<RoutingContext> {
  private final PostsService postsService;

  public CreatePostHandler(PostsService postsService) {
    this.postsService = postsService;
  }

  @Override
  public void handle(RoutingContext event) {
    var requestParameters = (RequestParameters) event.get(ValidationHandler.REQUEST_CONTEXT_KEY);
    var createPostPayload = new CreatePostPayload(requestParameters.body().getJsonObject());

    postsService
        .createPost(createPostPayload)
        .onSuccess(
            post ->
                event
                    .response()
                    .setStatusCode(201)
                    .putHeader(
                        HttpHeaders.LOCATION,
                        event.request().absoluteURI() + "/" + post.getId().toString())
                    .end(post.toJson().toBuffer()))
        .onFailure(event::fail);
  }
}
