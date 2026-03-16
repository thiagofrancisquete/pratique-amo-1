package br.com.sjc.eventos.service;

import br.com.sjc.eventos.model.User;

import java.util.Optional;

public class UserService {
    private User currentUser;

    public User register(String name, String email, String city, int age) {
        this.currentUser = new User(name, email, city, age);
        return currentUser;
    }

    public boolean hasCurrentUser() {
        return currentUser != null;
    }

    public Optional<User> getCurrentUser() {
        return Optional.ofNullable(currentUser);
    }
}