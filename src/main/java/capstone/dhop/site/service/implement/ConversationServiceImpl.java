package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.request.chat.ConversationRequest;
import capstone.dhop.site.dto.request.chat.SearchUserRequest;
import capstone.dhop.site.dto.response.chat.ConversationResponse;
import capstone.dhop.site.dto.response.chat.ConversationSearchResult;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.User;
import capstone.dhop.site.model.nosql.Conversation;
import capstone.dhop.site.model.nosql.ParticipantInfo;
import capstone.dhop.site.repository.UserRepository;
import capstone.dhop.site.repository.nosql.ConversationRepository;
import capstone.dhop.site.repository.specification.ConversationSpecification;
import capstone.dhop.site.service.interfaces.AuthService;
import capstone.dhop.site.service.interfaces.ConversationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Conversation Service")
class ConversationServiceImpl implements ConversationService {

    private final ConversationRepository conversationRepository;
    private final AuthService authService;
    private final ConversationSpecification conversationSpecification;
    private final UserRepository userRepository;

    @Override
    public List<ConversationResponse> myConversations() {
        String currentUserUUID =
                SecurityContextHolder.getContext().getAuthentication().getName();

        List<Conversation> conversations = conversationRepository.findAllByParticipantsIdContains(currentUserUUID);

        return conversations.stream().map(this::toConversationResponse).toList();
    }

    @Override
    public ConversationResponse create(ConversationRequest request) {
        String userUUID = SecurityContextHolder.getContext().getAuthentication().getName();

        User user = userRepository
                .findByUserUUID(userUUID)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));

        User participantInfo = userRepository
                .findByUserUUID(request.getParticipantIds().get(0))
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));

        ArrayList<String> userIds = new ArrayList<>(List.of(user.getUserUUID(), participantInfo.getUserUUID()));

        String participantHash =
                generateParticipantHash(userIds.stream().sorted().toList());

        var conversation = conversationRepository
                .findByParticipantsHash(participantHash)
                .orElseGet(() -> {
                    List<ParticipantInfo> participantInfos = List.of(
                            ParticipantInfo.builder()
                                    .userUUID(participantInfo.getUserUUID())
                                    .avatar(participantInfo.getAvatar())
                                    .name(participantInfo.getName())
                                    .build(),
                            ParticipantInfo.builder()
                                    .userUUID(user.getUserUUID())
                                    .avatar(user.getAvatar())
                                    .name(user.getName())
                                    .build());

                    // Build conversation info
                    Conversation newConversation = Conversation.builder()
                            .type(request.getType())
                            .participantsHash(participantHash)
                            .modifiedDate(Instant.now())
                            .createdDate(Instant.now())
                            .participants(participantInfos)
                            .build();

                    return conversationRepository.save(newConversation);
                });
        return toConversationResponse(conversation);
    }

    @Override
    public List<ConversationSearchResult> search(SearchUserRequest request) {
        String currentUserUUID = authService.getCurrentUser().getUserUUID();
        String keyword = request.getKeyword() == null ? "" : request.getKeyword();
        return conversationSpecification.searchConversationOfUser(currentUserUUID, keyword);
    }

    @Override
    public void updateParticipantsInfo(String userUUID, String newAvatar, String newName) {
        try {
            log.info("Starting to update participant info for user: {}", userUUID);

            List<Conversation> conversations = conversationRepository.findAllByParticipantsIdContains(userUUID);

            if (conversations.isEmpty()) {
                log.info("No conversations found for user: {}", userUUID);
                return;
            }

            int updatedCount = 0;
            for (Conversation conversation : conversations) {
                List<ParticipantInfo> participants = conversation.getParticipants();

                boolean hasChanges = false;
                for (ParticipantInfo participant : participants) {
                    if (userUUID.equals(participant.getUserUUID())) {
                        if (!Objects.equals(participant.getAvatar(), newAvatar)
                                || !Objects.equals(participant.getName(), newName)) {
                            participant.setAvatar(newAvatar);
                            participant.setName(newName);
                            hasChanges = true;
                        }
                    }
                }

                if (hasChanges) {
                    conversation.setModifiedDate(Instant.now());
                    updatedCount++;
                }
            }

            if (updatedCount > 0) {
                conversationRepository.saveAll(conversations);
                log.info("Successfully updated {} conversations for user: {}", updatedCount, userUUID);
            } else {
                log.info("No changes needed for user: {}", userUUID);
            }

        } catch (Exception e) {
            log.error("Error updating participant info for user {}: {}", userUUID, e.getMessage(), e);
            throw e; // Re-throw để có thể retry nếu cần
        }
    }


    private String generateParticipantHash(List<String> ids) {
        String rawUserUUID = ids.stream().sorted().collect(Collectors.joining("_"));

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hashBytes = digest.digest(rawUserUUID.getBytes(StandardCharsets.UTF_8));

            return Base64.getUrlEncoder().withoutPadding().encodeToString(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            return rawUserUUID;
        }
    }

    private ConversationResponse toConversationResponse(Conversation conversation) {
        if (conversation == null) {
            return null;
        }

        String currentUserUUID =
                SecurityContextHolder.getContext().getAuthentication().getName();

        List<ParticipantInfo> participants = conversation.getParticipants();

        ConversationResponse conversationResponse = new ConversationResponse();
        conversationResponse.setId(conversation.getId());
        conversationResponse.setParticipantsHash(conversation.getParticipantsHash());
        conversationResponse.setParticipants(participants);
        conversationResponse.setCreatedDate(conversation.getCreatedDate());
        conversationResponse.setModifiedDate(conversation.getModifiedDate());

        participants.stream()
                .filter(participantInfo -> !currentUserUUID.equals(participantInfo.getUserUUID()))
                .findFirst()
                .ifPresent(participantInfo -> {
                    conversationResponse.setConversationAvatar(participantInfo.getAvatar());
                    conversationResponse.setConversationName(participantInfo.getName());
                });

        return conversationResponse;
    }
}
