package ra.demo.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class JWTResponse {
    private String username;
    private String email;
    private String phoneNumber;
    private Boolean active;
    private Boolean kyc;
    private Collection<? extends GrantedAuthority> authorities;
    private String token;
    private String refreshToken;
}
