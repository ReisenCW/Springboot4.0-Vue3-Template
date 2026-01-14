package org.cw.backend.entity.auth;

import lombok.Data;

@Data
public class Account {
    int id;
    String username;
    String email;
    String password;
}
