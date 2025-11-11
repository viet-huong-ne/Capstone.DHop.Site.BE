package capstone.dhop.site.configuration.application;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.data.mongodb.MongoDatabaseFactory;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.convert.MappingMongoConverter;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@Configuration
@EntityScan({"capstone.dhop.site.model"})
@EnableJpaRepositories(
        basePackages = "capstone.dhop.site.repository",
        excludeFilters =
        @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = org.springframework.data.mongodb.repository.MongoRepository.class))
@EnableMongoRepositories(basePackages = "capstone.dhop.site.repository.nosql")
class ApplicationDataSource {

    @Bean
    MongoTemplate mongoTemplate(MongoDatabaseFactory factory, MappingMongoConverter converter) {
        MongoTemplate mongoTemplate = new MongoTemplate(factory, converter);
        mongoTemplate.indexOps("otp").createIndex(
                new Index().on("expiredAt", Sort.Direction.ASC).expire(0)
        );
        return mongoTemplate;
    }
}
