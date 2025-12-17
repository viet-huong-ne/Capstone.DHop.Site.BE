package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.request.auth.IntrospectRequest;
import capstone.dhop.site.dto.response.auth.IntrospectResponse;
import capstone.dhop.site.dto.response.auth.TokenPairResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.Permission;
import capstone.dhop.site.model.Role;
import capstone.dhop.site.model.User;
import capstone.dhop.site.model.enums.PermissionEnum;
import capstone.dhop.site.model.enums.RoleEnum;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jwt.JWTClaimsSet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.text.ParseException;
import java.util.Collections;
import java.util.Date;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;


@DisplayName("Token Service Unit Test")
@ExtendWith(MockitoExtension.class)
class TokenServiceImplTest {

    @InjectMocks
    private TokenServiceImpl tokenService;
    private User testUser;
    private static final String TEST_JWT_KEY = "test-secret-key-that-is-long-enough-for-hs512-algorithm-minimum-64-bytes";
    private static final long VALID_DURATION = 3600L; // 1 hour
    private static final long REFRESHABLE_DURATION = 86400L; // 24 hours
    private static final long RESET_DURATION = 1800L; // 30 minutes

    @BeforeEach
    void setUp() throws JOSEException {
        tokenService = new TokenServiceImpl();

        // Set private fields using reflection
        ReflectionTestUtils.setField(tokenService, "KEY", TEST_JWT_KEY);
        ReflectionTestUtils.setField(tokenService, "VALID_DURATION", VALID_DURATION);
        ReflectionTestUtils.setField(tokenService, "REFRESHABLE_DURATION", REFRESHABLE_DURATION);
        ReflectionTestUtils.setField(tokenService, "RESET_DURATION", RESET_DURATION);

        // Initialize signer and verifier
        tokenService.init();

        // Setup test user
        testUser = new User();
        testUser.setUserUUID("test-uuid-123");
        testUser.setEmail("test@example.com");

        // Setup roles and permissions
        Role staffRole = new Role();
        staffRole.setName(RoleEnum.STAFF);

        Permission viewUserPermission = new Permission();
        viewUserPermission.setName(PermissionEnum.VIEW_USER);

        Permission createAreaPermission = new Permission();
        createAreaPermission.setName(PermissionEnum.CREATE_AREA);

        staffRole.setPermissions(Set.of(viewUserPermission, createAreaPermission));
        testUser.setRoles(Set.of(staffRole));
    }

    // ==================== GENERATE TOKEN PAIR TESTS ====================

    @Test
    @DisplayName("Happy Case: Generate token pair successfully")
    void testGenerateTokenPair_Success() {
        // When
        TokenPairResponse response = tokenService.generateTokenPair(testUser);

        // Then
        assertNotNull(response);
        assertNotNull(response.getAccessToken());
        assertNotNull(response.getRefreshToken());
        assertFalse(response.getAccessToken().isEmpty());
        assertFalse(response.getRefreshToken().isEmpty());
        assertNotEquals(response.getAccessToken(), response.getRefreshToken());
    }

    @Test
    @DisplayName("Happy Case: Generate token pair for user without roles")
    void testGenerateTokenPair_UserWithoutRoles() {
        // Given
        User userWithoutRoles = new User();
        userWithoutRoles.setUserUUID("test-uuid-no-roles");
        userWithoutRoles.setEmail("noRoles@example.com");
        userWithoutRoles.setRoles(Collections.emptySet());

        // When
        TokenPairResponse response = tokenService.generateTokenPair(userWithoutRoles);

        // Then
        assertNotNull(response);
        assertNotNull(response.getAccessToken());
        assertNotNull(response.getRefreshToken());
    }

