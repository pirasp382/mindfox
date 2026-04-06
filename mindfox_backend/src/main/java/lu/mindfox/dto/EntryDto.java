package lu.mindfox.dto;

import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder

public class EntryDto {

    private Long id;

    private String title;

    private String content;

    private LocalDateTime createdDateTime;

    private List<TagDto> tagList;

    private List<MoodEntryDto> moodList;
}
