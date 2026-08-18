package sachin.comp.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sachin.comp.entity.MerchantUser;

import java.util.Optional;
@Repository
public interface MerchantUserRepository  extends JpaRepository<MerchantUser, Long> {

    Optional<MerchantUser>
    findByUsername(String username);
}