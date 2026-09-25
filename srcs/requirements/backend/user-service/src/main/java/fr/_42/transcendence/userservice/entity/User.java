package fr._42.transcendence.userservice.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long     id;
    private String  name;
    @Column(unique = true)
    private String  email;
    private String  nikname;
    @Column(nullable = false)
    private String  password;

    public User() {}

    public User(long id, String name, String nikname, String password) {
        this.id = id;
        this.name = name;
        this.nikname = nikname;
        this.password = password;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getNikname() {
        return nikname;
    }

    public void setNikname(String nikname) {
        this.nikname = nikname;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
