package sachin.comp.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import sachin.comp.dao.MerchantUserRepository;
import sachin.comp.entity.MerchantUser;
import sachin.comp.exception.BadCredentialsException;

@Service
public class MerchantUserService {

    private final MerchantUserRepository repository;
    private final PasswordEncoder passwordEncoder;

    public MerchantUserService(
            MerchantUserRepository repository,
            PasswordEncoder passwordEncoder) {

        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    public MerchantUser authenticate(
            String username,
            String password) {

        MerchantUser user =
                repository.findByUsername(username)
                        .orElseThrow(() ->
                                new BadCredentialsException(
                                        "Invalid username or password"
                                ));

        if (!user.isEnabled()) {
            throw new BadCredentialsException(
                    "User is disabled"
            );
        }

        if (!passwordEncoder.matches(
                password,
                user.getPasswordHash())) {

            throw new BadCredentialsException(
                    "Invalid username or password"
            );
        }

        return user;
    }
}