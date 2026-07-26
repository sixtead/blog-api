package org.sixtead.blog_api.domains.post.models;

import io.vertx.codegen.annotations.DataObject;
import io.vertx.core.json.JsonObject;
import java.util.UUID;

@DataObject
public class PostId {
  private final UUID id;

  public PostId(JsonObject json) {
    this.id = UUID.fromString(json.getString("id"));
  }

  public PostId(UUID id) {
    this.id = id;
  }

  public UUID getId() {
    return id;
  }

  public JsonObject toJson() {
    return JsonObject.of("id", id.toString());
  }
}
