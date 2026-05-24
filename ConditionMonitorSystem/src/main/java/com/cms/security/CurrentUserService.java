package com.cms.security;

import com.cms.exception.ResourceNotFoundException;
import com.cms.model.Machine;
import com.cms.model.User;
import com.cms.repository.MachineRepository;
import com.cms.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserService {

    private final UserRepository userRepository;
    private final MachineRepository machineRepository;

    public CurrentUserService(UserRepository userRepository, MachineRepository machineRepository) {
        this.userRepository = userRepository;
        this.machineRepository = machineRepository;
    }

    public User currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null) {
            throw new AccessDeniedException("Authentication required");
        }
        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public boolean isSuperAdmin(User user) {
        return user.getRoles().stream()
                .anyMatch(role -> SecurityConstants.ROLE_SUPER_ADMIN.equals(role.getName()));
    }

    public boolean isCustomerUser(User user) {
        return user.getRoles().stream()
                .anyMatch(role -> SecurityConstants.ROLE_CUSTOMER_USER.equals(role.getName()));
    }

    public boolean hasCustomerMachineAssignments(User user) {
        return isCustomerUser(user) && machineRepository.countAuthorizedByUserId(user.getId()) > 0;
    }

    public Long requiredCompanyId(User user) {
        if (user.getCompany() == null) {
            throw new AccessDeniedException("User is not assigned to a company");
        }
        return user.getCompany().getId();
    }

    public void assertMachineAccess(User user, Machine machine) {
        if (isSuperAdmin(user)) {
            return;
        }
        if (machine == null || machine.getCompany() == null || user.getCompany() == null
                || !machine.getCompany().getId().equals(user.getCompany().getId())) {
            throw new AccessDeniedException("Machine is not assigned to your company");
        }
        if (hasCustomerMachineAssignments(user)
                && !machineRepository.existsAuthorizedMachine(user.getId(), machine.getId())) {
            throw new AccessDeniedException("Machine is not assigned to your account");
        }
    }

    public void assertSameCompanyOrSuperAdmin(User current, User target) {
        if (isSuperAdmin(current)) {
            return;
        }
        if (target == null || target.getCompany() == null || current.getCompany() == null
                || !target.getCompany().getId().equals(current.getCompany().getId())) {
            throw new AccessDeniedException("User is not assigned to your company");
        }
    }
}
