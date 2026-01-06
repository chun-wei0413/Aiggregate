package com.example.aiggregate.user;

import com.example.aiggregate.common.DateProvider;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tw.teddysoft.ezddd.entity.DomainEvent;
import tw.teddysoft.ezddd.entity.InternalDomainEvent;

import java.util.HashMap;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * User Domain Events 序列化測試
 *
 * 確保所有 Domain Events 都可以正確轉成 JSON 再轉回原本的物件
 */
@DisplayName("User Domain Events 序列化測試")
public class UserEventSerializationTest {

    private ObjectMapper objectMapper;
    private UserId userId;
    private String username;
    private String password;
    private String email;
    private String nickname;
    private Role role;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        DateProvider.setDate("2025-01-15T10:00:00Z");

        userId = UserId.valueOf("user-123");
        username = "testUser";
        password = "password123";
        email = "test@example.com";
        nickname = "Test";
        role = Role.Manager;
    }

    @Test
    @DisplayName("UserRegistered 序列化與反序列化")
    void testUserRegistered_SerializationAndDeserialization() throws Exception {
        // Given: 完整的 Domain Event
        var event = new UserEvents.UserRegistered(
                userId,
                username,
                password,
                email,
                nickname,
                role,
                true,
                new HashMap<>(),
                UUID.randomUUID(),
                DateProvider.now()
        );

        // When: Serialize to JSON
        String json = objectMapper.writeValueAsString(event);

        // Then: 不應包含多餘欄位
        assertFalse(json.contains("\"empty\""), "JSON should not contain 'empty' field");

        // When: Deserialize back to object
        var deserialized = objectMapper.readValue(json, UserEvents.UserRegistered.class);

        // Then: 所有欄位應正確反序列化
        assertEquals(event.userId(), deserialized.userId(), "userId 正確");
        assertEquals(event.username(), deserialized.username(), "username 正確");
        assertEquals(event.password(), deserialized.password(), "password 正確");
        assertEquals(event.email(), deserialized.email(), "email 正確");
        assertEquals(event.nickname(), deserialized.nickname(), "nickname 正確");
        assertEquals(event.role(), deserialized.role(), "role 正確");
        assertEquals(event.isActivated(), deserialized.isActivated(), "isActivated 正確");
        assertEquals(event.occurredOn(), deserialized.occurredOn(), "occurredOn 正確");
        assertEquals(event.eventId(), deserialized.eventId(), "eventId 正確");
    }

    @Test
    @DisplayName("UserRegistered 應實作必要介面")
    void testUserRegisteredImplementsRequiredInterfaces() {
        assertTrue(DomainEvent.class.isAssignableFrom(UserEvents.UserRegistered.class),
                "UserRegistered should implement DomainEvent");
        assertTrue(InternalDomainEvent.class.isAssignableFrom(UserEvents.UserRegistered.class),
                "UserRegistered should implement InternalDomainEvent");
    }

    @Test
    @DisplayName("UserRegistered 應實作 ConstructionEvent")
    void testUserRegisteredImplementsConstructionEvent() {
        assertTrue(InternalDomainEvent.ConstructionEvent.class
                .isAssignableFrom(UserEvents.UserRegistered.class),
                "UserRegistered should implement ConstructionEvent");
    }
}
