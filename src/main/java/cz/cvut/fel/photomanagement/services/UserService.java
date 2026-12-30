/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cz.cvut.fel.photomanagement.services;

import cz.cvut.fel.photomanagement.entities.User;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.security.enterprise.identitystore.Pbkdf2PasswordHash;

/**
 *
 * @author jelinjon
 */
@ApplicationScoped
public class UserService {

    @Inject
    private Pbkdf2PasswordHash hasher;

    @EJB
    private UserDatabaseService userDatabaseService;

    public boolean register(String username, String password) {
        if (userDatabaseService.findByUsername(username) != null) {
            return false;
        }
        userDatabaseService.saveUser(new User(username, hasher.generate(password.toCharArray()), "user"));
        return true;
    }

    public boolean changePassword(String username, String oldPassword, String newPassword) {
        User user = userDatabaseService.findByUsername(username);
        if (user == null || !hasher.verify(oldPassword.toCharArray(), user.getPassword())) {
            return false;
        }
        user.setPassword(hasher.generate(newPassword.toCharArray()));
        userDatabaseService.update(user);
        return true;
    }

}
