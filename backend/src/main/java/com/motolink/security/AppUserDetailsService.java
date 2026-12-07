package com.motolink.security;

import com.motolink.user.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Locale;

// Spring Security il foloseste ca sa gaseasca userul:
//  - la login (textul scris de user: username SAU email)
//  - la remember-me (username-ul salvat in cookie)
@Service
public class AppUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public AppUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String login) throws UsernameNotFoundException {
        // In baza totul e cu litere mici (vezi UserService), deci transformam si aici
        String normalized = login.trim().toLowerCase(Locale.ROOT);
        return userRepository.findByUsernameOrEmail(normalized, normalized)
                .map(CurrentUser::new)
                .orElseThrow(() -> new UsernameNotFoundException("Userul nu exista"));
    }
}