    @Test
    @DisplayName("Happy Case: Access token contains user information")
    void testGenerateTokenPair_AccessTokenContainsUserInfo() throws ParseException {
        // When
        TokenPairResponse response = tokenService.generateTokenPair(testUser);

        // Then
        JWTClaimsSet claims = tokenService.extractClaims(response.getAccessToken());
        assertEquals(testUser.getUserUUID(), claims.getSubject());
        assertEquals("dhop.site", claims.getIssuer());
        assertNotNull(claims.getJWTID());
        assertEquals("access", claims.getStringClaim("type"));
        assertNotNull(claims.getClaim("scope"));
        assertNotNull(claims.getClaim("permissions"));
        assertNotNull(claims.getClaim("subscriptions"));
    }

    @Test
    @DisplayName("Happy Case: Refresh token has correct type")
    void testGenerateTokenPair_RefreshTokenHasCorrectType() throws ParseException {
        // When
        TokenPairResponse response = tokenService.generateTokenPair(testUser);

        // Then
        JWTClaimsSet claims = tokenService.extractClaims(response.getRefreshToken());
        assertEquals("refresh", claims.getStringClaim("type"));
        assertEquals(testUser.getUserUUID(), claims.getSubject());
    }

    // ==================== VERIFY TOKEN TESTS ====================

    @Test
    @DisplayName("Happy Case: Verify valid access token")
    void testVerifyToken_ValidAccessToken() throws JOSEException, ParseException {
        // Given
        TokenPairResponse response = tokenService.generateTokenPair(testUser);

        // When
        JWTClaimsSet claims = tokenService.verifyToken(response.getAccessToken(), VALID_DURATION, false);

        // Then
        assertNotNull(claims);
        assertEquals(testUser.getUserUUID(), claims.getSubject());
        assertEquals("access", claims.getStringClaim("type"));
    }

    @Test
    @DisplayName("Happy Case: Verify valid refresh token")
    void testVerifyToken_ValidRefreshToken() throws JOSEException, ParseException {
        // Given
        TokenPairResponse response = tokenService.generateTokenPair(testUser);

        // When
        JWTClaimsSet claims = tokenService.verifyToken(response.getRefreshToken(), REFRESHABLE_DURATION, true);

        // Then
        assertNotNull(claims);
        assertEquals(testUser.getUserUUID(), claims.getSubject());
        assertEquals("refresh", claims.getStringClaim("type"));
    }

    @Test
    @DisplayName("Bad Case: Verify token with invalid signature")
    void testVerifyToken_InvalidSignature() {
        // Given
        String invalidToken =
                "eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiJ0ZXN0LXV1aWQiLCJpc3MiOiJkaG9wLnNpdGUiLCJleHAiOjk5OTk5OTk5OTksInR5cGUiOiJhY2Nlc3MifQ.invalid_signature";

        // When & Then
        assertThrows(
                ApplicationException.class, () -> tokenService.verifyToken(invalidToken, VALID_DURATION, false));
    }

    @Test
    @DisplayName("Bad Case: Verify token with wrong type (access as refresh)")
    void testVerifyToken_WrongTypeAccessAsRefresh() {
        // Given
        TokenPairResponse response = tokenService.generateTokenPair(testUser);

        // When & Then
        ApplicationException exception = assertThrows(
                ApplicationException.class,
                () -> tokenService.verifyToken(response.getAccessToken(), VALID_DURATION, true));

        assertEquals(ErrorConstant.INVALID_TOKEN, exception.getErrorConstant());
    }

    @Test
    @DisplayName("Bad Case: Verify token with wrong type (refresh as access)")
    void testVerifyToken_WrongTypeRefreshAsAccess() {
        // Given
        TokenPairResponse response = tokenService.generateTokenPair(testUser);

        // When & Then
        ApplicationException exception = assertThrows(
                ApplicationException.class,
                () -> tokenService.verifyToken(response.getRefreshToken(), REFRESHABLE_DURATION, false));

        assertEquals(ErrorConstant.INVALID_TOKEN, exception.getErrorConstant());
    }

