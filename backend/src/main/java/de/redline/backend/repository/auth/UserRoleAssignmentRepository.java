package de.redline.backend.repository.auth;

import de.redline.backend.entity.auth.AppUserEntity;
import de.redline.backend.entity.auth.RoleEntity;
import de.redline.backend.entity.auth.UserRoleAssignmentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserRoleAssignmentRepository extends JpaRepository<UserRoleAssignmentEntity, Long> {

    List<UserRoleAssignmentEntity> findByUser(AppUserEntity user);

    List<UserRoleAssignmentEntity> findByRole(RoleEntity role);
}
