package org.sixtead.blog_api.app.database;

import io.vertx.core.Future;
import io.vertx.core.VerticleBase;
import org.flywaydb.core.Flyway;

public class FlywayVerticle extends VerticleBase {
  @Override
  public Future<?> start() throws Exception {
    var executor = vertx.createSharedWorkerExecutor("app-starting-worker-pool");

    return executor
        .executeBlocking(
            () -> {
              var flyway =
                  Flyway.configure()
                      .dataSource(
                          String.format(
                              "jdbc:postgresql://%s:%d/%s",
                              config().getString("pg.connection.host"),
                              config().getInteger("pg.connection.port"),
                              config().getString("pg.connection.database")),
                          config().getString("pg.connection.user"),
                          config().getString("pg.connection.password"))
                      .load();

              return flyway.migrate();
            })
        .compose(
            result -> {
              if (result.success) {
                return Future.succeededFuture();
              } else {
                return Future.failedFuture(result.exceptionObject);
              }
            });
  }
}
