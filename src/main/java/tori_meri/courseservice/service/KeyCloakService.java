package tori_meri.courseservice.service;

import tori_meri.courseservice.dto.AuthResponse;
import tori_meri.courseservice.dto.UserCreateRequest;
import tori_meri.courseservice.dto.UserResponse;
import jakarta.ws.rs.core.Response;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.admin.client.resource.UsersResource;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class KeyCloakService {

    private final Keycloak keycloak;
    private final RestTemplate restTemplate;

    @Value("${keycloak.auth-server-url}")
    private String serverUrl;

    @Value("${keycloak.realm}")
    private String realm;

    @Value("${keycloak.resource}")
    private String clientId;

    @Value("${keycloak.credentials.secret}")
    private String clientSecret;

    public AuthResponse authenticate(String username, String password) {
        log.info("Authenticating user: {}", username);

        String tokenUrl = serverUrl + "/realms/" + realm + "/protocol/openid-connect/token";

        MultiValueMap<String, String> requestBody = new LinkedMultiValueMap<>();
        requestBody.add("client_id", clientId);
        requestBody.add("client_secret", clientSecret);
        requestBody.add("username", username);
        requestBody.add("password", password);
        requestBody.add("grant_type", "password");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(requestBody, headers);

        ResponseEntity<AuthResponse> response = restTemplate.postForEntity(tokenUrl, request, AuthResponse.class);

        log.info("User {} authenticated successfully", username);
        return response.getBody();
    }

    public AuthResponse refreshToken(String refreshToken) {
        log.info("Refreshing token");

        String tokenUrl = serverUrl + "/realms/" + realm + "/protocol/openid-connect/token";

        MultiValueMap<String, String> requestBody = new LinkedMultiValueMap<>();
        requestBody.add("client_id", clientId);
        requestBody.add("client_secret", clientSecret);
        requestBody.add("refresh_token", refreshToken);
        requestBody.add("grant_type", "refresh_token");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(requestBody, headers);

        ResponseEntity<AuthResponse> response = restTemplate.postForEntity(tokenUrl, request, AuthResponse.class);

        log.info("Token refreshed successfully");
        return response.getBody();
    }

    public UserResponse createUser(UserCreateRequest request, String currentUsername) {
        log.info("Creating new user by admin: {}", currentUsername);

        UsersResource usersResource = getUsersResource();

        UserRepresentation user = new UserRepresentation();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEnabled(true);

        // Set password
        CredentialRepresentation credential = new CredentialRepresentation();
        credential.setType(CredentialRepresentation.PASSWORD);
        credential.setValue(request.getPassword());
        credential.setTemporary(false);
        user.setCredentials(Collections.singletonList(credential));

        Response response = usersResource.create(user);

        if (response.getStatus() != 201) {
            log.error("Failed to create user: {}", response.getStatusInfo().getReasonPhrase());
            throw new RuntimeException("Failed to create user: " + response.getStatusInfo().getReasonPhrase());
        }

        String userId = getCreatedUserId(response);

        // Assign roles
        if (request.getRoles() != null && !request.getRoles().isEmpty()) {
            assignRolesToUser(userId, request.getRoles());
        }

        log.info("User created successfully with ID: {}", userId);
        return getUserById(userId);
    }

    public UserResponse updateUser(String userId, UserCreateRequest request, String currentUsername) {
        log.info("Updating user {} by: {}", userId, currentUsername);

        UsersResource usersResource = getUsersResource();
        UserRepresentation user = usersResource.get(userId).toRepresentation();

        user.setEmail(request.getEmail());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());

        usersResource.get(userId).update(user);

        log.info("User {} updated successfully by {}", userId, currentUsername);
        return getUserById(userId);
    }

    public void updatePassword(String userId, String newPassword, String currentUsername) {
        log.info("Updating password for user {} by: {}", userId, currentUsername);

        UsersResource usersResource = getUsersResource();

        CredentialRepresentation credential = new CredentialRepresentation();
        credential.setType(CredentialRepresentation.PASSWORD);
        credential.setValue(newPassword);
        credential.setTemporary(false);

        usersResource.get(userId).resetPassword(credential);

        log.info("Password updated successfully for user {} by {}", userId, currentUsername);
    }

    public void assignRoles(String userId, List<String> roles, String currentUsername) {
        log.info("Assigning roles to user {} by: {}", userId, currentUsername);
        assignRolesToUser(userId, roles);
        log.info("Roles assigned successfully to user {} by {}", userId, currentUsername);
    }

    public UserResponse getUserById(String userId) {
        UsersResource usersResource = getUsersResource();
        UserRepresentation user = usersResource.get(userId).toRepresentation();

        List<String> roles = getUserRoles(userId);

        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .enabled(user.isEnabled())
                .roles(roles)
                .build();
    }

    public List<UserResponse> getAllUsers() {
        UsersResource usersResource = getUsersResource();
        List<UserRepresentation> users = usersResource.list();

        return users.stream()
                .map(user -> {
                    List<String> roles = getUserRoles(user.getId());
                    return UserResponse.builder()
                            .id(user.getId())
                            .username(user.getUsername())
                            .email(user.getEmail())
                            .firstName(user.getFirstName())
                            .lastName(user.getLastName())
                            .enabled(user.isEnabled())
                            .roles(roles)
                            .build();
                })
                .collect(Collectors.toList());
    }

    private UsersResource getUsersResource() {
        RealmResource realmResource = keycloak.realm(realm);
        return realmResource.users();
    }

    private void assignRolesToUser(String userId, List<String> roleNames) {
        UsersResource usersResource = getUsersResource();
        RealmResource realmResource = keycloak.realm(realm);

        List<RoleRepresentation> rolesToAssign = roleNames.stream()
                .map(roleName -> realmResource.roles().get(roleName).toRepresentation())
                .collect(Collectors.toList());

        usersResource.get(userId).roles().realmLevel().add(rolesToAssign);
    }

    private List<String> getUserRoles(String userId) {
        UsersResource usersResource = getUsersResource();
        RealmResource realmResource = keycloak.realm(realm);

        return usersResource.get(userId).roles().realmLevel().listAll().stream()
                .map(RoleRepresentation::getName)
                .collect(Collectors.toList());
    }

    private String getCreatedUserId(Response response) {
        String location = response.getLocation().toString();
        return location.substring(location.lastIndexOf("/") + 1);
    }
}