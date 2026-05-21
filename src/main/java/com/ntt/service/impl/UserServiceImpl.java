package com.ntt.service.impl;

import java.util.Date;
import java.util.HashSet;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ntt.exception.AccountInactiveException;
import com.ntt.exception.DuplicateResourceException;
import com.ntt.exception.InstructorNotVerifiedException;
import com.ntt.exception.InvalidRoleException;
import com.ntt.exception.ResourceNotFoundException;
import com.ntt.exception.UnauthorizedException;
import com.ntt.pojo.User;
import com.ntt.repository.UserRepository;
import com.ntt.service.UserService;

@Service("userDetailsService")
@Transactional
public class UserServiceImpl implements UserService {

    private static final Set<String> PUBLIC_REGISTER_ROLES = Set.of("STUDENT", "INSTRUCTOR");

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Override
    public User getUserById(Long id) {
        return userRepo.getUserById(id);
    }

    @Override
    public User getUserByUsername(String username) {
        return userRepo.getUserByUsername(username);
    }

    @Override
    public User register(User user) {
        String role = normalizeRegisterRole(user.getRole());
        user.setRole(role);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setIsVerified(!"INSTRUCTOR".equalsIgnoreCase(role));
        if (user.getCreatedDate() == null) {
            user.setCreatedDate(new Date());
        }
        if (user.getActive() == null) {
            user.setActive(true);
        }
        return userRepo.addUser(user);
    }

    @Override
    public User verifyInstructor(Long instructorId, Long adminId) {
        User instructor = userRepo.getUserById(instructorId);
        if (instructor == null) {
            throw new ResourceNotFoundException("Không tìm thấy giảng viên");
        }
        if (!"INSTRUCTOR".equalsIgnoreCase(instructor.getRole())) {
            throw new InvalidRoleException("Người dùng không phải giảng viên");
        }
        if (Boolean.TRUE.equals(instructor.getIsVerified())) {
            throw new DuplicateResourceException("Giảng viên đã được xác minh trước đó");
        }

        User admin = userRepo.getUserById(adminId);
        if (admin == null) {
            throw new ResourceNotFoundException("Không tìm thấy quản trị viên");
        }

        instructor.setIsVerified(true);
        instructor.setVerifiedAt(new Date());
        instructor.setVerifiedBy(admin);
        return userRepo.updateUser(instructor);
    }

    @Override
    public void validateLoginAllowed(User user) {
        if (user == null) {
            throw new UnauthorizedException("Sai tài khoản hoặc mật khẩu");
        }
        if (!Boolean.TRUE.equals(user.getActive())) {
            throw new AccountInactiveException();
        }
        if ("INSTRUCTOR".equalsIgnoreCase(user.getRole()) && !Boolean.TRUE.equals(user.getIsVerified())) {
            throw new InstructorNotVerifiedException();
        }
    }

    @Override
    public void requireVerifiedInstructor(User user) {
        if (user == null) {
            throw new UnauthorizedException("Không xác định được người dùng");
        }
        if (!"INSTRUCTOR".equalsIgnoreCase(user.getRole())) {
            return;
        }
        if (!Boolean.TRUE.equals(user.getIsVerified())) {
            throw new InstructorNotVerifiedException();
        }
    }

    @Override
    public boolean existsByUsername(String username) {
        return userRepo.existsByUsername(username);
    }

    @Override
    public boolean existsByEmail(String email) {
        return userRepo.existsByEmail(email);
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepo.getUserByUsername(username);
        if (user == null) {
            throw new UsernameNotFoundException("Không tồn tại!");
        }
        if (!Boolean.TRUE.equals(user.getActive())) {
            throw new UsernameNotFoundException("Tài khoản đã bị khóa");
        }

        Set<GrantedAuthority> authorities = new HashSet<>();
        String role = user.getRole();
        if (role != null && !role.startsWith("ROLE_")) {
            role = "ROLE_" + role;
        }
        authorities.add(new SimpleGrantedAuthority(role));

        return new org.springframework.security.core.userdetails.User(
                user.getUsername(), user.getPassword(), authorities);
    }

    @Override
    public boolean authenticate(String username, String password) {
        return userRepo.authenticate(username, password);
    }

    private String normalizeRegisterRole(String role) {
        if (role == null || role.isBlank()) {
            return "STUDENT";
        }
        String normalized = role.trim().toUpperCase();
        if ("ADMIN".equals(normalized)) {
            throw new InvalidRoleException("Không thể đăng ký với vai trò ADMIN");
        }
        if (!PUBLIC_REGISTER_ROLES.contains(normalized)) {
            throw new InvalidRoleException("Role chỉ được STUDENT hoặc INSTRUCTOR");
        }
        return normalized;
    }
}
