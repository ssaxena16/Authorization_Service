package sachin.comp.service;

import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;
import sachin.comp.cache.TenantDetailCache;
import sachin.comp.dao.MerchantInfoRepository;
import sachin.comp.dto.request.ClientRegistrationRequest;
import sachin.comp.dto.response.ClientRegistrationResponse;
import sachin.comp.entity.MerchantInfo;
import sachin.comp.exception.InvalidClientRegistrationException;
import sachin.comp.util.CommonUtils;
@Service
public class ClientRegistrationService {
    private final MerchantInfoRepository merchantInfoRepository;
    private final PasswordEncoder passwordEncoder;
    public ClientRegistrationService(MerchantInfoRepository merchantInfoRepository , PasswordEncoder passwordEncoder) {
        this.merchantInfoRepository = merchantInfoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public ResponseEntity<Object> oauthClientRegistration(String tenantId, ClientRegistrationRequest clientRegistrationDTO) {
           MerchantInfo merchantInfo = validateTenant(tenantId) ;
           if (ObjectUtils.isEmpty(merchantInfo)) {
               throw new InvalidClientRegistrationException("No tenant is associate with this request");
           } else {
               String salt = merchantInfo.getClientSalt();
               if (validateChecksum(tenantId, salt, clientRegistrationDTO.checksum())) {
                   String clientSecret = "";
                   if (!StringUtils.hasLength(merchantInfo.getSecretId())) {
                       clientSecret = CommonUtils.generateSecret(32);
                       merchantInfo.setClientId(tenantId);
                       merchantInfo.setSecretId(passwordEncoder.encode(clientSecret));
                       merchantInfoRepository.save(merchantInfo);
                       return  ResponseEntity.ok(new ClientRegistrationResponse(
                               "0000",
                               "Oauth registration successfully for the merchant: "+merchantInfo.getMerchantName(),
                               tenantId,
                               clientSecret
                       ));

                  } else {
                       throw new InvalidClientRegistrationException("Oauth registration already completed for : " + merchantInfo.getMerchantName());}
               } else {
                       throw new InvalidClientRegistrationException("Merchant Checksum is not ");
               }

           }
    }

    private MerchantInfo validateTenant(String tenantId) {
        if (StringUtils.hasLength(tenantId)) {
             return  !ObjectUtils.isEmpty(TenantDetailCache.get(tenantId)) ? TenantDetailCache.get(tenantId) : merchantInfoRepository.findById(tenantId).orElse(null) ;
        }
        return  null;
    }

    private boolean validateChecksum(String tenantId, String salt, String checksum) {
       return  (CommonUtils.encryptSHA256Algo(tenantId+salt)).equals(checksum);

    }
}
