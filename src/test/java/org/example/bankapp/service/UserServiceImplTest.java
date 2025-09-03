package org.example.bankapp.service;

import org.example.bankapp.dto.UserRequestDto;
import org.example.bankapp.dto.UserResponseDto;
import org.example.bankapp.entity.User;
import org.example.bankapp.exception.UserNotFoundException;
import org.example.bankapp.mapper.UserMapper;
import org.example.bankapp.repository.RoleRepository;
import org.example.bankapp.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class UserServiceImplTest {

    @Mock private UserRepository userRepository;
    @Mock private RoleRepository roleRepository;
    @Mock private UserMapper userMapper;
    @Mock private PasswordEncoder passwordEncoder;

    @InjectMocks private UserServiceImpl service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void getUserById_found() {
        User user = new User();
        user.setId(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userMapper.userToUserResponseDto(user)).thenReturn(new UserResponseDto(1L, null, null));

        UserResponseDto dto = service.getUserById(1L);
        assertThat(dto.id()).isEqualTo(1L);
    }

    @Test
    void getUserById_notFound_throws() {
        when(userRepository.findById(2L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.getUserById(2L))
                .isInstanceOf(UserNotFoundException.class);
    }

    @Test
    void createUser_existingUsername_throws() {
        when(userRepository.findByUsername("john")).thenReturn(Optional.of(new User()));
        UserRequestDto req = new UserRequestDto("john", "pwd", "USER");
        assertThatThrownBy(() -> service.createUser(req))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("already exists");
    }
}


