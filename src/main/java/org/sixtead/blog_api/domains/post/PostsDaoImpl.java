package org.sixtead.blog_api.domains.post;

import io.vertx.core.Future;
import io.vertx.sqlclient.Pool;
import io.vertx.sqlclient.Tuple;
import java.util.List;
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
        .compose(
            rows -> {
              if (rows.rowCount() == 1) {
                return Future.succeededFuture(post);
              } else {
                return Future.failedFuture(new RuntimeException("Insert failed"));
              }
            });
  }

  @Override
  public Future<List<Post>> getAllPosts() {
    return pool.query("SELECT id, title, content FROM posts")
        .execute()
        .map(
            rows ->
                rows.stream()
                    .map(row -> new Post(row.getUUID(0), row.getString(1), row.getString(2)))
                    .toList());
  }

  @Override
  public Future<Post> getPost(PostId postId) {
    return pool.preparedQuery("SELECT id, title, content FROM posts WHERE id=$1")
        .execute(Tuple.of(postId.getId()))
        .compose(
            rows -> {
              if (rows.size() > 1) {
                return Future.failedFuture(new RuntimeException("More than 1 result"));
              } else {
                return rows.stream()
                    .map(
                        row ->
                            Future.succeededFuture(
                                new Post(row.getUUID(0), row.getString(1), row.getString(2))))
                    .findFirst()
                    .orElse(Future.succeededFuture());
              }
            });
  }
}
