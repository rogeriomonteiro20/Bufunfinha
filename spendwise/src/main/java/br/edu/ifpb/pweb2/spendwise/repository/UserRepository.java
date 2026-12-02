package br.edu.ifpb.pweb2.spendwise.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.edu.ifpb.pweb2.spendwise.model.User;

public interface UserRepository extends JpaRepository<User, String> {

    @Query("SELECT u.correntista.id FROM User u WHERE u.username = :username")
    Long buscarIdCorrentistaPorUsername(@Param("username") String username);

    @Query("SELECT u.enabled FROM User u WHERE u.username = :username")
    Boolean buscarEnabledPorUsername(@Param("username") String username);
}
