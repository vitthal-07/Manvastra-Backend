package com.manvastra.service;

import com.manvastra.dto.UserDto;
import com.manvastra.dto.AddressDto;
import com.manvastra.entity.User;
import com.manvastra.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));
    }

    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    public User save(User user) {
        return userRepository.save(user);
    }

    public UserDto convertToDto(User user) {
        UserDto userDto = new UserDto();
        userDto.setId(user.getId());
        userDto.setName(user.getName());
        userDto.setEmail(user.getEmail());
        userDto.setPhone(user.getPhone());
        userDto.setCreatedAt(user.getCreatedAt());

        if (user.getAddresses() != null) {
            userDto.setAddresses(user.getAddresses().stream()
                    .map(address -> {
                        AddressDto addressDto = new AddressDto();
                        addressDto.setId(address.getId());
                        addressDto.setLine1(address.getLine1());
                        addressDto.setLine2(address.getLine2());
                        addressDto.setCity(address.getCity());
                        addressDto.setState(address.getState());
                        addressDto.setPincode(address.getPincode());
                        addressDto.setDefault(address.isDefault());
                        return addressDto;
                    })
                    .collect(Collectors.toList()));
        }

        return userDto;
    }

    public Page<User> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
    }
}