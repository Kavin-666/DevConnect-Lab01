package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    Optional<Project> findByTitleIgnoreCaseAndOwnerDeveloperId(String title, Long ownerId);

    @Query("SELECT DISTINCT p FROM Project p " +
            "LEFT JOIN p.owner o LEFT JOIN o.skills os " +
            "LEFT JOIN p.members m LEFT JOIN m.developer md LEFT JOIN md.skills ms " +
            "WHERE LOWER(os.name) = LOWER(:skillName) OR LOWER(ms.name) = LOWER(:skillName)")
    List<Project> findProjectsBySkill(@Param("skillName") String skillName);

    @Query("SELECT DISTINCT p FROM Project p " +
            "LEFT JOIN p.members m " +
            "WHERE p.owner.developerId = :developerId OR m.developer.developerId = :developerId")
    List<Project> findProjectsByDeveloperId(@Param("developerId") Long developerId);
}
