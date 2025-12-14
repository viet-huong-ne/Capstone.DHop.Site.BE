# ChatServiceImplTest
## Overview
Unit tests for `ChatServiceImpl` covering chat messaging, conversation management, and real-time notification functionality.
## Test Class Information
- **Package**: `capstone.dhop.site.service.implement`
- **Testing**: `ChatServiceImpl`
- **Framework**: JUnit 5 with Mockito
- **Extension**: `MockitoExtension`
- **Display Name**: "Chat Service Unit Tests"
## Mocked Dependencies
- `ConversationRepository` - Conversation data persistence
- `ChatRepository` - Chat message persistence
- `SocketIOServer` - Real-time socket communication
- `UserRepository` - User data retrieval
- `SessionRepository` - User session management
- `ApplicationEventPublisher` - Notification event publishing
- `SecurityContext` - Authentication context
- `Authentication` - User authentication
## Test Data Setup
```java
@BeforeEach
void setUp() {
    currentUserUUID = UUID.randomUUID().toString();
    receiverUUID = UUID.randomUUID().toString();
    conversationId = "conv-" + UUID.randomUUID();
    // Setup authentication
    SecurityContextHolder.setContext(securityContext);
    when(securityContext.getAuthentication()).thenReturn(authentication);
    when(authentication.getName()).thenReturn(currentUserUUID);
    // Setup conversation with 2 participants
    conversation = Conversation.builder()
            .id(conversationId)
            .participants(List.of(currentUserParticipant, receiverParticipant))
            .report(false)
            .build();
}
```
## Test Cases
### getMessages() Tests
#### ✅ Happy Case: Return list of chat messages for valid conversation
**Test**: `testGetMessages_Success()`
- **Scenario**: Retrieve messages from existing conversation
- **Given**: 
  - Valid conversation ID
  - User is participant in conversation
  - Conversation has 1 message
- **When**: `getMessages(conversationId)` is called
- **Then**: Returns list with 1 chat message response
- **Verifications**: 
  - `conversationRepository.findById()` called once
  - `chatRepository.findAllByConversationIdOrderByCreatedDateAsc()` called once
#### ❌ Bad Case: Throw exception when conversation not found
**Test**: `testGetMessages_ConversationNotFound()`
- **Scenario**: Attempt to get messages from non-existent conversation
- **Given**: Conversation ID doesn't exist
- **When**: `getMessages(conversationId)` is called
- **Then**: `ApplicationException` thrown
- **Verifications**: Chat repository never queried
#### ❌ Bad Case: Throw exception when user is not in conversation
**Test**: `testGetMessages_UserNotInConversation()`
- **Scenario**: User tries to access conversation they're not part of
- **Given**: 
  - Valid conversation
  - Current user is NOT in participants list
- **When**: `getMessages(conversationId)` is called
- **Then**: `ApplicationException` thrown
- **Verifications**: Chat repository never queried
#### ✅ Happy Case: Return empty list when no messages exist
**Test**: `testGetMessages_EmptyMessages()`
- **Scenario**: Conversation exists but has no messages
- **Given**: 
  - Valid conversation
  - User is participant
  - No messages in conversation
- **When**: `getMessages(conversationId)` is called
- **Then**: Returns empty list (not null)
- **Verifications**: Repository returns empty list
#### ✅ Happy Case: Return multiple messages in correct order
**Test**: `testGetMessages_MultipleMessages()`
- **Scenario**: Retrieve all messages ordered by creation date
- **Given**: Conversation with 2 messages from different senders
- **When**: `getMessages(conversationId)` is called
- **Then**: 
  - Returns 2 messages
  - Ordered by creation time (ascending)
- **Verifications**: Messages ordered correctly
### sendMessage() Tests
#### ✅ Happy Case: Save message and publish notification event
**Test**: `testSendMessage_Success()`
- **Scenario**: Send message successfully
- **Given**: 
  - Valid message request
  - User is conversation participant
  - Receiver is DANCER role
- **When**: `sendMessage(chatMessageRequest)` is called
- **Then**: 
  - Message saved to repository
  - Notification event published
- **Verifications**: 
  - `chatRepository.save()` called once
  - `applicationEventPublisher.publishEvent()` called once
#### ❌ Bad Case: Throw exception when current user not found
**Test**: `testSendMessage_CurrentUserNotFound()`
- **Scenario**: Sender user doesn't exist in database
- **Given**: Current user UUID not found in user repository
- **When**: `sendMessage()` is called
- **Then**: `ApplicationException` thrown
- **Verifications**: 
  - Chat not saved
  - Event not published
