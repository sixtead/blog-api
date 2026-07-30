package org.sixtead.blog_api.app.rest;

import io.vertx.core.Future;
import io.vertx.core.VerticleBase;
import io.vertx.core.http.HttpServer;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.Router;
import io.vertx.ext.web.handler.BodyHandler;
import io.vertx.ext.web.handler.LoggerHandler;
import io.vertx.ext.web.validation.builder.Bodies;
import io.vertx.ext.web.validation.builder.ValidationHandlerBuilder;
import io.vertx.json.schema.Draft;
import io.vertx.json.schema.JsonSchemaOptions;
import io.vertx.json.schema.SchemaRepository;
import io.vertx.serviceproxy.ServiceProxyBuilder;
import org.sixtead.blog_api.domains.post.CreatePostHandler;
import org.sixtead.blog_api.domains.post.GetAllPostsHandler;
import org.sixtead.blog_api.domains.post.GetPostHandler;
import org.sixtead.blog_api.domains.post.PostsService;
import org.sixtead.blog_api.domains.post.models.CreatePostPayload;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class WebVerticle extends VerticleBase {
  private HttpServer httpServer;
  private final Logger logger = LoggerFactory.getLogger(WebVerticle.class);

  @Override
  public Future<?> start() throws Exception {
    httpServer = vertx.createHttpServer();
    var router = Router.router(vertx);
    var port = this.config().getInteger("http.port");
    var schemaRepository =
        SchemaRepository.create(
            new JsonSchemaOptions()
                .setBaseUri("http://localhost:" + port + "/")
                .setDraft(Draft.DRAFT202012));

    var postsService =
        new ServiceProxyBuilder(vertx).setAddress(PostsService.ADDRESS).build(PostsService.class);

    router.route().handler(LoggerHandler.create());

    router.get("/health").respond(_ -> Future.succeededFuture(JsonObject.of("status", "UP")));

    router
        .post("/posts")
        .consumes("application/json")
        .handler(BodyHandler.create())
        .handler(
            ValidationHandlerBuilder.create(schemaRepository)
                .body(Bodies.json(CreatePostPayload.jsonSchema()))
                .build())
        .handler(new CreatePostHandler(postsService));

    router.get("/posts").handler(new GetAllPostsHandler(postsService));

    router
        .get(String.format("/posts/:%s", GetPostHandler.ID))
        .handler(new GetPostHandler(postsService));

    return httpServer
        .requestHandler(router)
        .listen(port)
        .onSuccess(http -> logger.info("HTTP server started on port {}", http.actualPort()));
  }

  @Override
  public Future<?> stop() throws Exception {
    return httpServer.close();
  }
}
