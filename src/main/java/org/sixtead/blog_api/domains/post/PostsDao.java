package org.sixtead.blog_api.domains.post;

import io.vertx.codegen.annotations.ProxyGen;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.sqlclient.Pool;
import java.util.List;
import org.jspecify.annotations.Nullable;
import org.sixtead.blog_api.domains.post.models.Post;
import org.sixtead.blog_api.domains.post.models.PostId;

@ProxyGen
public interface PostsDao {
  String ADDRESS = "posts-dao";

  static PostsDao create(Pool pool) {
    return new PostsDaoImpl(pool);
  }

  static PostsDao createProxy(Vertx vertx, String address) {
    return new PostsDaoVertxEBProxy(vertx, address);
  }

  Future<Post> createPost(Post post);

  Future<List<Post>> getAllPosts();

  Future<@Nullable Post> getPost(PostId postId);
}
