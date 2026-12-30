/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cz.cvut.fel.photomanagement.services;

import cz.cvut.fel.photomanagement.entities.User;
import cz.cvut.fel.photomanagement.exception.PersistenceException;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import java.io.Serializable;
import java.util.Objects;

/**
 *
 * @author jelinjon
 */
@Stateless
public class UserDatabaseService implements Serializable {

    private static final long serialVersionUID = 1L;

    @PersistenceContext
    protected EntityManager entityManager;


    public User findByUsername(String username) {
        try {
            return entityManager
                    .createNamedQuery(User.QUERY_BY_USERNAME, User.class)
                    .setParameter("givenName", username)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    public void saveUser(User user) {
        entityManager.persist(user);
    }

    public User update(User user) {
        Objects.requireNonNull(user);
        try {
            return entityManager.merge(user);
        } catch (RuntimeException e) {
            throw new PersistenceException(e);

        }
    }
}
