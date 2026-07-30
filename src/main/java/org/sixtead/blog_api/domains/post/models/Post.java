package org.sixtead.blog_api.domains.post.models;

import io.vertx.codegen.annotations.DataObject;
import io.vertx.core.json.JsonObject;
import io.vertx.sqlclient.Row;
import java.util.UUID;
import java.util.function.Function;

@DataObject
public class Post {
  public static final Function<Row, Post> ROW_MAPPER =
      row -> new Post(row.getUUID("id"), row.getString("title"), row.getString("content"));
  private final String content;
  private final UUID id;

  private final String title;

  public Post(JsonObject json) {
    this.id = UUID.fromString(json.getString("id"));
    this.title = json.getString("title");
    this.content = json.getString("content");
  }

  public Post(UUID id, String title, String content) {
    this.id = id;
    this.title = title;
    this.content = content;
  }

  public String getContent() {
    return content;
  }

  public UUID getId() {
    return id;
  }

  public String getTitle() {
    return title;
  }

  public JsonObject toJson() {
    return new JsonObject().put("id", id.toString()).put("title", title).put("content", content);
  }
}
