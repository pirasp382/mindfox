package lu.mindfox.mapper;

import java.util.List;
import java.util.Set;

import lombok.experimental.UtilityClass;
import lu.mindfox.dto.AddEntryDto;
import lu.mindfox.dto.EntryDto;
import lu.mindfox.dto.MoodEntryDto;
import lu.mindfox.dto.TagDto;
import lu.mindfox.entity.EntryEntity;
import lu.mindfox.entity.EntryTagEntity;
import lu.mindfox.entity.MoodEntryEntity;
import lu.mindfox.entity.UserEntity;

@UtilityClass
public class EntryMapper {

    public EntryDto mapToEntryDto(final EntryEntity entity) {
        return EntryDto.builder()
                .id(entity.getId())
                .title(entity.getTitle())
                .content(entity.getContent())
                .createdDateTime(entity.getCreatedAt())
                .tagList(mapToTagDtoList(entity.getEntryTags()))
                .moodList(mapToMoodEntryDtoList(entity.getMoodEntries()))
                .build();
    }

    public EntryEntity mapToEntity(final AddEntryDto addEntryDto, final UserEntity userEntity) {
        return EntryEntity.builder()
                .title(addEntryDto.getTitle())
                .content(addEntryDto.getContent())
                .user(userEntity)
                .build();
    }

    private static List<TagDto> mapToTagDtoList(final Set<EntryTagEntity> tags) {
        return tags.stream()
                .map(item -> TagDto.builder()
                        .title(item.tag.getTitle())
                        .color(item.getColor())
                        .build())
                .toList();
    }

    private static List<MoodEntryDto> mapToMoodEntryDtoList(final Set<MoodEntryEntity> moodEntryEntities) {
        return moodEntryEntities.stream()
                .map(item -> MoodEntryDto.builder()
                        .score(item.getScore())
                        .build())
                .toList();
    }
}
