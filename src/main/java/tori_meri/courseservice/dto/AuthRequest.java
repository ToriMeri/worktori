package tori_meri.courseservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Authentication request")
public class AuthRequest {

    @NotBlank(message = "Username is mandatory")
    @Schema(description = "Username", example = "user1", required = true)
    private String username;

    @NotBlank(message = "Password is mandatory")
    @Schema(description = "Password", example = "user123", required = true)
    private String password;
}