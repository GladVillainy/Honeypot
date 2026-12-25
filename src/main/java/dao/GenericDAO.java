package dao;

import entites.IEntity;
import exceptions.DatabaseException;
import jakarta.persistence.*;

import java.util.List;

public class GenericDAO<T extends IEntity, ID> {

    protected final EntityManagerFactory emf;
    private Class<T> entityClass;

    public GenericDAO(EntityManagerFactory emf, Class<T> entityClass) {
        this.emf = emf;
        this.entityClass = entityClass;
    }


    /**
     * Creates and persists a new entity of type T in the database.
     *
     * @param t the entity to persist
     * @return the persisted entity of type T
     * @throws DatabaseException if t is null
     * @throws DatabaseException if a persistence exception occurs
     */
    public T create(T t) {
        //handles if T is missing
        if (t == null) {
            throw new DatabaseException(entityClass.getSimpleName() + " is required", null);
        }
        try (EntityManager entityManager = emf.createEntityManager();) {
            entityManager.getTransaction().begin();
            try {
                entityManager.persist(t);
                entityManager.getTransaction().commit();
            } catch (PersistenceException e) {
                //Rollback to prevent damage to database
                if (entityManager.getTransaction().isActive()) {
                    entityManager.getTransaction().rollback();
                }
                throw new DatabaseException("Create " + entityClass.getSimpleName()
                        + " failed with error message: " + e.getMessage(), e);
            } catch (RuntimeException e) {
                if (entityManager.getTransaction().isActive()) {
                    entityManager.getTransaction().rollback();
                }
                throw e;
            }
        }
        return t;
    }

    /**
     * Updates an existing entity of type T, matched by its ID.
     *
     * @param t the entity containing the updated values, its ID is used to find the existing entity
     * @return the updated (merged) entity of type T
     * @throws DatabaseException if t is null
     * @throws DatabaseException if no entity of type T is found with the given ID
     * @throws DatabaseException if a persistence exception occurs
     */
    public T update(T t) {
        if (t == null) {
            throw new DatabaseException(entityClass.getSimpleName() + " id is required", null);
        }
        T merged = null;
        try (EntityManager entityManager = emf.createEntityManager()) {
            entityManager.getTransaction().begin();
            try {
                T existing = entityManager.find(entityClass, t.getID());
                if (existing == null) {
                    throw new DatabaseException(entityClass.getSimpleName() + " ID could not be found", null);
                }
                merged = entityManager.merge(t);
                entityManager.getTransaction().commit();
            } catch (PersistenceException e) {
                if (entityManager.getTransaction().isActive()) {
                    entityManager.getTransaction().rollback();
                }
                throw new DatabaseException("Update " + entityClass.getSimpleName()
                        + " failed with error message: " + e.getMessage(), e);
            } catch (RuntimeException e) {
                if (entityManager.getTransaction().isActive()) {
                    entityManager.getTransaction().rollback();
                }
                throw e;
            }
        }
        return merged;
    }

    /**
     * Finds an entity of type T in the database using the given ID.
     *
     * @param id the ID of the entity to find
     * @return the entity of type T if found
     * @throws DatabaseException if an persistence exception occurs
     */
    public T read(ID id) {
        try (EntityManager entityManager = emf.createEntityManager()) {
            //Find entity
            T t = entityManager.find(entityClass, id);
            return t;
        } catch (PersistenceException e) {
            throw new DatabaseException("Read throw an error: ", e);
        }
    }

    /**
     * Deletes Type T from database using param ID
     *
     * @param id the ID of the entity
     * @return true if deletion was successful, else false
     * @throws DatabaseException if id is null
     * @throws DatabaseException if it could not find a Type T using ID
     * @throws DatabaseException if a persistence exception occurs
     */
    public boolean delete(ID id) {
        //ID check
        if (id == null) {
            throw new DatabaseException(entityClass.getSimpleName() + " id is required.", null);
        }

        Boolean isDeleted = false;

        try (EntityManager entityManager = emf.createEntityManager()) {
            entityManager.getTransaction().begin();
            try {
                //Finds entity based on id
                T foundEntity = entityManager.find(entityClass, id);
                //checks if its empty
                if (foundEntity != null) {
                    entityManager.remove(foundEntity);
                    entityManager.getTransaction().commit();
                    isDeleted = true;
                } else {
                    //Handle if entity could not be found
                    throw new DatabaseException(entityClass.getSimpleName() + " could not be found", null);
                }
            } catch (PersistenceException e) {
                //Roll back to prevent potential damage to database
                if (entityManager.getTransaction().isActive()) {
                    entityManager.getTransaction().rollback();
                }
                throw new DatabaseException("Deletion of " + entityClass.getSimpleName() +
                        " has failed with error message: " + e.getMessage(), e);
            } catch (RuntimeException e) {
                if (entityManager.getTransaction().isActive()) {
                    entityManager.getTransaction().rollback();
                }
                throw e;
            }
        }
        return isDeleted;
    }

    /**
     * Retries all entities from type T from the database
     *
     * @return a list of all entities of type T, empty list if none exist.
     * @throws DatabaseException if the database query fails
     */
    public List<T> readAll() {
        try (EntityManager entityManager = emf.createEntityManager()) {

            //Select all from class. Simplename converts to string
            String JPQL = "SELECT t FROM " + entityClass.getSimpleName() + " t";

            try {
                TypedQuery<T> query = entityManager.createQuery(JPQL, entityClass);
                List<T> entities = query.getResultList();
                return entities;
            } catch (PersistenceException e) {
                throw new DatabaseException("Get " + entityClass.getSimpleName()
                        + "has failed with error message" + e.getMessage(), e);
            }
        }
    }
}