package sachin.comp.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import sachin.comp.cache.TenantDetailCache;
import sachin.comp.dao.MerchantInfoRepository;
import sachin.comp.entity.MerchantInfo;

@Service
public class ClientService {
    private final PasswordEncoder passwordEncoder;
    private final MerchantInfoRepository merchantInfoRepository;

    public ClientService(
            PasswordEncoder passwordEncoder, MerchantInfoRepository merchantInfoRepository) {
        this.passwordEncoder = passwordEncoder;
        this.merchantInfoRepository = merchantInfoRepository;
    }

    public MerchantInfo authenticateClient(
            String tenantId,
            String clientSecret) {

        MerchantInfo merchant = findMerchantByClientId(tenantId);

        boolean valid =
                passwordEncoder.matches(
                        clientSecret,
                        merchant.getSecretId()
                );

        if (!valid) {
            throw new RuntimeException(
                    "Invalid client credentials"
            );
        }

        return merchant;
    }

    public MerchantInfo findMerchantByClientId(String tenantId) {

        MerchantInfo merchant =
                TenantDetailCache.get(tenantId);
        merchant = ObjectUtils.isEmpty(merchant) ? merchantInfoRepository.findById(tenantId).orElse(null) : merchant;

        if (merchant == null) {
            throw new RuntimeException(
                    "Invalid client credentials"
            );
        }
        return merchant;
    }

}