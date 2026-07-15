package org.sixtead.blog_api.domains.health;

import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.Router;

public class HealthRouterFactory {
  public static Router router(Vertx vertx) {
    Router router = Router.router(vertx);

    router.get().respond(_ -> Future.succeededFuture(JsonObject.of("status", "UP")));

    return router;
  }
}
