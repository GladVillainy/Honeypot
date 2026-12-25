package config;

import entites.Connection;
import org.hibernate.cfg.Configuration;

final class EntityRegistry {

    private EntityRegistry() {}

    static void registerEntities(Configuration configuration) {
        //syntax: configuration.addAnnotatedClass(Study.class);
        configuration.addAnnotatedClass(Connection.class);
    }
}