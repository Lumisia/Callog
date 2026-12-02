package org.example.backend.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.config.EnableMongoAuditing;

@Configuration
@ConditionalOnProperty(name = "custom.mongodb.analysis-enabled", havingValue = "true")
@EnableMongoAuditing
public class MongoConfig {
}
