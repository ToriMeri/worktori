package tori_meri.courseservice.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Chapter data transfer object")
public class ChapterDTO {

    @Schema(description = "Chapter ID", example = "1")
    private Long id;

    @NotBlank(message = "Title is mandatory")
    @Size(min = 3, max = 255, message = "Title must be between 3 and 255 characters")
    @Schema(description = "Chapter title", example = "Introduction to Spring Boot", required = true)
    private String title;

    @Schema(description = "Chapter content", example = "Spring Boot makes it easy to create stand-alone Spring applications")
    private String content;

    @NotNull(message = "Order index is mandatory")
    @Schema(description = "Chapter order in the course", example = "1", required = true)
    private Integer orderIndex;

    @Schema(description = "Creation timestamp")
    private LocalDateTime createdAt;

    @Schema(description = "Last update timestamp")
    private LocalDateTime updatedAt;

    @Schema(description = "Course ID that this chapter belongs to", example = "1")
    private Long courseId;
}