package br.com.taskflow.taskflow_api.repository;

import br.com.taskflow.taskflow_api.model.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserAccountRepository extends JpaRepository<UserAccount,String> {
    Optional<UserAccount> findByEmail(String email);
    boolean existsByEmail(String email);
}
