package tori_meri.courseservice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Authentication response")
public class AuthResponse {

    @Schema(description = "Access token")
    @JsonProperty("access_token")
    private String accessToken;

    @Schema(description = "Refresh token")
    @JsonProperty("refresh_token")
    private String refreshToken;

    @Schema(description = "Token type")
    @JsonProperty("token_type")
    private String tokenType;

    @Schema(description = "Expires in seconds")
    @JsonProperty("expires_in")
    private Integer expiresIn;

    @Schema(description = "Refresh expires in seconds")
    @JsonProperty("refresh_expires_in")
    private Integer refreshExpiresIn;

    @Schema(description = "User roles")
    private String scope;
}