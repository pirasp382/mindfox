package lu.mindfox.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class EntryResponseDto {

    private List<EntryDto> entries;
    private Integer totalCount;

}
