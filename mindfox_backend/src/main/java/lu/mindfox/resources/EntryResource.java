package lu.mindfox.resources;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import io.quarkus.panache.common.Page;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;
import lu.mindfox.dto.AddEntryDto;
import lu.mindfox.dto.EditEntryDto;
import lu.mindfox.dto.EntryResponseDto;
import lu.mindfox.dto.Message;
import lu.mindfox.dto.TagDto;
import lu.mindfox.entity.EntryEntity;
import lu.mindfox.entity.EntryTagEntity;
import lu.mindfox.enums.EntrySortValue;
import lu.mindfox.enums.Severity;
import lu.mindfox.mapper.EntryMapper;
import lu.mindfox.repositories.EntryRepository;
import lu.mindfox.repositories.TagRepository;
import lu.mindfox.repositories.UserRepository;
import lu.mindfox.services.EntryService;
import lu.mindfox.util.TokenManager;

@Path("/entry")
public class EntryResource {

    @Inject
    TokenManager tokenManager;

    @GET
    public Response getAllEntries(@HeaderParam("Authorization") final String token,
            @QueryParam("pageSize") final Integer pageSize,
            @QueryParam("pageIndex") final Integer pageIndex, @QueryParam("sortValue") final String sortValue,
            @QueryParam("sortDirection") final String sortDirection) {
        final var errorlist = tokenManager.validateToken(token);
        if (!errorlist.isEmpty()) {
            return Response.status(Status.BAD_REQUEST).entity(errorlist).build();
        }
        final var user = UserRepository.getUserByUsername(tokenManager.getUsername(token));
        final var totalCount = user.getEntries().size();
        final var entryList = EntryEntity.find("user.id", EntrySortValue.from(sortValue).toPanacheSort(sortDirection),
                user.getId())
                .page(Page.of(pageIndex - 1, pageSize))
                .list()
                .stream()
                .map(EntryEntity.class::cast)
                .map(EntryMapper::mapToEntryDto).toList();
        final var entryResponse = EntryResponseDto.builder()
                .entries(entryList)
                .totalCount(totalCount)
                .build();
        return Response.ok(entryResponse)
                .build();
    }

    @GET
    @Path("/{id}")
    public Response getEntryById(@HeaderParam("Authorization") final String token,
            @PathParam("id") final Long id) {
        final var errorlist = tokenManager.validateToken(token);
        if (!errorlist.isEmpty()) {
            return Response.status(Status.BAD_REQUEST).entity(errorlist).build();
        }
        final var user = UserRepository.getUserByUsername(tokenManager.getUsername(token));
        final var entryOptional = EntryRepository.getEntryByIdAndUser(user, id);
        if (entryOptional.isEmpty()) {
            final var error = List.of(
                    Message.builder()
                            .content("Entry does not exist")
                            .severity(Severity.ERROR)
                            .build());
            return Response.status(Status.BAD_REQUEST).entity(error).build();
        }
        final var entry = EntryMapper.mapToEntryDto(entryOptional.get());
        return Response.ok(entry).build();
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public Response deleteEntryById(@HeaderParam("Authorization") final String token,
            @PathParam("id") final Long id) {
        final var errorlist = tokenManager.validateToken(token);
        if (!errorlist.isEmpty()) {
            return Response.status(Status.BAD_REQUEST).entity(errorlist).build();
        }
        final var user = UserRepository.getUserByUsername(tokenManager.getUsername(token));
        final var entryOptional = EntryRepository.getEntryByIdAndUser(user, id);
        if (entryOptional.isEmpty()) {
            final var error = List.of(
                    Message.builder()
                            .content("Entry does not exist")
                            .severity(Severity.ERROR)
                            .build());
            return Response.status(Status.BAD_REQUEST).entity(error).build();
        }
        final var entry = entryOptional.get();
        entry.delete();
        return Response.ok(Message.builder()
                .content("Entry deleted")
                .severity(Severity.INFO)
                .build()).build();
    }

    @POST
    @Transactional
    public Response addEntry(@HeaderParam("Authorization") final String token,
            @Valid final AddEntryDto entryDto) {
        final var errorlist = tokenManager.validateToken(token);
        if (!errorlist.isEmpty()) {
            return Response.status(Status.BAD_REQUEST).entity(errorlist).build();
        }
        final var user = UserRepository.getUserByUsername(tokenManager.getUsername(token));
        final var result = EntryService.addNewEntryService(entryDto, user);
        return Response.ok(result).build();
    }

    @PUT
    @Transactional
    public Response editEntry(@HeaderParam("Authorization") final String token,
            @Valid final EditEntryDto entryDto) {
        final var errorlist = tokenManager.validateToken(token);
        if (!errorlist.isEmpty()) {
            return Response.status(Status.BAD_REQUEST).entity(errorlist).build();
        }
        final var user = UserRepository.getUserByUsername(tokenManager.getUsername(token));
        final var entryOptional = EntryRepository.getEntryByIdAndUser(user, entryDto.getId());
        if (entryOptional.isEmpty()) {
            final var error = List.of(
                    Message.builder()
                            .content("Entry does not exist")
                            .severity(Severity.ERROR)
                            .build());
            return Response.status(Status.BAD_REQUEST).entity(error).build();
        }
        final var entry = entryOptional.get();
        if (entryDto.getTitle() != null && !entryDto.getTitle().isEmpty()) {
            entry.setTitle(entryDto.getTitle());
        }
        if (entryDto.getContent() != null && !entryDto.getContent().isEmpty()) {
            entry.setContent(entryDto.getContent());
        }
        if (entryDto.getTagList() != null) {
            updateEntryTags(entry, entryDto.getTagList());
        }
        entry.persist();
        final var result = EntryMapper.mapToEntryDto(entry);
        return Response.ok(result).build();
    }

    private void updateEntryTags(
            final EntryEntity entry,
            final Set<TagDto> newTags) {
        final Set<EntryTagEntity> existingLinks = new HashSet<>(entry.getEntryTags());

        final Map<String, TagDto> incomingByTitle = newTags.stream()
                .collect(Collectors.toMap(
                        TagDto::getTitle,
                        Function.identity()));

        existingLinks.stream()
                .filter(link -> !incomingByTitle.containsKey(link.getTag().getTitle()))
                .forEach(link -> {
                    entry.getEntryTags().remove(link);
                    link.delete();
                });

        for (TagDto tagDto : newTags) {
            boolean alreadyExists = existingLinks.stream()
                    .anyMatch(link -> link.getTag().getTitle().equals(tagDto.getTitle()));

            if (!alreadyExists) {
                final var tag = TagRepository.getTagByTitle(tagDto.getTitle())
                        .orElseGet(() -> EntryService.createNewTag(tagDto.getTitle()));

                EntryTagEntity newLink = EntryTagEntity.builder()
                        .entry(entry)
                        .tag(tag)
                        .color(tagDto.getColor())
                        .build();

                newLink.persist();
            }
        }
    }

}
