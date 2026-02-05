package com.merve.twitter.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@ToString
@Entity
@Table(name = "users", schema = "twitter")
public class User extends BaseEntity {

    @NotNull
    @NotBlank
    @Size(min = 3, max = 30)
    @Column(nullable = false, unique = true, length = 30)
    private String username;

    @NotNull
    @NotBlank
    @Email
    @Size(min = 5, max = 120)
    @Column(nullable = false, unique = true, length = 120)
    private String email;

    @NotNull
    @NotBlank
    @Size(min = 4, max = 100)
    @Column(nullable = false, length = 100)
    @ToString.Exclude
    private String password;
}
