package br.edu.ifpb.pweb2.spendwise.model;

import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Version;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    private String username;

    private String password;

    private Boolean enabled;

    @Version
    private Long version;

    @OneToMany(mappedBy = "user", cascade = CascadeType.PERSIST)
    private List<Authority> authorities;

    @OneToOne
    @JoinColumn(name = "correntista_id", unique = true)
    private Correntista correntista;
}