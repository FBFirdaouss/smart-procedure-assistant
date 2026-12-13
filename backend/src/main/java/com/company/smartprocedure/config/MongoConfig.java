package com.company.smartprocedure.config;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.SimpleMongoClientDatabaseFactory;

/**
 * Configuration MongoDB — profil `prod` uniquement (non utilisé pour l'instant,
 * le mode local par défaut utilise H2 en fichier, sans Docker).
 * Activer avec : SPRING_PROFILES_ACTIVE=prod (MongoDB local ou futur Docker).
 */
@Configuration
@Profile("prod")
public class MongoConfig {

    @Bean
    public MongoClient mongoClient(@Value("${spring.data.mongodb.uri:mongodb://localhost:27017/assistant}") String uri) {
        return MongoClients.create(uri);
    }

    @Bean
    public MongoTemplate mongoTemplate(@Value("${spring.data.mongodb.uri:mongodb://localhost:27017/assistant}") String uri) {
        return new MongoTemplate(new SimpleMongoClientDatabaseFactory(uri));
    }
}
