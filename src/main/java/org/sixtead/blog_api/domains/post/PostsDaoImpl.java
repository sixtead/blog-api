package org.sixtead.blog_api.domains.post;

import io.vertx.core.Future;
import io.vertx.sqlclient.Pool;
import io.vertx.sqlclient.SqlResult;
import io.vertx.sqlclient.Tuple;
import java.util.List;
import java.util.stream.Collectors;
import org.sixtead.blog_api.common.expectations.OneRowAffectedExpectation;
import org.sixtead.blog_api.common.expectations.RowSetZeroOrOneSizeExpectation;
import org.sixtead.blog_api.domains.post.models.Post;
import org.sixtead.blog_api.domains.post.models.PostId;

public class PostsDaoImpl implements PostsDao {
  private final Pool pool;

  public PostsDaoImpl(Pool pool) {
    this.pool = pool;
  }

  @Override
  public Future<Post> createPost(Post post) {
    return pool.preparedQuery("INSERT INTO posts(id, title, content) VALUES ($1, $2, $3)")
        .execute(Tuple.of(post.getId(), post.getTitle(), post.getContent()))
        .expecting(new OneRowAffectedExpectation())
        .map(post);
  }

  @Override
  public Future<List<Post>> getAllPosts() {
    return pool.query("SELECT id, title, content FROM posts ORDER BY title")
        .collecting(Collectors.mapping(Post.ROW_MAPPER, Collectors.toList()))
        .execute()
        .map(SqlResult::value);
  }

  @Override
  public Future<Post> getPost(PostId postId) {
    return pool.preparedQuery("SELECT id, title, content FROM posts WHERE id=$1")
        .execute(Tuple.of(postId.getId()))
        .expecting(new RowSetZeroOrOneSizeExpectation<>())
        .map(rows -> rows.stream().map(Post.ROW_MAPPER).findFirst().orElse(null));
  }
}
