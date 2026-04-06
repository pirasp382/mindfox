package lu.mindfox.services;

import java.util.ArrayList;
import java.util.List;

import lu.mindfox.dto.AddEntryDto;
import lu.mindfox.dto.Message;
import lu.mindfox.dto.TagDto;
import lu.mindfox.entity.EntryEntity;
import lu.mindfox.entity.EntryTagEntity;
import lu.mindfox.entity.TagEntity;
import lu.mindfox.entity.UserEntity;
import lu.mindfox.enums.Severity;
import lu.mindfox.mapper.EntryMapper;
import lu.mindfox.repositories.TagRepository;

public class EntryService {

    public static List<Message> addNewEntryService(final AddEntryDto entryDto, final UserEntity user) {
        final ArrayList<Message> messageList = new ArrayList<>();
        final var entryEntity = EntryMapper.mapToEntity(entryDto, user);
        try {
            entryEntity.persist();
        } catch (Exception e) {
            messageList.add(Message.builder()
                    .content("Entity Persits Error")
                    .severity(Severity.ERROR)
                    .build());
            return messageList;
        }
        try {
            entryDto.getTags().stream()
                    .forEach(tag -> handleTagForEntry(entryEntity, tag));
        } catch (Exception e) {
            messageList.add(Message.builder()
                    .content("Tag Persits Error")
                    .severity(Severity.ERROR)
                    .build());
            return messageList;
        }
        messageList.add(
                Message.builder()
                        .content("Entry created")
                        .severity(Severity.INFO)
                        .build());
        return messageList;
    }

    private static void handleTagForEntry(final EntryEntity entity, final TagDto tagDto) {
        final TagEntity tag = TagRepository.getTagByTitle(tagDto.getTitle())
                .orElseGet(() -> createNewTag(tagDto.getTitle()));
        final EntryTagEntity entryTag = EntryTagEntity.builder()
                .entry(entity)
                .tag(tag)
                .color(tagDto.getColor())
                .build();
        entryTag.persist();
    }

    public static TagEntity createNewTag(final String title) {
        final TagEntity tag = TagEntity.builder()
                .title(title)
                .build();
        tag.persist();
        return tag;
    }

}
