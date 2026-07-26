package org.sixtead.blog_api.app.config;

import io.vertx.core.json.JsonObject;
import java.math.BigInteger;
import java.util.Arrays;
import java.util.function.Function;
import org.apache.commons.lang3.Validate;

public class ConfigurationValidator implements Function<JsonObject, JsonObject> {
  @Override
  public JsonObject apply(JsonObject config) {
    try {
      validate(config, "http.port", Validations.IS_REQUIRED, Validations.IS_INTEGER);

      validate(config, "pg.connection.host", Validations.IS_REQUIRED);
      validate(config, "pg.connection.port", Validations.IS_REQUIRED, Validations.IS_INTEGER);
      validate(config, "pg.connection.database", Validations.IS_REQUIRED);
      validate(config, "pg.connection.user", Validations.IS_REQUIRED);
      validate(config, "pg.connection.password", Validations.IS_REQUIRED);
    } catch (IllegalArgumentException e) {
      throw new ConfigurationValidationException(e.getMessage());
    }

    return config;
  }

  private void validate(JsonObject config, String property, Validations... validations) {
    Arrays.stream(validations)
        .sorted()
        .forEach(
            validation -> {
              switch (validation) {
                case IS_REQUIRED ->
                    Validate.isTrue(
                        config.containsKey(property), "%s is missing".formatted(property));
                case IS_INTEGER -> {
                  var value = config.getValue(property);
                  if (value != null) {
                    Validate.isInstanceOf(
                        Number.class, value, "%s must be a number".formatted(property));
                    Validate.isInstanceOf(
                        BigInteger.class, value, "%s must be an integer".formatted(property));
                  }
                }
              }
            });
  }

  private enum Validations {
    IS_INTEGER,
    IS_REQUIRED,
  }
}
