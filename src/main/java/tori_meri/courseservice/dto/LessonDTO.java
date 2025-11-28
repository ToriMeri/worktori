package tori_meri.courseservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Lesson data transfer object")
public class LessonDTO {

    @Schema(description = "Lesson ID", example = "1")
    private Long id;

    @NotBlank(message = "Title is mandatory")
    @Schema(description = "Lesson title", example = "Introduction to Spring Security", required = true)
    private String title;

    @Schema(description = "Lesson content", example = "Learn about Spring Security configuration")
    private String content;

    @NotNull(message = "Order index is mandatory")
    @Schema(description = "Lesson order in the chapter", example = "1", required = true)
    private Integer orderIndex;

    @Schema(description = "Creation timestamp")
    private LocalDateTime createdAt;

    @Schema(description = "Last update timestamp")
    private LocalDateTime updatedAt;

    @Schema(description = "Chapter ID that this lesson belongs to", example = "1")
    private Long chapterId;

    @Builder.Default
    @Schema(description = "List of attachments in the lesson")
    private List<AttachmentDTO> attachments = new ArrayList<>();
}