    @Test
    @DisplayName("Bad Case: Verify expired token")
    void testVerifyToken_ExpiredToken() throws JOSEException {
        // Given - Create a token service with very short duration
        TokenServiceImpl shortDurationService = new TokenServiceImpl();
        ReflectionTestUtils.setField(shortDurationService, "KEY", TEST_JWT_KEY);
        ReflectionTestUtils.setField(shortDurationService, "VALID_DURATION", -1L); // Already expired
        ReflectionTestUtils.setField(shortDurationService, "REFRESHABLE_DURATION", REFRESHABLE_DURATION);
        ReflectionTestUtils.setField(shortDurationService, "RESET_DURATION", RESET_DURATION);
        shortDurationService.init();

        TokenPairResponse response = shortDurationService.generateTokenPair(testUser);

        // When & Then
        assertThrows(ApplicationException.class, () -> tokenService.verifyToken(response.getAccessToken(), -1L, false));
    }

    @Test
    @DisplayName("Bad Case: Verify token with malformed format")
    void testVerifyToken_MalformedToken() {
        // Given
        String malformedToken = "this.is.not.a.valid.jwt.token";

        // When & Then
        assertThrows(ParseException.class, () -> tokenService.verifyToken(malformedToken, VALID_DURATION, false));
    }

    @Test
    @DisplayName("Bad Case: Verify token without expiration time")
    void testVerifyToken_NoExpirationTime() {
        // This test would require creating a token without expiration, which is handled by the service
        // The service always adds expiration, so this is more of a defensive test
        String tokenWithoutExp = "eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiJ0ZXN0LXV1aWQiLCJpc3MiOiJkaG9wLnNpdGUifQ.test";

        // When & Then
        assertThrows(Exception.class, () -> tokenService.verifyToken(tokenWithoutExp, VALID_DURATION, false));
    }

    // ==================== INTROSPECT TOKEN TESTS ====================

    @Test
    @DisplayName("Happy Case: Introspect valid token")
    void testIntrospectToken_ValidToken() {
        // Given
        TokenPairResponse response = tokenService.generateTokenPair(testUser);
        IntrospectRequest request =
                IntrospectRequest.builder().token(response.getAccessToken()).build();

        // When
        IntrospectResponse result = tokenService.introspectToken(request);

        // Then
        assertNotNull(result);
        assertTrue(result.isValid());
        assertEquals(testUser.getUserUUID(), result.getUserUUID());
    }

    @Test
    @DisplayName("Bad Case: Introspect invalid token")
    void testIntrospectToken_InvalidToken() {
        // Given
        IntrospectRequest request = IntrospectRequest.builder()
                .token("invalid.token.here")
                .build();

        // When
        IntrospectResponse result = tokenService.introspectToken(request);

        // Then
        assertNotNull(result);
        assertFalse(result.isValid());
        assertNull(result.getUserUUID());
    }

    @Test
    @DisplayName("Bad Case: Introspect expired token")
    void testIntrospectToken_ExpiredToken() throws JOSEException {
        // Given - Create a token service with very short duration
        TokenServiceImpl shortDurationService = new TokenServiceImpl();
        ReflectionTestUtils.setField(shortDurationService, "KEY", TEST_JWT_KEY);
        ReflectionTestUtils.setField(shortDurationService, "VALID_DURATION", -1L);
        ReflectionTestUtils.setField(shortDurationService, "REFRESHABLE_DURATION", REFRESHABLE_DURATION);
        ReflectionTestUtils.setField(shortDurationService, "RESET_DURATION", RESET_DURATION);
        shortDurationService.init();

        TokenPairResponse response = shortDurationService.generateTokenPair(testUser);
        IntrospectRequest request =
                IntrospectRequest.builder().token(response.getAccessToken()).build();

        // When
        IntrospectResponse result = tokenService.introspectToken(request);

        // Then
        assertNotNull(result);
        assertFalse(result.isValid());
    }

