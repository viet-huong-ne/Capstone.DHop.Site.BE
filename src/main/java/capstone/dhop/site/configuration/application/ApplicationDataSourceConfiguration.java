package capstone.dhop.site.configuration.application;

import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.data.mongodb.MongoDatabaseFactory;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.convert.MappingMongoConverter;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@Configuration
@EntityScan({"capstone.dhop.site.model", "capstone.dhop.site.model.nosql"})
@EnableJpaRepositories(basePackages = "capstone.dhop.site.repository")
@EnableMongoRepositories(basePackages = "capstone.dhop.site.repository.nosql")
public class ApplicationDataSourceConfiguration {

    @Bean
    MongoTemplate mongoTemplate(MongoDatabaseFactory factory, MappingMongoConverter converter) {
        return new MongoTemplate(factory, converter);
    }
}
