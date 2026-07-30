package org.sixtead.blog_api.domains.post;

import io.vertx.core.Future;
import java.util.List;
import java.util.UUID;
import org.sixtead.blog_api.domains.post.models.CreatePostPayload;
import org.sixtead.blog_api.domains.post.models.Post;
import org.sixtead.blog_api.domains.post.models.PostId;

public class PostsServiceImpl implements PostsService {
  private final PostsDao dao;

  public PostsServiceImpl(PostsDao dao) {
    this.dao = dao;
  }

  @Override
  public Future<Post> createPost(CreatePostPayload payload) {
    var post = new Post(UUID.randomUUID(), payload.getTitle(), payload.getContent());

    return dao.createPost(post);
  }

  @Override
  public Future<List<Post>> getAllPosts() {
    return dao.getAllPosts();
  }

  @Override
  public Future<Post> getPost(PostId postId) {
    return dao.getPost(postId);
  }
}
