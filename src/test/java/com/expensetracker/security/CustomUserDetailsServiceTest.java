package com.expensetracker.security;

import com.expensetracker.model.User;
import com.expensetracker.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CustomUserDetailsServiceTest {

    @Test
    void rejectsBlankIdentifiersAndTrimsLookup() {
        UserRepository repo = mock(UserRepository.class);
        CustomUserDetailsService svc = new CustomUserDetailsService(repo);

        assertThrows(UsernameNotFoundException.class, () -> svc.loadUserByUsername("  "));
        assertThrows(UsernameNotFoundException.class, () -> svc.loadUserById(""));

        User u = new User();
        u.setId("u1");
        u.setUsername("alice");
        u.setEmail("alice@example.com");
        u.setPassword("hash");
        u.setRoles(Set.of(User.Role.ROLE_USER));
        when(repo.findByUsernameOrEmail("alice", "alice")).thenReturn(Optional.of(u));

        UserDetails details = svc.loadUserByUsername(" alice ");
        assertEquals("alice", details.getUsername());
    }
}
