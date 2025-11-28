package tori_meri.courseservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Attachment data transfer object")
public class AttachmentDTO {

    @Schema(description = "Attachment ID", example = "1")
    private Long id;

    @NotBlank(message = "Name is mandatory")
    @Schema(description = "Attachment name", example = "lecture_notes.pdf", required = true)
    private String name;

    @Schema(description = "Attachment URL")
    private String url;

    @Schema(description = "File size in bytes")
    private Long fileSize;

    @Schema(description = "Content type")
    private String contentType;

    @Schema(description = "Creation timestamp")
    private LocalDateTime createdTime;

    @Schema(description = "Lesson ID that this attachment belongs to", example = "1")
    private Long lessonId;
}