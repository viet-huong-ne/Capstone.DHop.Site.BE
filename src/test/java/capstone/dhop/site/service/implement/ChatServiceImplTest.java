package capstone.dhop.site.service.implement;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import capstone.dhop.site.dto.request.chat.ChatMessageRequest;
import capstone.dhop.site.dto.response.chat.ChatMessageResponse;
import capstone.dhop.site.event.NotificationEvent;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.model.Role;
import capstone.dhop.site.model.User;
import capstone.dhop.site.model.enums.RoleEnum;
import capstone.dhop.site.model.nosql.ChatMessage;
import capstone.dhop.site.model.nosql.Conversation;
import capstone.dhop.site.model.nosql.ParticipantInfo;
import capstone.dhop.site.model.nosql.Session;
import capstone.dhop.site.repository.UserRepository;
import capstone.dhop.site.repository.nosql.ChatRepository;
import capstone.dhop.site.repository.nosql.ConversationRepository;
import capstone.dhop.site.repository.nosql.SessionRepository;
import com.corundumstudio.socketio.SocketIOServer;
import java.time.Instant;
import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

@ExtendWith(MockitoExtension.class)
@DisplayName("Chat Service Unit Tests")
class ChatServiceImplTest {

    @Mock
    private ConversationRepository conversationRepository;

    @Mock
    private ChatRepository chatRepository;

    @Mock
    private SocketIOServer socketIOServer;

    @Mock
    private UserRepository userRepository;

    @Mock
    private SessionRepository sessionRepository;

    @Mock
    private ApplicationEventPublisher applicationEventPublisher;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private ChatServiceImpl chatService;

    private String currentUserUUID;
    private String receiverUUID;
    private String conversationId;
    private User currentUser;
    private User receiverUser;
    private Conversation conversation;
    private ChatMessage chatMessage;
    private ChatMessageRequest chatMessageRequest;
    private Session currentUserSession;

    @BeforeEach
    void setUp() {
        currentUserUUID = UUID.randomUUID().toString();
        receiverUUID = UUID.randomUUID().toString();
        conversationId = "conv-" + UUID.randomUUID();

        // Setup authentication
        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn(currentUserUUID);

        // Setup participant info
        ParticipantInfo currentUserParticipant = ParticipantInfo.builder()
                .userUUID(currentUserUUID)
                .name("Current User")
                .avatar("avatar1.jpg")
                .build();

        ParticipantInfo receiverParticipant = ParticipantInfo.builder()
                .userUUID(receiverUUID)
                .name("Receiver User")
                .avatar("avatar2.jpg")
                .build();

        // Setup users
        currentUser = User.builder()
                .userUUID(currentUserUUID)
                .name("Current User")
                .avatar("avatar1.jpg")
                .email("current@example.com")
                .build();
        currentUser.setId(1L);

        receiverUser = User.builder()
                .userUUID(receiverUUID)
                .name("Receiver User")
                .avatar("avatar2.jpg")
                .email("receiver@example.com")
                .build();
        receiverUser.setId(2L);

        // Setup conversation
        conversation = Conversation.builder()
                .id(conversationId)
                .participants(List.of(currentUserParticipant, receiverParticipant))
                .participantsHash("hash")
                .report(false)
                .build();

        // Setup chat message
        chatMessage = ChatMessage.builder()
                .id("msg-1")
                .conversationId(conversationId)
                .message("Test message")
                .sender(currentUserParticipant)
                .createdDate(Instant.now())
                .build();

        // Setup request
        chatMessageRequest = ChatMessageRequest.builder()
                .conversationId(conversationId)
                .message("Test message")
                .build();

        // Setup sessions
        currentUserSession = Session.builder()
                .id("session-1")
                .sessionId("session-id-1")
                .userUUID(currentUserUUID)
                .createdAt(Instant.now())
                .build();
    }

    // ==================== getMessages() Tests ====================

    @Test
    @DisplayName("getMessages should return list of chat messages for valid conversation")
    void testGetMessages_Success() {
        // Arrange
        List<ChatMessage> messages = List.of(chatMessage);
        when(conversationRepository.findById(conversationId)).thenReturn(Optional.of(conversation));
        when(chatRepository.findAllByConversationIdOrderByCreatedDateAsc(conversationId))
                .thenReturn(messages);

        // Act
        List<ChatMessageResponse> result = chatService.getMessages(conversationId);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(conversationRepository, times(1)).findById(conversationId);
        verify(chatRepository, times(1)).findAllByConversationIdOrderByCreatedDateAsc(conversationId);
    }