    @Test
    @DisplayName("Bad Case: Introspect refresh token (should be invalid for introspection)")
    void testIntrospectToken_RefreshToken() {
        // Given
        TokenPairResponse response = tokenService.generateTokenPair(testUser);
        IntrospectRequest request =
                IntrospectRequest.builder().token(response.getRefreshToken()).build();

        // When
        IntrospectResponse result = tokenService.introspectToken(request);

        // Then
        assertNotNull(result);
        assertFalse(result.isValid()); // Refresh token should not be valid for introspection (expects access token)
    }


    // ==================== GENERATE RESET TOKEN TESTS ====================

    @Test
    @DisplayName("Happy Case: Generate reset token successfully")
    void testGenerateResetToken_Success() {
        // When
        String resetToken = tokenService.generateResetToken(testUser);

        // Then
        assertNotNull(resetToken);
        assertFalse(resetToken.isEmpty());
    }

    @Test
    @DisplayName("Happy Case: Reset token contains user information")
    void testGenerateResetToken_ContainsUserInfo() throws ParseException {
        // When
        String resetToken = tokenService.generateResetToken(testUser);

        // Then
        JWTClaimsSet claims = tokenService.extractClaims(resetToken);
        assertEquals(testUser.getUserUUID(), claims.getSubject());
        assertEquals("dhop.site", claims.getIssuer());
        assertNotNull(claims.getJWTID());
        assertEquals("access", claims.getStringClaim("type")); // Reset token is an access type
    }

    @Test
    @DisplayName("Happy Case: Reset token has shorter duration than access token")
    void testGenerateResetToken_ShorterDuration() {
        // When
        String resetToken = tokenService.generateResetToken(testUser);
        TokenPairResponse response = tokenService.generateTokenPair(testUser);

        // Then
        JWTClaimsSet resetClaims = tokenService.extractClaims(resetToken);
        JWTClaimsSet accessClaims = tokenService.extractClaims(response.getAccessToken());

        Date resetExpiry = resetClaims.getExpirationTime();
        Date accessExpiry = accessClaims.getExpirationTime();

        assertTrue(resetExpiry.before(accessExpiry) || resetExpiry.equals(accessExpiry));
    }

    @Test
    @DisplayName("Happy Case: Generate multiple reset tokens are different")
    void testGenerateResetToken_MultipleTokensAreDifferent() {
        // When
        String resetToken1 = tokenService.generateResetToken(testUser);
        String resetToken2 = tokenService.generateResetToken(testUser);

        // Then
        assertNotEquals(resetToken1, resetToken2); // Different JWT IDs make them different
    }

    // ==================== EXTRACT CLAIMS TESTS ====================

    @Test
    @DisplayName("Happy Case: Extract claims from valid token")
    void testExtractClaims_ValidToken() {
        // Given
        TokenPairResponse response = tokenService.generateTokenPair(testUser);

        // When
        JWTClaimsSet claims = tokenService.extractClaims(response.getAccessToken());

        // Then
        assertNotNull(claims);
        assertEquals(testUser.getUserUUID(), claims.getSubject());
        assertEquals("dhop.site", claims.getIssuer());
        assertNotNull(claims.getIssueTime());
        assertNotNull(claims.getExpirationTime());
        assertNotNull(claims.getJWTID());
    }

    @Test
    @DisplayName("Bad Case: Extract claims from invalid token")
    void testExtractClaims_InvalidToken() {
        // Given
        String invalidToken = "invalid.token.format";

        // When & Then
        ApplicationException exception =
                assertThrows(ApplicationException.class, () -> tokenService.extractClaims(invalidToken));

        assertEquals(ErrorConstant.INVALID_TOKEN, exception.getErrorConstant());
    }

    @Test
    @DisplayName("Bad Case: Extract claims from malformed token")
    void testExtractClaims_MalformedToken() {
        // Given
        String malformedToken = "not-a-jwt-at-all";

        // When & Then
        ApplicationException exception =
                assertThrows(ApplicationException.class, () -> tokenService.extractClaims(malformedToken));

        assertEquals(ErrorConstant.INVALID_TOKEN, exception.getErrorConstant());
    }

