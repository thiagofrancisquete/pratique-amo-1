package br.com.sjc.eventos.model;

import java.util.Objects;
import java.util.UUID;

public class User {
    private final UUID id;
    private String name;
    private String email;
    private String city;
    private int age;

    public User(String name, String email, String city, int age) {
        this.id = UUID.randomUUID();
        this.name = Objects.requireNonNull(name, "name nao pode ser nulo").trim();
        this.city = Objects.requireNonNull(city, "city nao pode ser nulo").trim();
        this.email = Objects.requireNonNull(email, "email nao pode ser nulo").trim();

    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getCity() {
        return city;
    }

    public int getAge() {
        return age;
    }


    @Override
    public String toString() {
        return "Usuario{" +
                "id=" + id +
                ", nome='" + name + '\'' +
                ", email='" + email + '\'' +
                ", cidade='" + city + '\'' +
                ", idade=" + age +
                '}';
    }

}
