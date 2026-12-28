package org.hnit.cardemo.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;

public class User {
    public Long id;
    public String username, phone;
    public boolean admin;
    public int status;
    @JsonIgnore public String password;
    @JsonIgnore public int authVersion;
}
