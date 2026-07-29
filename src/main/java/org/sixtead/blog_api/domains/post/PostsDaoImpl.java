package org.sixtead.blog_api.domains.post;

import io.vertx.core.Future;
import io.vertx.sqlclient.Pool;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.sixtead.blog_api.domains.post.models.Post;
import org.sixtead.blog_api.domains.post.models.PostId;

public class PostsDaoImpl implements PostsDao {
  private final Pool pool;
  private final Map<UUID, Post> posts;

  public PostsDaoImpl(Pool pool) {
    this.pool = pool;
    this.posts = new HashMap<>();
  }

  @Override
  public Future<Post> createPost(Post post) {
    posts.put(post.getId(), post);

    return Future.succeededFuture(post);
  }

  @Override
  public Future<List<Post>> getAllPosts() {
    return Future.succeededFuture(posts.values().stream().toList());
  }

  @Override
  public Future<Post> getPost(PostId postId) {
    return Future.succeededFuture(posts.get(postId.getId()));
  }
}
