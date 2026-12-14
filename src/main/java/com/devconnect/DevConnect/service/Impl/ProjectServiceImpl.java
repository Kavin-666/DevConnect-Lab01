package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectMemberRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.mapper.ProjectMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.MemberRole;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectStatus;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final ProjectMapper projectMapper;

    public ProjectServiceImpl(
            ProjectRepository projectRepository,
            DeveloperRepository developerRepository,
            ProjectMapper projectMapper) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.projectMapper = projectMapper;
    }

    @Override
    @Transactional
    public ProjectResponseDTO createProject(CreateProjectRequestDTO requestDTO) {
        if (isBlank(requestDTO.getTitle()) || isBlank(requestDTO.getDescription()) || requestDTO.getOwnerId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "title, description, and ownerId are required");
        }

        Developer owner = resolveDeveloper(requestDTO.getOwnerId(), "Owner");
        checkDuplicateTitleForOwner(null, requestDTO.getTitle(), owner.getDeveloperId());

        Project project = new Project();
        project.setTitle(requestDTO.getTitle());
        project.setDescription(requestDTO.getDescription());
        project.setStatus(requestDTO.getStatus() != null ? requestDTO.getStatus() : ProjectStatus.OPEN);
        project.setOwner(owner);
        replaceMembers(project, requestDTO.getMembers());

        Project saved = projectRepository.save(project);
        return projectMapper.toResponseDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getAllProjects() {
        return projectRepository.findAll().stream()
                .map(projectMapper::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Project not found with id: " + projectId));
        return projectMapper.toResponseDTO(project);
    }

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(Long projectId, UpdateProjectRequestDTO requestDTO) {
        Project existing = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Project not found with id: " + projectId));

        if (isBlank(requestDTO.getTitle())
                || isBlank(requestDTO.getDescription())
                || requestDTO.getStatus() == null
                || requestDTO.getOwnerId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "title, description, status, and ownerId are required for PUT");
        }

        Developer owner = resolveDeveloper(requestDTO.getOwnerId(), "Owner");
        checkDuplicateTitleForOwner(projectId, requestDTO.getTitle(), owner.getDeveloperId());

        existing.setTitle(requestDTO.getTitle());
        existing.setDescription(requestDTO.getDescription());
        existing.setStatus(requestDTO.getStatus());
        existing.setOwner(owner);
        replaceMembers(existing, requestDTO.getMembers());

        Project saved = projectRepository.save(existing);
        return projectMapper.toResponseDTO(saved);
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long projectId, PatchProjectRequestDTO requestDTO) {
        Project existing = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Project not found with id: " + projectId));

        String targetTitle = requestDTO.getTitle() != null ? requestDTO.getTitle() : existing.getTitle();
        Long targetOwnerId = requestDTO.getOwnerId() != null
                ? requestDTO.getOwnerId()
                : existing.getOwner().getDeveloperId();

        if (requestDTO.getTitle() != null || requestDTO.getOwnerId() != null) {
            checkDuplicateTitleForOwner(projectId, targetTitle, targetOwnerId);
        }

        if (requestDTO.getTitle() != null) {
            existing.setTitle(requestDTO.getTitle());
        }
        if (requestDTO.getDescription() != null) {
            existing.setDescription(requestDTO.getDescription());
        }
        if (requestDTO.getStatus() != null) {
            existing.setStatus(requestDTO.getStatus());
        }
        if (requestDTO.getOwnerId() != null) {
            existing.setOwner(resolveDeveloper(requestDTO.getOwnerId(), "Owner"));
        }
        if (requestDTO.getMembers() != null) {
            replaceMembers(existing, requestDTO.getMembers());
        }

        Project saved = projectRepository.save(existing);
        return projectMapper.toResponseDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Skill query parameter is required");
        }
        return projectRepository.findProjectsBySkill(skill.trim()).stream()
                .map(projectMapper::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Developer not found with id: " + developerId);
        }
        return projectRepository.findProjectsByDeveloperId(developerId).stream()
                .map(projectMapper::toResponseDTO)
                .toList();
    }

    private Developer resolveDeveloper(Long developerId, String label) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, label + " developer not found with id: " + developerId));
    }

    private void checkDuplicateTitleForOwner(Long currentProjectId, String title, Long ownerId) {
        projectRepository.findByTitleIgnoreCaseAndOwnerDeveloperId(title, ownerId)
                .filter(p -> !Objects.equals(p.getProjectId(), currentProjectId))
                .ifPresent(p -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT, "Owner already has a project titled: " + title);
                });
    }

    private void replaceMembers(Project project, List<ProjectMemberRequestDTO> memberRequests) {
        project.getMembers().clear();
        if (project.getProjectId() != null) {
            projectRepository.flush();
        }
        if (memberRequests == null || memberRequests.isEmpty()) {
            return;
        }

        Set<Long> seenDeveloperIds = new HashSet<>();
        for (ProjectMemberRequestDTO memberReq : memberRequests) {
            if (memberReq.getDeveloperId() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Member developerId is required");
            }
            if (!seenDeveloperIds.add(memberReq.getDeveloperId())) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT, "Duplicate member developerId: " + memberReq.getDeveloperId());
            }

            Developer dev = resolveDeveloper(memberReq.getDeveloperId(), "Member");
            ProjectMember member = new ProjectMember();
            member.setProject(project);
            member.setDeveloper(dev);
            member.setMemberRole(memberReq.getMemberRole() != null
                    ? memberReq.getMemberRole()
                    : MemberRole.CONTRIBUTOR);
            project.getMembers().add(member);
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