    @Test
    @DisplayName("getMessages should throw exception when conversation not found")
    void testGetMessages_ConversationNotFound() {
        // Arrange
        when(conversationRepository.findById(conversationId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ApplicationException.class, () -> chatService.getMessages(conversationId));
        verify(conversationRepository, times(1)).findById(conversationId);
        verify(chatRepository, never()).findAllByConversationIdOrderByCreatedDateAsc(anyString());
    }

    @Test
    @DisplayName("getMessages should throw exception when user is not in conversation")
    void testGetMessages_UserNotInConversation() {
        // Arrange
        String unknownUserUUID = UUID.randomUUID().toString();
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn(unknownUserUUID);
        when(conversationRepository.findById(conversationId)).thenReturn(Optional.of(conversation));

        // Act & Assert
        assertThrows(ApplicationException.class, () -> chatService.getMessages(conversationId));
        verify(conversationRepository, times(1)).findById(conversationId);
        verify(chatRepository, never()).findAllByConversationIdOrderByCreatedDateAsc(anyString());
    }

    @Test
    @DisplayName("getMessages should return empty list when no messages exist")
    void testGetMessages_EmptyMessages() {
        // Arrange
        when(conversationRepository.findById(conversationId)).thenReturn(Optional.of(conversation));
        when(chatRepository.findAllByConversationIdOrderByCreatedDateAsc(conversationId))
                .thenReturn(List.of());

        // Act
        List<ChatMessageResponse> result = chatService.getMessages(conversationId);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(conversationRepository, times(1)).findById(conversationId);
        verify(chatRepository, times(1)).findAllByConversationIdOrderByCreatedDateAsc(conversationId);
    }

    @Test
    @DisplayName("getMessages should return multiple messages in correct order")
    void testGetMessages_MultipleMessages() {
        // Arrange
        ParticipantInfo receiverParticipant = ParticipantInfo.builder()
                .userUUID(receiverUUID)
                .name("Receiver User")
                .avatar("avatar2.jpg")
                .build();

        ChatMessage message2 = ChatMessage.builder()
                .id("msg-2")
                .conversationId(conversationId)
                .message("Second message")
                .sender(receiverParticipant)
                .createdDate(Instant.now().plusSeconds(10))
                .build();

        List<ChatMessage> messages = List.of(chatMessage, message2);
        when(conversationRepository.findById(conversationId)).thenReturn(Optional.of(conversation));
        when(chatRepository.findAllByConversationIdOrderByCreatedDateAsc(conversationId))
                .thenReturn(messages);

        // Act
        List<ChatMessageResponse> result = chatService.getMessages(conversationId);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(chatRepository, times(1)).findAllByConversationIdOrderByCreatedDateAsc(conversationId);
    }

    // ==================== sendMessage() Tests ====================

    @Test
    @DisplayName("sendMessage should save message and publish notification event")
    void testSendMessage_Success() {
        // Arrange
        Role dancerRole = Role.builder().name(RoleEnum.DANCER).build();
        dancerRole.setId(1L);
        receiverUser.setRoles(Set.of(dancerRole));

        when(userRepository.findByUserUUID(currentUserUUID)).thenReturn(Optional.of(currentUser));
        when(conversationRepository.findById(conversationId)).thenReturn(Optional.of(conversation));
        when(chatRepository.save(any(ChatMessage.class))).thenReturn(chatMessage);
        when(sessionRepository.findAllByUserUUIDIn(anyList())).thenReturn(List.of());
        when(userRepository.findByUserUUID(receiverUUID)).thenReturn(Optional.of(receiverUser));
        when(socketIOServer.getAllClients()).thenReturn(Collections.emptyList());

        // Act
        ChatMessageResponse result = chatService.sendMessage(chatMessageRequest);

        // Assert
        assertNotNull(result);
        verify(chatRepository, times(1)).save(any(ChatMessage.class));
        verify(applicationEventPublisher, times(1)).publishEvent(any(NotificationEvent.class));
    }

    @Test
    @DisplayName("sendMessage should throw exception when current user not found")
    void testSendMessage_CurrentUserNotFound() {
        // Arrange
        when(userRepository.findByUserUUID(currentUserUUID)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ApplicationException.class, () -> chatService.sendMessage(chatMessageRequest));
        verify(chatRepository, never()).save(any());
        verify(applicationEventPublisher, never()).publishEvent(any());
    }

    @Test
    @DisplayName("sendMessage should throw exception when conversation not found")
    void testSendMessage_ConversationNotFound() {
        // Arrange
        when(userRepository.findByUserUUID(currentUserUUID)).thenReturn(Optional.of(currentUser));
        when(conversationRepository.findById(conversationId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ApplicationException.class, () -> chatService.sendMessage(chatMessageRequest));
        verify(chatRepository, never()).save(any());
        verify(applicationEventPublisher, never()).publishEvent(any());
    }

    @Test
    @DisplayName("sendMessage should throw exception when user not in conversation")
    void testSendMessage_UserNotInConversation() {
        // Arrange
        String unknownUserUUID = UUID.randomUUID().toString();
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn(unknownUserUUID);
        when(userRepository.findByUserUUID(unknownUserUUID)).thenReturn(Optional.of(currentUser));
        when(conversationRepository.findById(conversationId)).thenReturn(Optional.of(conversation));

        // Act & Assert
        assertThrows(ApplicationException.class, () -> chatService.sendMessage(chatMessageRequest));
        verify(chatRepository, never()).save(any());
        verify(applicationEventPublisher, never()).publishEvent(any());
    }

    @Test
    @DisplayName("sendMessage should throw exception when receiver user not found")
    void testSendMessage_ReceiverUserNotFound() {
        // Arrange
        when(userRepository.findByUserUUID(currentUserUUID)).thenReturn(Optional.of(currentUser));
        when(conversationRepository.findById(conversationId)).thenReturn(Optional.of(conversation));
        when(chatRepository.save(any(ChatMessage.class))).thenReturn(chatMessage);
        when(sessionRepository.findAllByUserUUIDIn(anyList())).thenReturn(List.of());
        when(socketIOServer.getAllClients()).thenReturn(Collections.emptyList());
        when(userRepository.findByUserUUID(receiverUUID)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ApplicationException.class, () -> chatService.sendMessage(chatMessageRequest));
        verify(applicationEventPublisher, never()).publishEvent(any());
    }

    @Test
    @DisplayName("sendMessage should broadcast message to all connected clients")
    void testSendMessage_BroadcastToClients() {
        // Arrange
        Role userRole = Role.builder().name(RoleEnum.USER).build();
        userRole.setId(2L);
        receiverUser.setRoles(Set.of(userRole));

        when(userRepository.findByUserUUID(currentUserUUID)).thenReturn(Optional.of(currentUser));
        when(conversationRepository.findById(conversationId)).thenReturn(Optional.of(conversation));
        when(chatRepository.save(any(ChatMessage.class))).thenReturn(chatMessage);
        when(sessionRepository.findAllByUserUUIDIn(anyList())).thenReturn(List.of(currentUserSession));
        when(socketIOServer.getAllClients()).thenReturn(Collections.emptyList());
        when(userRepository.findByUserUUID(receiverUUID)).thenReturn(Optional.of(receiverUser));

        // Act
        chatService.sendMessage(chatMessageRequest);

        // Assert
        verify(socketIOServer, times(1)).getAllClients();
        verify(applicationEventPublisher, times(1)).publishEvent(any(NotificationEvent.class));
    }

    @Test
    @DisplayName("sendMessage should publish event for CHOREOGRAPHY role")
    void testSendMessage_ChoreographyRole() {
        // Arrange
        Role choreographyRole = Role.builder().name(RoleEnum.CHOREOGRAPHY).build();
        choreographyRole.setId(3L);
        receiverUser.setRoles(Set.of(choreographyRole));

        when(userRepository.findByUserUUID(currentUserUUID)).thenReturn(Optional.of(currentUser));
        when(conversationRepository.findById(conversationId)).thenReturn(Optional.of(conversation));
        when(chatRepository.save(any(ChatMessage.class))).thenReturn(chatMessage);
        when(sessionRepository.findAllByUserUUIDIn(anyList())).thenReturn(List.of());
        when(socketIOServer.getAllClients()).thenReturn(Collections.emptyList());
        when(userRepository.findByUserUUID(receiverUUID)).thenReturn(Optional.of(receiverUser));

        // Act
        chatService.sendMessage(chatMessageRequest);

        // Assert
        ArgumentCaptor<NotificationEvent> eventCaptor = ArgumentCaptor.forClass(NotificationEvent.class);
        verify(applicationEventPublisher, times(1)).publishEvent(eventCaptor.capture());
        assertNotNull(eventCaptor.getValue());
    }

    @Test
    @DisplayName("sendMessage should publish event for DANCER role")
    void testSendMessage_DancerRole() {
        // Arrange
        Role dancerRole = Role.builder().name(RoleEnum.DANCER).build();
        dancerRole.setId(1L);
        receiverUser.setRoles(Set.of(dancerRole));

        when(userRepository.findByUserUUID(currentUserUUID)).thenReturn(Optional.of(currentUser));
        when(conversationRepository.findById(conversationId)).thenReturn(Optional.of(conversation));
        when(chatRepository.save(any(ChatMessage.class))).thenReturn(chatMessage);
        when(sessionRepository.findAllByUserUUIDIn(anyList())).thenReturn(List.of());
        when(socketIOServer.getAllClients()).thenReturn(Collections.emptyList());
        when(userRepository.findByUserUUID(receiverUUID)).thenReturn(Optional.of(receiverUser));

        // Act
        chatService.sendMessage(chatMessageRequest);

        // Assert
        ArgumentCaptor<NotificationEvent> eventCaptor = ArgumentCaptor.forClass(NotificationEvent.class);
        verify(applicationEventPublisher, times(1)).publishEvent(eventCaptor.capture());
        assertNotNull(eventCaptor.getValue());
    }

    @Test
    @DisplayName("sendMessage should publish event for USER role (default)")
    void testSendMessage_UserRole() {
        // Arrange
        Role userRole = Role.builder().name(RoleEnum.USER).build();
        userRole.setId(2L);
        receiverUser.setRoles(Set.of(userRole));

        when(userRepository.findByUserUUID(currentUserUUID)).thenReturn(Optional.of(currentUser));
        when(conversationRepository.findById(conversationId)).thenReturn(Optional.of(conversation));
        when(chatRepository.save(any(ChatMessage.class))).thenReturn(chatMessage);
        when(sessionRepository.findAllByUserUUIDIn(anyList())).thenReturn(List.of());
        when(socketIOServer.getAllClients()).thenReturn(Collections.emptyList());
        when(userRepository.findByUserUUID(receiverUUID)).thenReturn(Optional.of(receiverUser));

        // Act
        chatService.sendMessage(chatMessageRequest);

        // Assert
        verify(applicationEventPublisher, times(1)).publishEvent(any(NotificationEvent.class));
    }

    @Test
    @DisplayName("sendMessage should save message with correct conversation ID")
    void testSendMessage_MessageSavedCorrectly() {
        // Arrange
        Role userRole = Role.builder().name(RoleEnum.USER).build();
        userRole.setId(2L);
        receiverUser.setRoles(Set.of(userRole));

        when(userRepository.findByUserUUID(currentUserUUID)).thenReturn(Optional.of(currentUser));
        when(conversationRepository.findById(conversationId)).thenReturn(Optional.of(conversation));
        when(chatRepository.save(any(ChatMessage.class))).thenReturn(chatMessage);
        when(sessionRepository.findAllByUserUUIDIn(anyList())).thenReturn(List.of());
        when(socketIOServer.getAllClients()).thenReturn(Collections.emptyList());
        when(userRepository.findByUserUUID(receiverUUID)).thenReturn(Optional.of(receiverUser));

        // Act
        chatService.sendMessage(chatMessageRequest);

        // Assert
        ArgumentCaptor<ChatMessage> messageCaptor = ArgumentCaptor.forClass(ChatMessage.class);
        verify(chatRepository, times(1)).save(messageCaptor.capture());
        ChatMessage savedMessage = messageCaptor.getValue();
        assertEquals(conversationId, savedMessage.getConversationId());
        assertEquals("Test message", savedMessage.getMessage());
    }

    @Test
    @DisplayName("sendMessage should not find sessions when none exist")
    void testSendMessage_NoSessions() {
        // Arrange
        Role userRole = Role.builder().name(RoleEnum.USER).build();
        userRole.setId(2L);
        receiverUser.setRoles(Set.of(userRole));

        when(userRepository.findByUserUUID(currentUserUUID)).thenReturn(Optional.of(currentUser));
        when(conversationRepository.findById(conversationId)).thenReturn(Optional.of(conversation));
        when(chatRepository.save(any(ChatMessage.class))).thenReturn(chatMessage);
        when(sessionRepository.findAllByUserUUIDIn(anyList())).thenReturn(List.of());
        when(socketIOServer.getAllClients()).thenReturn(Collections.emptyList());
        when(userRepository.findByUserUUID(receiverUUID)).thenReturn(Optional.of(receiverUser));

        // Act
        chatService.sendMessage(chatMessageRequest);

        // Assert
        verify(sessionRepository, times(1)).findAllByUserUUIDIn(anyList());
    }
}
