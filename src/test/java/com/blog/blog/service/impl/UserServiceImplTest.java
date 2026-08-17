package com.blog.blog.service.impl;

import com.blog.blog.dto.RegistrationDto;
import com.blog.blog.entity.Role;
import com.blog.blog.entity.User;
import com.blog.blog.repository.RoleRepository;
import com.blog.blog.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private RoleRepository roleRepository;
    @Mock
    private PasswordEncoder passwordEncoder;

    private UserServiceImpl userService;

    @Test
    void saveUser_assignsGuestRole_andEncodesPassword() {
        userService = new UserServiceImpl(userRepository, roleRepository, passwordEncoder);

        RegistrationDto dto = new RegistrationDto();
        dto.setFirstName("Jane");
        dto.setLastName("Doe");
        dto.setEmail("jane@example.com");
        dto.setPassword("plainpassword");

        Role guestRole = new Role();
        guestRole.setName("ROLE_GUEST");
        when(roleRepository.findByName("ROLE_GUEST")).thenReturn(guestRole);
        when(passwordEncoder.encode("plainpassword")).thenReturn("hashed-password");

        userService.saveUser(dto);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        User saved = captor.getValue();

        assertThat(saved.getName()).isEqualTo("Jane Doe");
        assertThat(saved.getEmail()).isEqualTo("jane@example.com");
        assertThat(saved.getPassword()).isEqualTo("hashed-password");
        assertThat(saved.getRoles()).extracting(Role::getName).containsExactly("ROLE_GUEST");
        verify(roleRepository, never()).findByName("ROLE_ADMIN");
    }

    @Test
    void findByEmail_delegatesToRepository() {
        userService = new UserServiceImpl(userRepository, roleRepository, passwordEncoder);
        User user = new User();
        user.setEmail("x@x.com");
        when(userRepository.findByEmail("x@x.com")).thenReturn(user);

        User result = userService.findByEmail("x@x.com");

        assertThat(result).isSameAs(user);
    }
}
