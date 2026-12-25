package dao;

import entites.Connection;
import exceptions.DatabaseException;
import exceptions.ValidateValueExpetion;
import jakarta.persistence.*;

import java.util.LinkedHashMap;
import java.util.Map;

public class ConnectionDAO extends GenericDAO<Connection, Integer> {
    public ConnectionDAO(EntityManagerFactory emf) {
        super(emf, Connection.class);
    }

    public Map<String, Long> readConnection(String sort) {
        try(EntityManager entityManager = emf.createEntityManager()){
            String field = COUNT_FIELDS.get(sort);
            ValidateValueExpetion.validateValue(field, "Unknown field:");

            String jpql = "SELECT " + field + ", COUNT(c) FROM Connection c"
                    + " GROUP BY " + field
                    + " ORDER BY COUNT(c) DESC";


            TypedQuery<Object[]> query = entityManager.createQuery(jpql, Object[].class);

            Map<String, Long> result = new LinkedHashMap<>();
            for (Object[] row : query.getResultList()) {
                String value = (String) row[0];
                Long count = (Long) row[1];
                result.put(value, count);
            }
            return result;
        } catch (PersistenceException e){
            throw new DatabaseException("Getting connection failed with: ", e);
        }
    }

    public Map<String, Long> readLoginCombinations() {
        try (EntityManager entityManager = emf.createEntityManager()) {
            String jpql = "SELECT c.loginName, c.password, COUNT(c) FROM Connection c"
                    + " GROUP BY c.loginName, c.password"
                    + " ORDER BY COUNT(c) DESC";

            try {
                TypedQuery< Object[] > query = entityManager.createQuery(jpql, Object[].class);

                Map<String, Long> result = new LinkedHashMap<>();
                for (Object[] row : query.getResultList()) {
                    String loginName = (String) row[0];
                    String password = (String) row[1];
                    Long count = (Long) row[2];
                    result.put(loginName + " / " + password, count);
                }
                return result;
            } catch (PersistenceException e) {
                throw new DatabaseException("Getting login combinations failed with: ", e);
            }
        }
    }

    private static final Map<String, String> COUNT_FIELDS = Map.of(
            "ip", "c.ip",
            "loginName", "c.loginName",
            "password", "c.password"
    );
}
