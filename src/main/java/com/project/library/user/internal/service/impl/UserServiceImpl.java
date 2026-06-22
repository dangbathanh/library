package com.project.library.user.internal.service.impl;

import com.project.library.core.crypto.PasswordHasher;
import com.project.library.core.exception.AppException;
import com.project.library.core.exception.ErrorCode;
import com.project.library.core.utils.GeneratorUtils;
import com.project.library.core.utils.specifications.UserSpecifications;
import com.project.library.user.api.UserService;
import com.project.library.user.api.dto.UserCredentials;
import com.project.library.user.api.dto.UserSearchCriteria;
import com.project.library.user.internal.dto.request.CreateUserRequest;
import com.project.library.user.internal.dto.request.RegisterRequest;
import com.project.library.user.internal.dto.request.UpdateUserRequest;
import com.project.library.user.internal.dto.response.PageResponse;
import com.project.library.user.internal.dto.response.UserResponse;
import com.project.library.user.internal.entity.Role;
import com.project.library.user.internal.entity.User;
import com.project.library.user.internal.repository.RoleRepository;
import com.project.library.user.internal.repository.UserRepository;
import com.project.library.user.internal.service.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserMapper userMapper;
    private final PasswordHasher passwordHasher;

    @Override
    public Optional<UserCredentials> getCredentialsByUsername(String username) {
        return userRepository.findByUsernameWithRolesAndPermissions(username)
                .map(userMapper::toCredentials);
    }

    @Override
    public UserCredentials getCredentialsById(UUID id) {
        return userRepository.findByIdWithRoles(id)
                .map(userMapper::toCredentials)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
    }

    @Transactional
    @Override
    public void register(RegisterRequest registerRequest) {
        if (userRepository.existsByUsername(registerRequest.username())) {
            throw new AppException(ErrorCode.USER_EXIST);
        }
        if (userRepository.existsByPhoneNumber(registerRequest.phoneNumber())) {
            throw new AppException(ErrorCode.PHONE_NUMBER_EXIST);
        }
        if (userRepository.existsByIdentityNumber(registerRequest.identityNumber())) {
            throw new AppException(ErrorCode.IDENTITY_NUMBER_EXIST);
        }
        if (userRepository.existsByEmail(registerRequest.email())) {
            throw new AppException(ErrorCode.EMAIL_EXIST);
        }
        Role defaultRole = roleRepository.findByCode("USER")
                .orElseThrow(() -> new AppException(ErrorCode.ROLE_NOT_FOUND));
        User user = new User();
        user.setLibraryCardNumber(GeneratorUtils.generateLibraryCardNumber());
        user.setUsername(registerRequest.username());
        user.setEmail(registerRequest.email());
        String passwordHash = passwordHasher.hash(registerRequest.password());
        user.setPassword(passwordHash);
        user.setFullName(registerRequest.fullName());
        user.setPhoneNumber(registerRequest.phoneNumber());
        user.setIdentityNumber(registerRequest.identityNumber());
        user.setAddress(registerRequest.address());
        user.setDateOfBirth(registerRequest.dateOfBirth());
        user.getRoles().add(defaultRole);
        userRepository.save(user);
    }

    @Override
    //@Cacheable(value = "permissions", key = "#roleCodes.stream().sorted().collect(Collectors.joining('_'))")
    public Set<String> getPermissionsByRoleCode(Set<String> roleCode) {
        if (roleCode == null || roleCode.isEmpty()) {
            return Set.of();
        }
        return roleRepository.findPermissionsByRoleCode(roleCode);
    }

    @Override
    public void createUser(CreateUserRequest createUserRequest) {
        if (userRepository.existsByUsername(createUserRequest.username())) {
            throw new AppException(ErrorCode.USER_EXIST);
        }
        if (userRepository.existsByPhoneNumber(createUserRequest.phoneNumber())) {
            throw new AppException(ErrorCode.PHONE_NUMBER_EXIST);
        }
        if (userRepository.existsByIdentityNumber(createUserRequest.identityNumber())) {
            throw new AppException(ErrorCode.IDENTITY_NUMBER_EXIST);
        }
        if (userRepository.existsByEmail(createUserRequest.email())) {
            throw new AppException(ErrorCode.EMAIL_EXIST);
        }
        Set<String> upperCaseRoleCode = createUserRequest.roles().stream()
                .map(String::toUpperCase)
                .collect(Collectors.toSet());
        Set<Role> roles = roleRepository.findByCodeIn(upperCaseRoleCode);
        if (roles.isEmpty()) {
            throw new AppException(ErrorCode.ROLE_NOT_FOUND);
        }
        String libraryCardNumber = GeneratorUtils.generateLibraryCardNumber();
        String tempPassword = "Lib@" + ThreadLocalRandom.current().nextInt(1000, 10000);

        User user = User.builder()
                .libraryCardNumber(libraryCardNumber)
                .username(createUserRequest.username())
                .email(createUserRequest.email())
                .password(passwordHasher.hash(tempPassword))
                .fullName(createUserRequest.fullName())
                .phoneNumber(createUserRequest.phoneNumber())
                .identityNumber(createUserRequest.identityNumber())
                .dateOfBirth(createUserRequest.dateOfBirth())
                .address(createUserRequest.address())
                .roles(roles)
                .build();
        userRepository.save(user);
        log.info("Username: {}", user.getUsername());
        log.info("Mật khẩu tạm thời: {}", tempPassword);
    }

    @Transactional
    @Override
    public void updateUserByAdmin(UUID userId, UpdateUserRequest updateUserRequest) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        if (!user.getEmail().equalsIgnoreCase(updateUserRequest.email())) {
            if (userRepository.existsByEmailAndIdNot(updateUserRequest.email(), userId)) {
                throw new AppException(ErrorCode.EMAIL_EXIST);
            }
            user.setEmail(updateUserRequest.email());
        }
        if (!user.getPhoneNumber().equals(updateUserRequest.phoneNumber())) {
            if (userRepository.existsByPhoneNumberAndIdNot(updateUserRequest.phoneNumber(), userId)) {
                throw new AppException(ErrorCode.PHONE_NUMBER_EXIST);
            }
            user.setPhoneNumber(updateUserRequest.phoneNumber());
        }
        if (!user.getIdentityNumber().equals(updateUserRequest.identityNumber())) {
            if (userRepository.existsByIdentityNumberAndIdNot(updateUserRequest.identityNumber(), userId)) {
                throw new AppException(ErrorCode.IDENTITY_NUMBER_EXIST);
            }
            user.setIdentityNumber(updateUserRequest.identityNumber());
        }

        user.setFullName(updateUserRequest.fullName());
        user.setDateOfBirth(updateUserRequest.dateOfBirth());
        user.setAddress(updateUserRequest.address());


        Set<Role> newRoles = roleRepository.findByCodeIn(updateUserRequest.roles());
        if (newRoles.isEmpty()) {
            throw new AppException(ErrorCode.ROLE_NOT_FOUND);
        }
        user.setRoles(newRoles);

        userRepository.save(user);
    }

    @Override
    public void deleteUser(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        userRepository.delete(user);
    }

    @Transactional
    @Override
    public PageResponse<UserResponse> getUsersPage(UserSearchCriteria criteria, int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name())
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Specification<User> spec = Specification.allOf(
                UserSpecifications.hasKeyword(criteria.keyword()),
                UserSpecifications.hasRoles(criteria.roles()),
                UserSpecifications.createdBetween(criteria.fromDate(), criteria.toDate())
        );
        Page<User> userPage = userRepository.findAll(spec, pageable);

        List<UserResponse> records = userPage.getContent().stream()
                .map(userMapper::toUserResponse)
                .toList();

        return new PageResponse<>(
                records,
                userPage.getNumber(),
                userPage.getSize(),
                userPage.getTotalElements(),
                userPage.getTotalPages()
        );
    }


}


