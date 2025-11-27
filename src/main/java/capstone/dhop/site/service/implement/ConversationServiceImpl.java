package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.request.chat.ConversationRequest;
import capstone.dhop.site.dto.request.chat.SearchUserRequest;
import capstone.dhop.site.dto.response.chat.ConversationResponse;
import capstone.dhop.site.dto.response.chat.ConversationSearchResult;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.mapper.ConversationMapper;
import capstone.dhop.site.model.User;
import capstone.dhop.site.model.nosql.Conversation;
import capstone.dhop.site.model.nosql.ParticipantInfo;
import capstone.dhop.site.repository.UserRepository;
import capstone.dhop.site.repository.nosql.ChatRepository;
import capstone.dhop.site.repository.nosql.ConversationRepository;
import capstone.dhop.site.repository.specification.ConversationSpecification;
import capstone.dhop.site.service.interfaces.AuthService;
import capstone.dhop.site.service.interfaces.ConversationService;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Conversation Service")
class ConversationServiceImpl implements ConversationService {

    private final ConversationRepository conversationRepository;
    private final AuthService authService;
    private final ConversationSpecification conversationSpecification;
    private final UserRepository userRepository;
    private final ChatRepository chatRepository;

    @Override
    public List<ConversationResponse> myConversations() {
        String currentUserUUID =
                SecurityContextHolder.getContext().getAuthentication().getName();

        List<Conversation> conversations = conversationRepository.findAllByParticipantsIdContains(currentUserUUID);

        return conversations.stream()
                .map(conversation -> ConversationMapper.build(conversation, chatRepository))
                .toList();
    }

    @Override
    public ConversationResponse create(ConversationRequest request) {
        User user = userRepository
                .findByUserUUID(
                        SecurityContextHolder.getContext().getAuthentication().getName())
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
                            ConversationMapper.buildParticipantInfo(participantInfo),
                            ConversationMapper.buildParticipantInfo(user));

                    return conversationRepository.save(
                            ConversationMapper.buildConversation(request, participantHash, participantInfos));
                });

        return ConversationMapper.build(conversation, chatRepository);
    }

    @Override
    public ConversationResponse getConversation(String conversationId) {
        return conversationRepository
                .findById(conversationId)
                .map(conversation -> ConversationMapper.build(conversation, chatRepository))
                .orElseThrow(() -> new ApplicationException(ErrorConstant.CONVERSATION_NOT_FOUND));
    }

    @Override
    public List<ConversationSearchResult> search(SearchUserRequest request) {
        String currentUserUUID = authService.getCurrentUser().getUserUUID();
        String keyword = request.getKeyword() == null ? "" : request.getKeyword();
        return conversationSpecification.searchConversationOfUser(currentUserUUID, keyword);
    }

    @Override
    public void updateParticipantsInfo(String userUUID, String newAvatar, String newName) {
        conversationSpecification.updateConversationParticipants(userUUID, newAvatar, newName);
    }

    @Override
    public void reportConversation(String conversationId) {
        Conversation conversation = conversationRepository
                .findById(conversationId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.CONVERSATION_NOT_FOUND));
        conversation.setReport(true);
        conversationRepository.save(conversation);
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
}
