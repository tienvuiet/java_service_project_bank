package ra.demo.model.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "roles")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Role {

    // Khóa chính của bảng roles
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Tên quyền: ADMIN, STAFF, CUSTOMER
    @Column(nullable = false, unique = true)
    private String name;

    // Mô tả quyền
    private String description;
}