package org.sixtead.blog_api.domains.post;

import io.vertx.core.Future;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.sixtead.blog_api.domains.post.models.Post;

public class PostsDaoImpl implements PostsDao {
  private final Map<UUID, Post> posts;

  public PostsDaoImpl() {
    this.posts = new HashMap<>();
  }

  @Override
  public Future<Post> createPost(Post post) {
    posts.put(post.getId(), post);

    return Future.succeededFuture(post);
  }
}
