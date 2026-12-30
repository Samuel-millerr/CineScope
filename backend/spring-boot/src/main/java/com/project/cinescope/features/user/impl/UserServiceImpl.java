package com.project.cinescope.features.user.impl;

import com.project.cinescope.core.exception.DefaultException;
import com.project.cinescope.core.utils.message.MessageEnum;
import com.project.cinescope.features.user.User;
import com.project.cinescope.features.user.UserRepository;
import com.project.cinescope.features.user.UserService;
import com.project.cinescope.features.user.request.UserRequestRegisterDto;
import com.project.cinescope.features.user.response.UserResponseDto;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public List<UserResponseDto> getAll() {
        List<User> userList = userRepository.findAll();
        return userList.stream()
                .map(UserResponseDto::toResponseDto)
                .toList();
    }

    @Override
    public UserResponseDto getById(Integer id) {
        User user = findUserById(id);
        return UserResponseDto.toResponseDto(user);
    }

    @Override
    public UserResponseDto getByUsername(String username) {
        User user = findByUsername(username);
        return UserResponseDto.toResponseDto(user);
    }

    @Override
    public UserResponseDto getCurrentUser() {
        User user = findCurrentUser();
        return UserResponseDto.toResponseDto(user);
    }

    @Override
    public UserResponseDto post(UserRequestRegisterDto registerDto) {
        String username = registerDto.username();
        if (userRepository.existsByUsername(username)) {
            throw new DefaultException(HttpStatus.CONFLICT,
                    MessageEnum.DUPLICATE.formatDetailedTemplate("User", "username", username)
            );
        }

        String userEmail = registerDto.email();
        if (userRepository.existsByEmail(userEmail)) {
            throw new DefaultException(HttpStatus.CONFLICT,
                    MessageEnum.DUPLICATE.formatDetailedTemplate("User", "email", userEmail)
            );
        }

        User user = UserRequestRegisterDto.toEntity(registerDto);
        User createdUser = userRepository.save(user);
        return UserResponseDto.toResponseDto(createdUser);
    }

    @Override
    public User findCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        assert authentication != null;
        return findByUsername(authentication.getName());
    }

    @Override
    public User findUserById(Integer id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new DefaultException(
                                HttpStatus.NOT_FOUND,
                                MessageEnum.NOT_FOUND.formatDetailedTemplate("User", "id", id)
                        )
                );
    }

    private User findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new DefaultException(
                        HttpStatus.NOT_FOUND,
                        MessageEnum.NOT_FOUND.formatDetailedTemplate("User", "username", username)
                ));
    }

    @Override
    public UserDetails findUserDetailsByUsername(String username) {
        return userRepository.findUserDetailsByUsername(username);
    }
}
