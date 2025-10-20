package com.teknopar.teknoparcase.service;

import com.teknopar.teknoparcase.dto.CreateUserRequest;
import com.teknopar.teknoparcase.model.ERole;
import com.teknopar.teknoparcase.model.Profession;
import com.teknopar.teknoparcase.model.Role;
import com.teknopar.teknoparcase.model.User;
import com.teknopar.teknoparcase.repository.ProfessionRepository;
import com.teknopar.teknoparcase.repository.RoleRepository;
import com.teknopar.teknoparcase.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final ProfessionRepository professionRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, ProfessionRepository professionRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.professionRepository = professionRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Kullanıcı bulunamadı: " + username));

        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                mapRolesToAuthorities(user.getRoles())
        );
    }

    private Collection<? extends GrantedAuthority> mapRolesToAuthorities(Set<Role> roles) {
        return roles.stream()
                .map(role -> new SimpleGrantedAuthority(role.getName().toString()))
                .collect(Collectors.toList());
    }

    public List<User> searchByNationalId(String partialId,  int page, int size) {
        PageRequest pageable = PageRequest.of(page, size);

        return userRepository.findByNationalIdContaining(partialId, pageable);
    }

    public List<User> searchByName(String partialName,  int page, int size) {
        PageRequest pageable = PageRequest.of(page, size);
        return userRepository.findByFirstNameContainingIgnoreCase(partialName, pageable);
    }

    public Page<User> searchUsers(String nationalId, String name, int page, int size) {
        String finalNationalId = (nationalId != null && !nationalId.isEmpty()) ? nationalId : null;
        String finalName = (name != null && !name.isEmpty()) ? name : null;
        PageRequest pageable = PageRequest.of(page, size);

        return userRepository.searchByNationalIdAndName(finalNationalId, finalName, pageable);
    }

    public Page<User> listAllUsers(int page, int size, String sortBy, String direction) {
        Sort sort = direction.equalsIgnoreCase(Sort.Direction.ASC.name()) ?
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();

        PageRequest pageable = PageRequest.of(page, size);

        return userRepository.findAll(pageable);
    }


    @Transactional
    public User addProfessionToUser(UUID userId, String professionName) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı: " + userId));
        Profession profession = professionRepository.findFirstElementByName(professionName);
        if (profession == null) {
            Profession newProfession = new Profession(professionName);
            profession = professionRepository.save(newProfession);
        }

        user.getProfessions().add(profession);

        return userRepository.save(user);
    }

    public User getUserById(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Kullanıcı bulunamadı: " + id));
    }

    @Transactional
    public User createUser(CreateUserRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Hata: Bu kullanıcı adı zaten kullanılıyor!");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Hata: Bu email zaten kullanılıyor!");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setPhoneNumber(request.getPhoneNumber());
        user.setNationalId(request.getNationalId());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        request.setCreatedAt(OffsetDateTime.now());
        request.setUpdatedAt(OffsetDateTime.now());

        Set<Role> roles = new HashSet<>();
        Role userRole = roleRepository.findByName(ERole.ROLE_USER)
                .orElseThrow(() -> new RuntimeException("Hata: ROLE_USER rolü bulunamadı."));
        roles.add(userRole);
//        if (request.getRoles() == null || request.getRoles().isEmpty()) {
//            Role userRole = roleRepository.findByName(ERole.ROLE_USER)
//                    .orElseThrow(() -> new RuntimeException("Hata: ROLE_USER rolü bulunamadı."));
//            roles.add(userRole);
//        }
//        else {
//            request.getRoles().forEach(roleStr -> {
//                ERole roleName = roleStr.equalsIgnoreCase("ADMIN") ? ERole.ROLE_ADMIN : ERole.ROLE_USER;
//                Role role = roleRepository.findByName(roleName)
//                        .orElseThrow(() -> new RuntimeException("Hata: " + roleStr + " rolü bulunamadı."));
//                roles.add(role);
//            });
//        }
        user.setRoles(roles);

        return userRepository.save(user);
    }

    @Transactional
    public User updateUser(UUID id, CreateUserRequest request) {
        User existingUser = getUserById(id);

        userRepository.findByUsername(request.getUsername()).ifPresent(user -> {
            if (!user.getId().equals(id)) {
                throw new IllegalArgumentException("Bu kullanıcı adı başka bir kullanıcıya ait.");
            }
        });

        existingUser.setUsername(request.getUsername());
        existingUser.setEmail(request.getEmail());
        existingUser.setNationalId(request.getNationalId());
        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            existingUser.setPassword(passwordEncoder.encode(request.getPassword()));
        }


        return userRepository.save(existingUser);
    }

    @Transactional
    public void deleteUser(UUID id) {
        if (!userRepository.existsById(id)) {
            throw new EntityNotFoundException("Silinecek kullanıcı bulunamadı: " + id);
        }
        userRepository.deleteById(id);
    }
}