    @Test
    @DisplayName("Happy Case: Extract claims shows scope for user with roles")
    void testExtractClaims_ShowsScopeWithRoles() throws ParseException {
        // Given
        TokenPairResponse response = tokenService.generateTokenPair(testUser);

        // When
        JWTClaimsSet claims = tokenService.extractClaims(response.getAccessToken());

        // Then
        String scope = claims.getStringClaim("scope");
        assertNotNull(scope);
        assertTrue(scope.contains("STAFF"));
    }

    @Test
    @DisplayName("Happy Case: Extract claims shows permissions")
    void testExtractClaims_ShowsPermissions() {
        // Given
        TokenPairResponse response = tokenService.generateTokenPair(testUser);

        // When
        JWTClaimsSet claims = tokenService.extractClaims(response.getAccessToken());

        // Then
        Object permissions = claims.getClaim("permissions");
        assertNotNull(permissions);
    }

    @Test
    @DisplayName("Happy Case: Extract claims shows subscription permissions")
    void testExtractClaims_ShowsSubscriptionPermissions() {
        // Given
        TokenPairResponse response = tokenService.generateTokenPair(testUser);

        // When
        JWTClaimsSet claims = tokenService.extractClaims(response.getAccessToken());

        // Then
        Object subscriptions = claims.getClaim("subscriptions");
        assertNotNull(subscriptions);
    }

    @Test
    @DisplayName("Happy Case: Refresh token does not contain permissions")
    void testExtractClaims_RefreshTokenNoPermissions() {
        // Given
        TokenPairResponse response = tokenService.generateTokenPair(testUser);

        // When
        JWTClaimsSet claims = tokenService.extractClaims(response.getRefreshToken());

        // Then
        Object permissions = claims.getClaim("permissions");
        Object subscriptions = claims.getClaim("subscriptions");
        assertNull(permissions);
        assertNull(subscriptions);
    }

    // ==================== EDGE CASE TESTS ====================


    @Test
    @DisplayName("Edge Case: User with null roles")
    void testGenerateTokenPair_NullRoles() {
        // Given
        testUser.setRoles(null);

        // When
        TokenPairResponse response = tokenService.generateTokenPair(testUser);

        // Then
        assertNotNull(response);
        assertNotNull(response.getAccessToken());
    }


    @Test
    @DisplayName("Edge Case: Token expiration time is in the future")
    void testGenerateTokenPair_ExpirationInFuture() {
        // When
        TokenPairResponse response = tokenService.generateTokenPair(testUser);
        JWTClaimsSet claims = tokenService.extractClaims(response.getAccessToken());

        // Then
        Date now = new Date();
        Date expirationTime = claims.getExpirationTime();
        assertTrue(expirationTime.after(now));
    }

    @Test
    @DisplayName("Edge Case: Token issue time is not in the future")
    void testGenerateTokenPair_IssueTimeNotInFuture() {
        // When
        TokenPairResponse response = tokenService.generateTokenPair(testUser);
        JWTClaimsSet claims = tokenService.extractClaims(response.getAccessToken());

        // Then
        Date now = new Date();
        Date issueTime = claims.getIssueTime();
        assertFalse(issueTime.after(now));
    }

    @Test
    @DisplayName("Edge Case: JWT ID is unique")
    void testGenerateTokenPair_UniqueJWTID() {
        // When
        TokenPairResponse response1 = tokenService.generateTokenPair(testUser);
        TokenPairResponse response2 = tokenService.generateTokenPair(testUser);

        JWTClaimsSet claims1 = tokenService.extractClaims(response1.getAccessToken());
        JWTClaimsSet claims2 = tokenService.extractClaims(response2.getAccessToken());

        // Then
        assertNotEquals(claims1.getJWTID(), claims2.getJWTID());
    }
}
