package org.sixtead.blog_api;

import io.vertx.config.ConfigRetriever;
import io.vertx.config.ConfigRetrieverOptions;
import io.vertx.config.ConfigStoreOptions;
import io.vertx.core.DeploymentOptions;
import io.vertx.core.Future;
import io.vertx.core.ThreadingModel;
import io.vertx.core.VerticleBase;
import io.vertx.core.json.JsonObject;
import org.sixtead.blog_api.app.config.ConfigurationValidator;
import org.sixtead.blog_api.app.database.FlywayVerticle;
import org.sixtead.blog_api.app.rest.WebVerticle;
import org.sixtead.blog_api.domains.post.PostsVerticle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MainVerticle extends VerticleBase {
  private final Logger logger = LoggerFactory.getLogger(MainVerticle.class);
  private final JsonObject overriddenConfig;

  public MainVerticle() {
    this.overriddenConfig = null;
  }

  public MainVerticle(JsonObject overriddenConfig) {
    this.overriddenConfig = overriddenConfig;
  }

  @Override
  public Future<?> start() {
    var configRetrieverOptions = new ConfigRetrieverOptions();

    var propertiesFileConfigStore =
        new ConfigStoreOptions()
            .setType("file")
            .setFormat("properties")
            .setConfig(new JsonObject().put("path", "application.properties"));

    configRetrieverOptions.addStore(propertiesFileConfigStore);

    if (overriddenConfig != null) {
      configRetrieverOptions.addStore(
          new ConfigStoreOptions().setType("json").setConfig(overriddenConfig));
    }

    var configRetriever =
        ConfigRetriever.create(vertx, configRetrieverOptions)
            .setConfigurationProcessor(new ConfigurationValidator());

    return configRetriever
        .getConfig()
        .compose(
            config ->
                vertx
                    .deployVerticle(
                        FlywayVerticle::new,
                        new DeploymentOptions()
                            .setConfig(config)
                            .setThreadingModel(ThreadingModel.WORKER)
                            .setWorkerPoolName("flyway-worker-pool"))
                    .compose(flywayDeploymentId -> vertx.undeploy(flywayDeploymentId))
                    .compose(
                        _ ->
                            Future.all(
                                vertx.deployVerticle(
                                    WebVerticle::new, new DeploymentOptions().setConfig(config)),
                                vertx.deployVerticle(
                                    PostsVerticle::new,
                                    new DeploymentOptions().setConfig(config)))))
        .onSuccess(_ -> logger.info("Application started"))
        .onFailure(err -> logger.error("Application failed to start", err));
  }
}
