package dao;

import entites.Connection;
import exception.DatabaseException;
import exception.ValidateValueException;
import jakarta.persistence.*;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Data access object for {@link Connection}.
 * Adds statistics about the login attempts to the methods from {@link GenericDAO}.
 */
public class ConnectionDAO extends GenericDAO<Connection, Integer> {
    public ConnectionDAO(EntityManagerFactory emf) {
        super(emf, Connection.class);
    }
    
    /**
     * Counts how many times each value of the chosen field has been used.
     *
     * @param sort the field to count: "ip", "loginName" or "password"
     * @return a map with each value and its count, the most used first, empty map if no attempts exist
     * @throws ValidateValueException if the field is unknown
     * @throws DatabaseException if a persistence exception occurs
     */
    public Map<String, Long> readConnection(String sort) {
        try(EntityManager entityManager = emf.createEntityManager()){
            String field = COUNT_FIELDS.get(sort);
            ValidateValueException.validateValue(field, "Unknown field:");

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

    /**
     * Counts how many times each combination of username and password has been used.
     *
     * @return a map with each combination, for example "admin / admin", and its count,
     *         the most used first, empty map if no attempts exist
     * @throws DatabaseException if a persistence exception occurs
     */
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

    /**
     * The fields that can be counted in {@link #readConnection(String)}.
     * The key is the name used as parameter, the value is the field used in the query.
     * Only these fields are allowed, so no other text can end up in the query.
     */
    private static final Map<String, String> COUNT_FIELDS = Map.of(
            "ip", "c.ip",
            "loginName", "c.loginName",
            "password", "c.password"
    );
}
