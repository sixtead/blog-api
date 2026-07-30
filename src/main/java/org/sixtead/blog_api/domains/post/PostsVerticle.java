package org.sixtead.blog_api.domains.post;

import io.vertx.core.Future;
import io.vertx.core.VerticleBase;
import io.vertx.pgclient.PgBuilder;
import io.vertx.pgclient.PgConnectOptions;
import io.vertx.serviceproxy.ServiceBinder;
import io.vertx.serviceproxy.ServiceProxyBuilder;
import io.vertx.sqlclient.Pool;
import io.vertx.sqlclient.PoolOptions;

public class PostsVerticle extends VerticleBase {
  private Pool pool;

  @Override
  public Future<?> start() throws Exception {
    var connectOptions =
        new PgConnectOptions()
            .setHost(config().getString("pg.connection.host"))
            .setPort(config().getInteger("pg.connection.port"))
            .setDatabase(config().getString("pg.connection.database"))
            .setUser(config().getString("pg.connection.user"))
            .setPassword(config().getString("pg.connection.password"));

    var poolOptions = new PoolOptions().setMaxSize(5);

    pool = PgBuilder.pool().with(poolOptions).connectingTo(connectOptions).using(vertx).build();

    var postsDao =
        new ServiceProxyBuilder(vertx).setAddress(PostsDao.ADDRESS).build(PostsDao.class);

    return Future.all(
        new ServiceBinder(vertx)
            .setAddress(PostsDao.ADDRESS)
            .register(PostsDao.class, new PostsDaoImpl(pool))
            .completion(),
        new ServiceBinder(vertx)
            .setAddress(PostsService.ADDRESS)
            .register(PostsService.class, new PostsServiceImpl(postsDao))
            .completion());
  }

  @Override
  public Future<?> stop() throws Exception {
    return pool.close();
  }
}
