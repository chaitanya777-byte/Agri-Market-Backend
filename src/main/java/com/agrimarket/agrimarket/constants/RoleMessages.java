package com.agrimarket.agrimarket.constants;


public class RoleMessages {

    // Role Validation Messages
    public static final String INVALID_ROLE = "Invalid role specified. Allowed roles: FARMER, BUYER, ADMIN";
    public static final String ROLE_REQUIRED = "Role is required for registration";
    public static final String ROLE_MISMATCH = "User role does not match required role for this operation";

    // Access Control Messages
    public static final String ACCESS_DENIED_FARMER = "Access denied. This operation requires FARMER role";
    public static final String ACCESS_DENIED_BUYER = "Access denied. This operation requires BUYER role";
    public static final String ACCESS_DENIED_ADMIN = "Access denied. This operation requires ADMIN role";
    public static final String INSUFFICIENT_PRIVILEGES = "Insufficient privileges to perform this operation";

    // Resource Access Messages
    public static final String FARMER_ONLY_PRODUCT = "Only farmers can create, update, or delete products";
    public static final String BUYER_ONLY_CART = "Only buyers can manage shopping cart";
    public static final String FARMER_ONLY_ORDER_UPDATE = "Only farmers can update order status for their products";
    public static final String OWNER_ONLY_ACCESS = "You can only access your own resources";

    // Registration Messages
    public static final String FARMER_REGISTRATION_SUCCESS = "Farmer account created successfully";
    public static final String BUYER_REGISTRATION_SUCCESS = "Buyer account created successfully";
    public static final String ADMIN_REGISTRATION_SUCCESS = "Admin account created successfully";
    public static final String FARMER_ADDITIONAL_INFO_REQUIRED = "Farm name and address are required for farmer registration";

    // Authentication Messages
    public static final String LOGIN_SUCCESS = "Login successful";
    public static final String LOGIN_FAILED = "Invalid email or password";
    public static final String ACCOUNT_INACTIVE = "Your account has been deactivated. Please contact support";
    public static final String EMAIL_NOT_VERIFIED = "Please verify your email address before logging in";

    // Authorization Messages
    public static final String TOKEN_INVALID = "Invalid or expired authentication token";
    public static final String TOKEN_MISSING = "Authentication token is required";
    public static final String SESSION_EXPIRED = "Your session has expired. Please login again";

    // Role Change Messages
    public static final String ROLE_CHANGE_NOT_ALLOWED = "Role changes are not permitted after registration";
    public static final String ADMIN_ROLE_ASSIGNMENT_RESTRICTED = "Admin role can only be assigned by existing admins";

    // Feature Access Messages
    public static final String FEATURE_NOT_AVAILABLE_FOR_ROLE = "This feature is not available for your account type";
    public static final String UPGRADE_ACCOUNT_REQUIRED = "Please upgrade your account to access this feature";

    private RoleMessages() {
        // Private constructor to prevent instantiation
    }
}
