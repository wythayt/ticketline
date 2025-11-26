package ticketline.application.impl;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import ticketline.api.dto.registration.RegistrationRequestDto;
import ticketline.api.mapper.UserMapper;
import ticketline.application.RegistrationResult;
import ticketline.application.UserRegistrationService;
import ticketline.domain.repository.UserRepository;
import ticketline.infrastructure.storage.FileStorage;
import ticketline.infrastructure.storage.ImageValidator;
import ticketline.infrastructure.security.registration.PasswordHasher;

@Service
public class UserRegistrationServiceImpl implements UserRegistrationService {

    protected final UserRepository userRepository;
    protected final PasswordHasher passwordHasher;
    protected final ImageValidator imageValidator;
    protected final FileStorage fileStorage;
    protected final UserMapper userMapper;

    protected UserRegistrationServiceImpl(
        UserRepository userRepository,
        PasswordHasher passwordHasher,
        ImageValidator imageValidator,
        FileStorage fileStorage,
        UserMapper userMapper
    ) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
        this.imageValidator = imageValidator;
        this.fileStorage = fileStorage;
        this.userMapper = userMapper;
    }

    @Override
    public RegistrationResult register(RegistrationRequestDto dto, MultipartFile image) {
        throw new RuntimeException("Not implemented");
    }
}
