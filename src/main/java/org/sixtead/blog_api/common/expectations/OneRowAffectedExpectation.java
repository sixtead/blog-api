package org.sixtead.blog_api.common.expectations;

import io.vertx.core.Expectation;
import io.vertx.sqlclient.Row;
import io.vertx.sqlclient.RowSet;
import org.sixtead.blog_api.common.exceptions.NoRowsAffectedException;

public class OneRowAffectedExpectation implements Expectation<RowSet<Row>> {
  @Override
  public Throwable describe(RowSet<Row> value) {
    return new NoRowsAffectedException();
  }

  @Override
  public boolean test(RowSet<Row> value) {
    return value.rowCount() == 1;
  }
}
