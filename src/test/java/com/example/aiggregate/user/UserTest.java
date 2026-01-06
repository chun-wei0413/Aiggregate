package com.example.aiggregate.user;

import com.example.aiggregate.common.DateProvider;
import org.junit.jupiter.api.*;
import tw.teddysoft.ucontract.PreconditionViolationException;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

/**
 * User Aggregate 測試
 *
 * 測試 User aggregate 的所有行為，包括：
 * 1. 成功創建有效使用者
 * 2. 前置條件驗證（null 檢查）
 * 3. Domain Events 驗證
 * 4. 不變式驗證
 */
@DisplayName("User Aggregate 測試")
public class UserTest {

    private UserId userId;
    private String username;
    private String password;
    private String email;
    private String nickname;
    private Role role;
    private boolean isActivated;
    private Instant testTime;

    @BeforeEach
    void setUp() {
        // 設定測試時間
        testTime = Instant.parse("2025-01-15T10:00:00Z");
        DateProvider.setDate(testTime);

        // 準備測試資料
        userId = UserId.valueOf("userId");
        username = "userName";
        password = "pwd123";
        email = "ezKanban@gmail.com";
        nickname = "ezKanban";
        role = Role.Manager;
        isActivated = true;
    }

    @AfterEach
    void tearDown() {
        // 清理 DateProvider
        DateProvider.reset();
    }

    @Nested
    @DisplayName("建構子測試")
    class ConstructorTests {

        @Test
        @DisplayName("Successfully create a valid user")
        void create_a_valid_user() {
            // Act
            User user = new User(userId, username, password, email, nickname, role, isActivated);

            // Assert - 驗證狀態
            assertEquals(userId, user.getId(), "User id 為 'userId'");
            assertEquals(username, user.getUsername(), "Username 為 'userName'");
            assertEquals(email, user.getEmail(), "Email 為 'ezKanban@gmail.com'");
            assertEquals(password, user.getPassword(), "Password 為 'pwd123'");
            assertEquals(nickname, user.getNickname(), "Nickname 為 'ezKanban'");
            assertEquals(role, user.getRole(), "Role 為 Role.Manager");
            assertTrue(user.isActivated(), "isActivated 為 true");
            assertFalse(user.isDeleted(), "isDeleted 為 false");

            // Assert - 驗證 Domain Event
            var lastEventOpt = user.getLastDomainEvent();
            assertTrue(lastEventOpt.isPresent(), "產生領域事件");
            assertInstanceOf(UserEvents.UserRegistered.class, lastEventOpt.get(), "產生 UserRegistered 領域事件");

            UserEvents.UserRegistered event = (UserEvents.UserRegistered) lastEventOpt.get();
            assertEquals(userId, event.userId(), "Event userId 正確");
            assertEquals(username, event.username(), "Event username 正確");
            assertEquals(password, event.password(), "Event password 正確");
            assertEquals(email, event.email(), "Event email 正確");
            assertEquals(nickname, event.nickname(), "Event nickname 正確");
            assertEquals(role, event.role(), "Event role 正確");
            assertEquals(isActivated, event.isActivated(), "Event isActivated 正確");
            assertEquals(testTime, event.occurredOn(), "Event 使用 DateProvider 時間");
            assertNotNull(event.eventId(), "Event id 不為 null");

            // Assert - 驗證不變式
            assertDoesNotThrow(user::ensureInvariant, "滿足所有不變式");
        }

        @Test
        @DisplayName("Cannot create user with null userId")
        void create_user_with_null_userId_should_throw_exception() {
            // Act & Assert
            PreconditionViolationException exception = assertThrows(
                    PreconditionViolationException.class,
                    () -> new User(null, username, password, email, nickname, role, isActivated),
                    "拋出 PreconditionException"
            );

            assertTrue(exception.getMessage().contains("User id"), "例外訊息包含 'User id'");
        }

        @Test
        @DisplayName("Cannot create user with null username")
        void create_user_with_null_username_should_throw_exception() {
            // Act & Assert
            PreconditionViolationException exception = assertThrows(
                    PreconditionViolationException.class,
                    () -> new User(userId, null, password, email, nickname, role, isActivated),
                    "拋出 PreconditionException"
            );

            assertTrue(exception.getMessage().contains("Username"), "例外訊息包含 'Username'");
        }

        @Test
        @DisplayName("Cannot create user with null password")
        void create_user_with_null_password_should_throw_exception() {
            // Act & Assert
            PreconditionViolationException exception = assertThrows(
                    PreconditionViolationException.class,
                    () -> new User(userId, username, null, email, nickname, role, isActivated),
                    "拋出 PreconditionException"
            );

            assertTrue(exception.getMessage().contains("Password"), "例外訊息包含 'Password'");
        }

