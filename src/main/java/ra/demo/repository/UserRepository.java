package ra.demo.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ra.demo.model.dto.response.UserResponse;
import ra.demo.model.entity.Users;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<Users, Long> {
    Optional<Users> findUsersByUsername(String username);
    Optional<Users> findByEmail(String email);
    Optional<Users> findByPhoneNumber(String phoneNumber);
    Optional<Users> findByEmailAndPhoneNumber(String email, String phoneNumber);

    @Query(
            value = """
                    select new ra.demo.model.dto.response.UserResponse(
                        u.id,
                        u.username,
                        u.phoneNumber,
                        u.email,
                        u.isActive,
                        u.isKyc,
                        u.createdAt
                    )
                    from Users u
                    """,
            countQuery = "select count(u) from Users u"
    )
    Page<UserResponse> findUserResponses(Pageable pageable);

    @Query("""
            select new ra.demo.model.dto.response.UserResponse(
                u.id,
                u.username,
                u.phoneNumber,
                u.email,
                u.isActive,
                u.isKyc,
                u.createdAt
            )
            from Users u
            where u.id = :id
            """)
    Optional<UserResponse> findUserResponseById(@Param("id") Long id);
}
