package org.example.service;

import org.example.dao.TraineeDao;
import org.example.dao.TrainerDao;
import org.example.entity.TraineeEntity;
import org.example.entity.TrainerEntity;
import org.example.entity.UserEntity;
import org.example.security.LoginAttemptService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final TraineeDao traineeDao;
    private final TrainerDao trainerDao;
    private final LoginAttemptService loginAttemptService;

    @Autowired
    public UserDetailsServiceImpl(TraineeDao traineeDao,
                                  TrainerDao trainerDao,
                                  LoginAttemptService loginAttemptService) {
        this.traineeDao = traineeDao;
        this.trainerDao = trainerDao;
        this.loginAttemptService = loginAttemptService;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Optional<TraineeEntity> traineeOpt = traineeDao.findByUsername(username);
        if (traineeOpt.isPresent()) {
            return buildUserDetails(traineeOpt.get().getUser(), "ROLE_TRAINEE");
        }

        Optional<TrainerEntity> trainerOpt = trainerDao.findByUsername(username);
        if (trainerOpt.isPresent()) {
            return buildUserDetails(trainerOpt.get().getUser(), "ROLE_TRAINER");
        }

        throw new UsernameNotFoundException("User not found: " + username);
    }

    private UserDetails buildUserDetails(UserEntity userEntity, String role) {
        boolean blocked = loginAttemptService.isBlocked(userEntity.getUserName());

        return User.builder()
                .username(userEntity.getUserName())
                .password(userEntity.getPassword())
                .disabled(!userEntity.isActive())
                .accountLocked(blocked)
                .authorities(role)
                .build();
    }
}