package com.cms.service;

import com.cms.dto.EmployeeDTO;
import com.cms.dto.EmployeeRequest;
import com.cms.dto.MachineAccessRequest;
import com.cms.exception.ResourceNotFoundException;
import com.cms.model.Machine;
import com.cms.model.Role;
import com.cms.model.User;
import com.cms.repository.CompanyRepository;
import com.cms.repository.MachineRepository;
import com.cms.repository.RoleRepository;
import com.cms.repository.UserRepository;
import com.cms.security.CurrentUserService;
import com.cms.security.SecurityConstants;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmployeeService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final CompanyRepository companyRepository;
    private final MachineRepository machineRepository;
    private final PasswordEncoder passwordEncoder;
    private final CurrentUserService currentUserService;
    private final AuditTrailService auditTrailService;

    public EmployeeService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            CompanyRepository companyRepository,
            MachineRepository machineRepository,
            PasswordEncoder passwordEncoder,
            CurrentUserService currentUserService,
            AuditTrailService auditTrailService
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.companyRepository = companyRepository;
        this.machineRepository = machineRepository;
        this.passwordEncoder = passwordEncoder;
        this.currentUserService = currentUserService;
        this.auditTrailService = auditTrailService;
    }

    @Transactional(readOnly = true)
    public List<EmployeeDTO> getEmployees() {
        User current = currentUserService.currentUser();
        List<User> users = currentUserService.isSuperAdmin(current)
                ? userRepository.findAll()
                : userRepository.findByCompanyId(currentUserService.requiredCompanyId(current));
        return users
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public EmployeeDTO createEmployee(EmployeeRequest request) {
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new IllegalArgumentException("password is required");
        }
        validatePassword(request.getPassword());
        String email = normalizeEmail(request.getEmail());
        if (userRepository.existsByUsername(email)) {
            throw new IllegalArgumentException("username already exists");
        }
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("email already exists");
        }

        User user = new User();
        applyMutableFields(user, request);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setPasswordChangedAt(LocalDateTime.now());

        User saved = userRepository.save(user);
        auditTrailService.record("USER_CREATED", currentUserService.currentUser().getEmail(), "Created user email=" + saved.getEmail());
        return toDto(saved);
    }

    @Transactional
    public EmployeeDTO updateEmployee(Long id, EmployeeRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));
        currentUserService.assertSameCompanyOrSuperAdmin(currentUserService.currentUser(), user);

        String email = normalizeEmail(request.getEmail());
        if (userRepository.existsByUsernameAndIdNot(email, id)) {
            throw new IllegalArgumentException("username already exists");
        }
        if (userRepository.existsByEmailAndIdNot(email, id)) {
            throw new IllegalArgumentException("email already exists");
        }

        applyMutableFields(user, request);
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            validatePassword(request.getPassword());
            user.setPassword(passwordEncoder.encode(request.getPassword()));
            user.setPasswordChangedAt(LocalDateTime.now());
        }

        return toDto(userRepository.save(user));
    }

    @Transactional
    public void deleteEmployee(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));
        currentUserService.assertSameCompanyOrSuperAdmin(currentUserService.currentUser(), user);
        userRepository.delete(user);
    }

    @Transactional
    public EmployeeDTO updateMachineAccess(Long id, MachineAccessRequest request) {
        User target = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));
        User current = currentUserService.currentUser();
        currentUserService.assertSameCompanyOrSuperAdmin(current, target);

        Set<Long> machineIds = request.getMachineIds() == null ? Set.of() : request.getMachineIds();
        List<Machine> machines = machineRepository.findAllById(machineIds);
        if (machines.size() != machineIds.size()) {
            throw new IllegalArgumentException("One or more machines are invalid");
        }
        Long targetCompanyId = currentUserService.requiredCompanyId(target);
        boolean allSameCompany = machines.stream()
                .allMatch(machine -> machine.getCompany() != null
                        && machine.getCompany().getId().equals(targetCompanyId));
        if (!allSameCompany) {
            throw new IllegalArgumentException("Machines must belong to the user's company");
        }

        target.getAuthorizedMachines().clear();
        target.getAuthorizedMachines().addAll(machines);
        User saved = userRepository.save(target);
        auditTrailService.record(
                "USER_MACHINE_ACCESS_UPDATED",
                current.getEmail(),
                "Updated machine access for email=" + saved.getEmail()
        );
        return toDto(saved);
    }

    private void applyMutableFields(User user, EmployeeRequest request) {
        Role role = roleRepository.findByName(request.getRole())
                .orElseThrow(() -> new IllegalArgumentException("role is invalid"));
        User current = currentUserService.currentUser();
        if (!currentUserService.isSuperAdmin(current)
                && SecurityConstants.ROLE_SUPER_ADMIN.equals(role.getName())) {
            throw new IllegalArgumentException("role is invalid");
        }
        Long companyId = currentUserService.isSuperAdmin(current) && request.getCompanyId() != null
                ? request.getCompanyId()
                : currentUserService.requiredCompanyId(current);
        var company = companyRepository.findById(companyId)
                .orElseThrow(() -> new IllegalArgumentException("company is invalid"));

        String email = normalizeEmail(request.getEmail());
        user.setUsername(email);
        user.setName(request.getName());
        user.setEmail(email);
        user.setBio(request.getBio());
        user.setCompany(company);
        user.setRoles(Set.of(role));
    }

    private void validatePassword(String password) {
        if (password.length() < 8 || password.length() > 72) {
            throw new IllegalArgumentException("password must be between 8 and 72 characters");
        }
    }

    private String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }

    private EmployeeDTO toDto(User user) {
        String roleName = user.getRoles()
                .stream()
                .findFirst()
                .map(Role::getName)
                .orElse(null);

        Long companyId = user.getCompany() == null ? null : user.getCompany().getId();
        String companyName = user.getCompany() == null ? null : user.getCompany().getName();

        EmployeeDTO dto = new EmployeeDTO(
                user.getId(),
                user.getUsername(),
                user.getName(),
                user.getEmail(),
                user.getBio(),
                roleName,
                companyId,
                companyName
        );
        dto.setMachineIds(user.getAuthorizedMachines()
                .stream()
                .map(Machine::getId)
                .collect(Collectors.toSet()));
        return dto;
    }
}
