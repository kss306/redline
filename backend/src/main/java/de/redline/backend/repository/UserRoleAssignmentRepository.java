package de.redline.backend.repository;

import de.redline.backend.entity.AppUserEntity;
import de.redline.backend.entity.RoleEntity;
import de.redline.backend.entity.UserRoleAssignmentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserRoleAssignmentRepository extends JpaRepository<UserRoleAssignmentEntity, Long> {

    List<UserRoleAssignmentEntity> findByUser(AppUserEntity user);

    List<UserRoleAssignmentEntity> findByRole(RoleEntity role);
}
