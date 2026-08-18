package sachin.comp.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sachin.comp.entity.MerchantInfo;
@Repository
public interface MerchantInfoRepository extends JpaRepository<MerchantInfo, String> {
}
