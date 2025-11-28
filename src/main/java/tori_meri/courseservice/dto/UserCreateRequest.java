package tori_meri.courseservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "User creation request")
public class UserCreateRequest {

    @NotBlank(message = "Username is mandatory")
    @Schema(description = "Username", example = "newuser", required = true)
    private String username;

    @NotBlank(message = "Email is mandatory")
    @Email(message = "Email should be valid")
    @Schema(description = "Email", example = "newuser@example.com", required = true)
    private String email;

    @NotBlank(message = "First name is mandatory")
    @Schema(description = "First name", example = "John", required = true)
    private String firstName;

    @NotBlank(message = "Last name is mandatory")
    @Schema(description = "Last name", example = "Doe", required = true)
    private String lastName;

    @NotBlank(message = "Password is mandatory")
    @Schema(description = "Password", example = "password123", required = true)
    private String password;

    @Schema(description = "User roles", example = "[\"ROLE_USER\"]")
    private List<String> roles;
}