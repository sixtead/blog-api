package org.sixtead.blog_api.domains.post;

import io.vertx.core.Future;
import io.vertx.core.VerticleBase;
import io.vertx.serviceproxy.ServiceBinder;

public class PostsVerticle extends VerticleBase {
  @Override
  public Future<?> start() throws Exception {
    return Future.all(
        new ServiceBinder(vertx)
            .setAddress(PostsDao.ADDRESS)
            .register(PostsDao.class, new PostsDaoImpl())
            .completion(),
        new ServiceBinder(vertx)
            .setAddress(PostsService.ADDRESS)
            .register(PostsService.class, new PostsServiceImpl(vertx))
            .completion());
  }
}
