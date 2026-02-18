package com.example.licenseService.service;

import com.example.licenseService.adapters.dataBase.UserRepository;
import com.example.licenseService.entity.User;
import com.example.licenseService.entity.UserDto;
import com.example.licenseService.entity.UserMapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserService userService;

    private UserDto userDto;
    private User user;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        userDto = new UserDto();
        userDto.setUsername("vivek");
        userDto.setPassword("rawPass");
        userDto.setRole("USER");

        user = new User();
        user.setUsername("vivek");
        user.setPassword("encodedPass");
        user.setRole("USER");
    }

    @Test
    void testCreateUser_success() {
        when(userRepository.findByUsername("vivek")).thenReturn(Optional.empty());
        when(userMapper.convert(userDto)).thenReturn(user);
        when(passwordEncoder.encode("rawPass")).thenReturn("encodedPass");
        when(userRepository.save(user)).thenReturn(user);
        when(userMapper.convert(user)).thenReturn(userDto);

        UserDto result = userService.createUser(userDto);

        assertNotNull(result);
        assertEquals("vivek", result.getUsername());

        verify(userRepository, times(1)).findByUsername("vivek");
        verify(passwordEncoder, times(1)).encode("rawPass");
        verify(userRepository, times(1)).save(user);
    }

    @Test
    void testCreateUser_duplicateUsername_throwsException() {
        when(userRepository.findByUsername("vivek")).thenReturn(Optional.of(user));

        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            userService.createUser(userDto);
        });

        assertEquals("Username already exists", exception.getMessage());
        verify(userRepository, times(1)).findByUsername("vivek");
        verifyNoMoreInteractions(userMapper, passwordEncoder, userRepository);
    }

    @Test
    void testGetUserByName_success() {
        when(userRepository.findByUsername("vivek")).thenReturn(Optional.of(user));

        Optional<User> result = userService.getUserByName("vivek");

        assertTrue(result.isPresent());
        assertEquals("vivek", result.get().getUsername());
        verify(userRepository).findByUsername("vivek");
    }

    @Test
    void testLoadUserByUsername_success() {
        when(userRepository.findByUsername("vivek")).thenReturn(Optional.of(user));

        UserDetails result = userService.loadUserByUsername("vivek");

        assertNotNull(result);
        assertEquals("vivek", result.getUsername());
        verify(userRepository).findByUsername("vivek");
    }

    @Test
    void testLoadUserByUsername_userNotFound_throwsException() {
        when(userRepository.findByUsername("vivek")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () -> {
            userService.loadUserByUsername("vivek");
        });

        verify(userRepository).findByUsername("vivek");
    }
}
