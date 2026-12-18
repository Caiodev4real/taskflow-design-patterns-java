package br.com.taskflow.taskflow_api.model;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name="taskflow_users", uniqueConstraints=@UniqueConstraint(name="uk_taskflow_user_email",columnNames="email"))
public class UserAccount {
    @Id @Column(length=36, nullable=false, updatable=false)
    private String id;
    @Column(nullable=false,length=100)
    private String displayName;
    @Column(nullable=false,length=254)
    private String email;
    @Column(nullable=false,length=100)
    private String passwordHash;
    protected UserAccount() {}
    public UserAccount(String displayName, String email, String passwordHash) {
        this.id=UUID.randomUUID().toString();
        this.displayName=displayName;
        this.email=email;
        this.passwordHash=passwordHash;
    }
    public String getId(){return id;}
    public String getDisplayName(){return displayName;}
    public String getEmail(){return email;}
    public String getPasswordHash(){return passwordHash;}
}
