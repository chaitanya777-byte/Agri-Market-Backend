package com.agrimarket.agrimarket.Security;


import com.agrimarket.agrimarket.constants.RoleMessages;
import com.agrimarket.agrimarket.exception.RoleException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

@Component("roleChecker")
public class RoleChecker {

    public boolean hasRole(Authentication authentication, String role) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(authority -> authority.equals("ROLE_" + role));
    }

    public boolean isFarmer(Authentication authentication) {
        return hasRole(authentication, "FARMER");
    }

    public boolean isBuyer(Authentication authentication) {
        return hasRole(authentication, "BUYER");
    }

    public boolean isAdmin(Authentication authentication) {
        return hasRole(authentication, "ADMIN");
    }

    public void requireFarmerRole(Authentication authentication) {
        if (!isFarmer(authentication)) {
            throw new RoleException(RoleMessages.ACCESS_DENIED_FARMER);
        }
    }

    public void requireBuyerRole(Authentication authentication) {
        if (!isBuyer(authentication)) {
            throw new RoleException(RoleMessages.ACCESS_DENIED_BUYER);
        }
    }

    public void requireAdminRole(Authentication authentication) {
        if (!isAdmin(authentication)) {
            throw new RoleException(RoleMessages.ACCESS_DENIED_ADMIN);
        }
    }

    public void requireOwnership(Authentication authentication, Long resourceOwnerId) {
        CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
        if (!userPrincipal.getId().equals(resourceOwnerId)) {
            throw new RoleException(RoleMessages.OWNER_ONLY_ACCESS);
        }
    }
}
