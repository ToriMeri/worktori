package tori_meri.courseservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "File upload response")
public class FileUploadResponse {

    @Schema(description = "File name")
    private String fileName;

    @Schema(description = "File URL")
    private String fileUrl;

    @Schema(description = "File size in bytes")
    private Long fileSize;

    @Schema(description = "Content type")
    private String contentType;

    @Schema(description = "Attachment ID")
    private Long attachmentId;
}