package com.sachin.eventplatform.user.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "roles",uniqueConstraints = {
        @UniqueConstraint(name = "uk_roles_name",columnNames = "name")
})

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Role {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false,length = 50)
    private RoleName name;
}