        @Test
        @DisplayName("Cannot create user with null email")
        void create_user_with_null_email_should_throw_exception() {
            // Act & Assert
            PreconditionViolationException exception = assertThrows(
                    PreconditionViolationException.class,
                    () -> new User(userId, username, password, null, nickname, role, isActivated),
                    "拋出 PreconditionException"
            );

            assertTrue(exception.getMessage().contains("Email"), "例外訊息包含 'Email'");
        }

        @Test
        @DisplayName("Cannot create user with null nickname")
        void create_user_with_null_nickname_should_throw_exception() {
            // Act & Assert
            PreconditionViolationException exception = assertThrows(
                    PreconditionViolationException.class,
                    () -> new User(userId, username, password, email, null, role, isActivated),
                    "拋出 PreconditionException"
            );

            assertTrue(exception.getMessage().contains("Nickname"), "例外訊息包含 'Nickname'");
        }

        @Test
        @DisplayName("Cannot create user with null role")
        void create_user_with_null_role_should_throw_exception() {
            // Act & Assert
            PreconditionViolationException exception = assertThrows(
                    PreconditionViolationException.class,
                    () -> new User(userId, username, password, email, nickname, null, isActivated),
                    "拋出 PreconditionException"
            );

            assertTrue(exception.getMessage().contains("Role"), "例外訊息包含 'Role'");
        }
    }

    @Nested
    @DisplayName("不變式測試")
    class InvariantTests {

        @Test
        @DisplayName("創建後應滿足所有不變式")
        void should_satisfy_invariants_after_creation() {
            // Act
            User user = new User(userId, username, password, email, nickname, role, isActivated);

            // Assert
            assertDoesNotThrow(user::ensureInvariant, "ensureInvariant() 不應拋出異常");

            // Verify specific invariants
            assertEquals(User.CATEGORY, user.getCategory(), "Category 為 'User'");
            assertNotNull(user.getId(), "User Id 不為 null");
            assertNotNull(user.getUsername(), "Username 不為 null");
            assertNotNull(user.getPassword(), "Password 不為 null");
            assertNotNull(user.getEmail(), "Email 不為 null");
            assertNotNull(user.getNickname(), "Nickname 不為 null");
            assertNotNull(user.getRole(), "Role 不為 null");
            assertFalse(user.isDeleted(), "User 未被刪除");
        }
    }

    @Nested
    @DisplayName("Domain Event 測試")
    class DomainEventTests {

        @Test
        @DisplayName("UserRegistered event 應包含完整資訊")
        void registered_event_should_contain_complete_information() {
            // Act
            User user = new User(userId, username, password, email, nickname, role, isActivated);

            // Assert
            var eventOpt = user.getLastDomainEvent();
            assertTrue(eventOpt.isPresent(), "Event 存在");
            assertInstanceOf(UserEvents.UserRegistered.class, eventOpt.get(), "Event 類型為 UserRegistered");

            UserEvents.UserRegistered registeredEvent = (UserEvents.UserRegistered) eventOpt.get();
            assertEquals(userId, registeredEvent.userId(), "userId 正確");
            assertEquals(username, registeredEvent.username(), "username 正確");
            assertEquals(password, registeredEvent.password(), "password 正確");
            assertEquals(email, registeredEvent.email(), "email 正確");
            assertEquals(nickname, registeredEvent.nickname(), "nickname 正確");
            assertEquals(role, registeredEvent.role(), "role 正確");
            assertEquals(isActivated, registeredEvent.isActivated(), "isActivated 正確");
            assertEquals(testTime, registeredEvent.occurredOn(), "occurredOn 使用 DateProvider 時間");
            assertNotNull(registeredEvent.eventId(), "eventId 不為 null");
            assertNotNull(registeredEvent.metadata(), "metadata 不為 null");
        }

        @Test
        @DisplayName("UserRegistered 應實作 ConstructionEvent")
        void user_registered_should_implement_construction_event() {
            // Act
            User user = new User(userId, username, password, email, nickname, role, isActivated);

            // Assert
            var eventOpt = user.getLastDomainEvent();
            assertTrue(eventOpt.isPresent(), "Event 存在");
            assertInstanceOf(tw.teddysoft.ezddd.entity.InternalDomainEvent.ConstructionEvent.class,
                    eventOpt.get(), "UserRegistered 實作 ConstructionEvent");
        }
    }
}
