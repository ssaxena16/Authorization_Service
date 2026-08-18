package sachin.comp.cache;

import jakarta.annotation.PostConstruct;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import sachin.comp.dao.MerchantInfoRepository;
import sachin.comp.entity.MerchantInfo;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
@Component
public class TenantDetailCache {

    private static final Map<String, MerchantInfo> CACHE =
            new ConcurrentHashMap<>();

    private final MerchantInfoRepository repository;

    public TenantDetailCache(MerchantInfoRepository repository) {
        this.repository = repository;
    }

    @PostConstruct
    public void initialize() {

        repository.findAll()
                .forEach(merchant ->
                        CACHE.put(
                                merchant.getTenantId(),
                                merchant
                        )
                );

        System.out.println(
                "TenantCache initialized: " + CACHE.size()
        );
    }

    public static MerchantInfo get(String tenantId) {
        return CACHE.get(tenantId);
    }

    public static boolean contains(String tenantId) {
        return CACHE.containsKey(tenantId);
    }
}
