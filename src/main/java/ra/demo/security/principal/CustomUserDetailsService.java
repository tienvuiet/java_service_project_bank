package ra.demo.security.principal;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import ra.demo.model.entity.Role;
import ra.demo.model.entity.Users;
import ra.demo.repository.UserRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Users users = userRepository.findUsersByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Khong ton tai user: " + username));

        return CustomUserDetails.builder()
                .id(users.getId())
                .username(users.getUsername())
                .password(users.getPassword())
                .email(users.getEmail())
                .phoneNumber(users.getPhoneNumber())
                .active(users.getIsActive())
                .kyc(users.getIsKyc())
                .authorities(mapRoleToGrantedAuthority(users.getRoles()))
                .build();
    }

    private List<? extends GrantedAuthority> mapRoleToGrantedAuthority(List<Role> roles) {
        if (roles == null) {
            return List.of();
        }

        return roles.stream()
                .map(Role::getName)
                .map(roleName -> roleName.startsWith("ROLE_") ? roleName : "ROLE_" + roleName)
                .map(SimpleGrantedAuthority::new)
                .toList();
    }
}
