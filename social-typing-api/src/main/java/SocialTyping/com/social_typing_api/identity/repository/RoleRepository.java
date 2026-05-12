package SocialTyping.com.social_typing_api.identity.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import SocialTyping.com.social_typing_api.identity.entity.Role;

@Repository
public interface RoleRepository extends JpaRepository<Role, String>{
}
