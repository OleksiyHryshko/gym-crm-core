package org.example.service;

import org.example.dao.TraineeDao;
import org.example.dao.TrainerDao;
import org.example.entity.TraineeEntity;
import org.example.entity.TrainerEntity;
import org.example.entity.UserEntity;
import org.example.security.LoginAttemptService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserDetailsServiceImplTest {

    @Mock
    private TraineeDao traineeDao;

    @Mock
    private TrainerDao trainerDao;

    @Mock
    private LoginAttemptService loginAttemptService;

    @InjectMocks
    private UserDetailsServiceImpl userDetailsService;

    @Test
    void loadUserByUsername_TraineeExists_ReturnsRoleTrainee() {
        UserEntity user = new UserEntity("Alice", "Brown", true);
        user.setUserName("Alice.Brown");
        user.setPassword("hashed");
        TraineeEntity trainee = new TraineeEntity();
        trainee.setUser(user);

        when(traineeDao.findByUsername("Alice.Brown")).thenReturn(Optional.of(trainee));
        when(loginAttemptService.isBlocked("Alice.Brown")).thenReturn(false);

        UserDetails details = userDetailsService.loadUserByUsername("Alice.Brown");

        assertEquals("Alice.Brown", details.getUsername());
        assertTrue(details.isEnabled());
        assertTrue(details.isAccountNonLocked());
        assertTrue(details.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_TRAINEE")));
    }

    @Test
    void loadUserByUsername_TrainerExistsAndBlocked_ReturnsLockedRoleTrainer() {
        UserEntity user = new UserEntity("John", "Doe", true);
        user.setUserName("John.Doe");
        user.setPassword("hashed");
        TrainerEntity trainer = new TrainerEntity();
        trainer.setUser(user);

        when(traineeDao.findByUsername("John.Doe")).thenReturn(Optional.empty());
        when(trainerDao.findByUsername("John.Doe")).thenReturn(Optional.of(trainer));
        when(loginAttemptService.isBlocked("John.Doe")).thenReturn(true);

        UserDetails details = userDetailsService.loadUserByUsername("John.Doe");

        assertFalse(details.isAccountNonLocked());
        assertTrue(details.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_TRAINER")));
    }

    @Test
    void loadUserByUsername_NotFound_ThrowsUsernameNotFoundException() {
        when(traineeDao.findByUsername("Unknown")).thenReturn(Optional.empty());
        when(trainerDao.findByUsername("Unknown")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () -> userDetailsService.loadUserByUsername("Unknown"));
    }
}