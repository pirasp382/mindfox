package lu.mindfox.dto;

import java.util.HashSet;
import java.util.Set;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder

public class AddEntryDto {

    @NotBlank(message = "Title must not be blank")
    @Size(max = 100, message = "Title too long")
    private String title;

    @Size(max = 10_000, message = "Content too long")
    private String content;

    private Set<TagDto> tags = new HashSet<>();
}
