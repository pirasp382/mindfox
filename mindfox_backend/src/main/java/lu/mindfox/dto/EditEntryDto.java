package lu.mindfox.dto;

import java.util.HashSet;
import java.util.Set;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class EditEntryDto {

    @NotNull(message = "Id should not be null")
    private Long id;

    private String title;

    private String content;

    private Set<TagDto> tagList = new HashSet<>();
}