#### ❌ Bad Case: Throw exception when conversation not found
**Test**: `testSendMessage_ConversationNotFound()`
- **Scenario**: Message sent to non-existent conversation
- **Given**: Conversation ID doesn't exist
- **When**: `sendMessage()` is called
- **Then**: `ApplicationException` thrown
- **Verifications**: 
  - Chat not saved
  - Event not published
#### ❌ Bad Case: Throw exception when user not in conversation
**Test**: `testSendMessage_UserNotInConversation()`
- **Scenario**: User tries to send message to conversation they're not in
- **Given**: User not in conversation participants
- **When**: `sendMessage()` is called
- **Then**: `ApplicationException` thrown
- **Verifications**: 
  - Chat not saved
  - Event not published
#### ❌ Bad Case: Throw exception when receiver user not found
**Test**: `testSendMessage_ReceiverUserNotFound()`
- **Scenario**: Receiver user doesn't exist
- **Given**: Receiver UUID not found in repository
- **When**: `sendMessage()` is called
- **Then**: `ApplicationException` thrown
- **Verifications**: Event not published
#### ✅ Happy Case: Broadcast message to all connected clients
**Test**: `testSendMessage_BroadcastToClients()`
- **Scenario**: Message broadcasted via WebSocket
- **Given**: 
  - Valid message
  - Active user sessions
  - Receiver has USER role
- **When**: `sendMessage()` is called
- **Then**: 
  - Socket server getAllClients() called
  - Notification event published
- **Verifications**: Socket broadcast attempted
#### ✅ Happy Case: Publish event for CHOREOGRAPHY role
**Test**: `testSendMessage_ChoreographyRole()`
- **Scenario**: Handle choreographer as receiver
- **Given**: Receiver has CHOREOGRAPHY role
- **When**: `sendMessage()` is called
- **Then**: Notification event published with correct parameters
- **Verifications**: Event captured and verified
#### ✅ Happy Case: Publish event for DANCER role
**Test**: `testSendMessage_DancerRole()`
- **Scenario**: Handle dancer as receiver
- **Given**: Receiver has DANCER role
- **When**: `sendMessage()` is called
- **Then**: Notification event published
- **Verifications**: Event contains correct data
#### ✅ Happy Case: Publish event for USER role (default)
**Test**: `testSendMessage_UserRole()`
- **Scenario**: Handle regular user as receiver
- **Given**: Receiver has USER role
- **When**: `sendMessage()` is called
- **Then**: Notification event published
- **Verifications**: Default user notification sent
#### ✅ Happy Case: Save message with correct conversation ID
**Test**: `testSendMessage_MessageSavedCorrectly()`
- **Scenario**: Verify saved message attributes
- **Given**: Valid message request
- **When**: `sendMessage()` is called
- **Then**: 
  - Message saved with correct conversation ID
  - Message content matches request
- **Verifications**: Message captured via ArgumentCaptor
#### ✅ Happy Case: Not find sessions when none exist
**Test**: `testSendMessage_NoSessions()`
- **Scenario**: No active sessions for participants
- **Given**: Empty session list
- **When**: `sendMessage()` is called
- **Then**: Process continues without error
- **Verifications**: Session repository queried
## Summary
- **Total Test Cases**: 16
- **Happy Cases**: 9
- **Bad Cases**: 7
- **Coverage Areas**:
  - Retrieve messages from conversations
  - Send messages with validation
  - Real-time broadcasting
  - Notification event publishing
  - Role-based message handling
  - Session management
  - Authorization checks
## Key Features Tested
1. **Message Retrieval**:
   - Ordered by creation date
   - Filtered by conversation
   - Authorization check (must be participant)
2. **Message Sending**:
   - Persistence to database
   - Real-time WebSocket broadcasting
   - Notification event publishing
   - Multi-role support (USER, DANCER, CHOREOGRAPHY)
3. **Security**:
   - User must be in conversation to read/send
   - Authentication required
   - Sender and receiver validation
4. **Real-time Features**:
   - WebSocket integration
   - Session management
   - Live message broadcasting
## Notification Events by Role
- **DANCER**: Notification to dancer profile page
- **CHOREOGRAPHY**: Notification to choreographer profile page  
- **USER**: Default user notification
## Key Testing Patterns
1. **Authorization Validation**: Users can only access conversations they're in
2. **Multi-role Support**: Different notification routing based on user role
3. **Real-time Integration**: WebSocket server interaction tested
4. **Event-Driven**: Notification events published for async processing
5. **Error Handling**: Proper exceptions for missing users/conversations
