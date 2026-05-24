package com.compulsory10.lab10server.repository;

import com.compulsory10.lab10server.model.PlayerEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;
import jakarta.persistence.NoResultException;

public class PlayerRepository extends AbstractRepository<PlayerEntity> {
    public PlayerRepository() {
        super(PlayerEntity.class);
    }

    public PlayerEntity findByName(String name) {
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        try {
            return entityManager.createQuery("SELECT p FROM PlayerEntity p WHERE p.name = :name", PlayerEntity.class).setParameter("name", name).getSingleResult();
        } catch (NoResultException exception) {
            return null;
        } finally {
            entityManager.close();
        }
    }

    public PlayerEntity findByNameJPQL(String name) {
        long startTime = System.currentTimeMillis();
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        try {
            PlayerEntity player = entityManager
                    .createQuery("SELECT p FROM PlayerEntity p WHERE p.name = :name", PlayerEntity.class)
                    .setParameter("name", name)
                    .getSingleResult();
            JpqlLogger.logExecutionTime("JPQL SELECT findByName", System.currentTimeMillis() - startTime);
            return player;
        } catch (PersistenceException e) {
            JpqlLogger.logException("JPQL SELECT findByName", e);
            return null;
        } finally {
            entityManager.close();
        }
    }

    public void updatePlayerStats(String name, int pointsToAdd, long additionalTime) {
        long startTime = System.currentTimeMillis();
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        try {
            entityManager.getTransaction().begin();
            int updatedCount = entityManager.createQuery("UPDATE PlayerEntity p SET p.score = p.score + :points, p.totalResponseTime = p.totalResponseTime + :time WHERE p.name = :name")
                    .setParameter("points", pointsToAdd)
                    .setParameter("time", additionalTime)
                    .setParameter("name", name)
                    .executeUpdate();
            entityManager.getTransaction().commit();
            JpqlLogger.logExecutionTime("JPQL UPDATE updatePlayerStats", System.currentTimeMillis() - startTime);
        } catch (PersistenceException e) {
            if (entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }
            JpqlLogger.logException("JPQL UPDATE updatePlayerStats", e);
        } finally {
            entityManager.close();
        }
    }
}
