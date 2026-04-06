package lu.mindfox.repositories;

import java.util.Map;

import lu.mindfox.entity.UserEntity;

public class UserRepository {

    public static Boolean usernameExists(final String username) {
        return UserEntity.find(
                "select u from user u where u.username =: userParam", Map.of("userParam", username))
                .count() == 1;
    }

    public static Boolean emailExists(final String email) {
        return UserEntity.find("select u from user u where u.email =: emailParam", Map.of("emailParam", email))
                .count() == 1;
    }

    public static String getPasswordOfUsername(final String username) {
        return UserEntity.find(
                "select u.passwordHash from user u where u.username =: userParam",
                Map.of("userParam", username))
                .project(String.class)
                .firstResult();
    }

    public static UserEntity getUserByUsername(final String username) {
        return UserEntity.find(
                "select u from user u where u.username =: userParam", Map.of("userParam", username))
                .firstResult();
    }
}
