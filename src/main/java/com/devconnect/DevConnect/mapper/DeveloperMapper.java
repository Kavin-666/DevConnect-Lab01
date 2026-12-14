package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperSummaryDTO;
import com.devconnect.DevConnect.dto.skill.SkillSummaryDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

/**
 * Maps between Developer entities and Developer DTOs.
 */
@Component
public class DeveloperMapper {

    public Developer toEntity(CreateDeveloperRequestDTO dto, List<Skill> skills) {
        Developer developer = new Developer();
        developer.setName(dto.getName());
        developer.setEmail(dto.getEmail());
        developer.setPhoneNumber(dto.getPhoneNumber());
        developer.setBio(dto.getBio());
        developer.setCity(dto.getCity());
        developer.setYearsOfExperience(dto.getYearsOfExperience());
        developer.setGithubInURL(dto.getGitHubUrl());
        developer.setLinkedInURL(dto.getLinkedInUrl());
        developer.setSkills(skills);
        return developer;
    }

    public DeveloperResponseDTO toResponseDTO(Developer developer) {
        DeveloperResponseDTO dto = new DeveloperResponseDTO();
        dto.setDeveloperId(developer.getDeveloperId());
        dto.setName(developer.getName());
        dto.setEmail(developer.getEmail());
        dto.setPhoneNumber(developer.getPhoneNumber());
        dto.setBio(developer.getBio());
        dto.setCity(developer.getCity());
        dto.setGitHubUrl(developer.getGithubInURL());
        dto.setLinkedInUrl(developer.getLinkedInURL());
        dto.setYearsOfExperience(developer.getYearsOfExperience());
        dto.setCreatedAt(developer.getCreatedAt());
        dto.setUpdatedAt(developer.getUpdatedAt());

        List<SkillSummaryDTO> skillDTOs = developer.getSkills() == null
                ? Collections.emptyList()
                : developer.getSkills().stream()
                        .map(this::toSkillSummaryDTO)
                        .toList();
        dto.setSkills(skillDTOs);
        return dto;
    }

    public DeveloperSummaryDTO toSummaryDTO(Developer developer) {
        return new DeveloperSummaryDTO(
                developer.getDeveloperId(),
                developer.getName(),
                developer.getEmail()
        );
    }

    private SkillSummaryDTO toSkillSummaryDTO(Skill skill) {
        return new SkillSummaryDTO(
                skill.getSkillId(),
                skill.getName(),
                skill.getCategory()
        );
    }
}
