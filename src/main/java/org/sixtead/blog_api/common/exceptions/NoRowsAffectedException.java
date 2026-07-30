package org.sixtead.blog_api.common.exceptions;

public class NoRowsAffectedException extends RuntimeException {
  public NoRowsAffectedException() {
    super("No rows were affected");
  }
}
