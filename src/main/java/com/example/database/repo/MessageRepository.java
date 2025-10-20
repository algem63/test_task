package com.example.database.repo;

import com.example.database.entities.Message;
import jakarta.persistence.EntityTransaction;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class MessageRepository {

    private final SessionFactory sessionFactory;

    public MessageRepository() {
        this.sessionFactory = createSessionFactory();
    }

    private SessionFactory createSessionFactory() {
        Configuration configuration = new Configuration();
        configuration.setProperty("hibernate.connection.driver_class", "org.postgresql.Driver");
        configuration.setProperty("hibernate.connection.url", "jdbc:postgresql://localhost/test_task");
        configuration.setProperty("hibernate.connection.username", "demo");
        configuration.setProperty("hibernate.connection.password", "password");
        configuration.setProperty("hibernate.connection.autocommit", "true");
        configuration.setProperty("hibernate.hbm2ddl.auto", "update");
        configuration.addAnnotatedClass(Message.class);
        return configuration.buildSessionFactory();
    }

    public boolean save(Message message) {
        EntityTransaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.getTransaction();
            transaction.begin();
            session.persist(message);
            transaction.commit();
            return true;
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
            throw new RuntimeException(e.getMessage());
        }
    }
}
