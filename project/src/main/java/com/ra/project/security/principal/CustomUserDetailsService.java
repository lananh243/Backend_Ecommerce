package com.ra.project.security.principal;

import com.ra.project.entity.Role;
import com.ra.project.entity.User;
import com.ra.project.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy người dùng với email: " + email));

        Role roleName = user.getRole();
        if (roleName == null) {
            roleName = new Role();
            roleName.setRoleName("ROLE_USER");
        }

        return CustomerUserDetails.builder()
                .username(user.getEmail())
                .password(user.getPassword())
                .email(user.getEmail())
                .role(roleName)
                .build();
    }

}
