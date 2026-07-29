package org.sixtead.blog_api.domains.post;

import io.vertx.codegen.annotations.ProxyGen;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import java.util.List;
import org.jspecify.annotations.Nullable;
import org.sixtead.blog_api.domains.post.models.CreatePostPayload;
import org.sixtead.blog_api.domains.post.models.Post;
import org.sixtead.blog_api.domains.post.models.PostId;

@ProxyGen
public interface PostsService {
  String ADDRESS = "posts-service";

  static PostsService create(PostsDao postsDao) {
    return new PostsServiceImpl(postsDao);
  }

  static PostsService createProxy(Vertx vertx, String address) {
    return new PostsServiceVertxEBProxy(vertx, address);
  }

  Future<Post> createPost(CreatePostPayload payload);

  Future<List<Post>> getAllPosts();

  Future<@Nullable Post> getPost(PostId postId);
}
