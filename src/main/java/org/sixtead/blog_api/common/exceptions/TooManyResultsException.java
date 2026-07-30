package org.sixtead.blog_api.common.exceptions;

public class TooManyResultsException extends RuntimeException {
  public TooManyResultsException(int size) {
    super("Expected 0 or 1 rows, but was " + size);
  }
}
