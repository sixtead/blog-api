package org.sixtead.blog_api.common.expectations;

import io.vertx.core.Expectation;
import io.vertx.sqlclient.RowSet;
import org.sixtead.blog_api.common.exceptions.TooManyResultsException;

public class RowSetZeroOrOneSizeExpectation<T> implements Expectation<RowSet<T>> {
  @Override
  public Throwable describe(RowSet<T> value) {
    return new TooManyResultsException(value.size());
  }

  @Override
  public boolean test(RowSet<T> value) {
    return value.size() == 0 || value.size() == 1;
  }
}
