package lu.mindfox.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lu.mindfox.enums.Severity;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class Message {

    private String content;
    private Severity severity;
}
