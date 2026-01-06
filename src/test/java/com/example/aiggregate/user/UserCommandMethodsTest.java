package com.example.aiggregate.user;

import com.example.aiggregate.common.DateProvider;
import org.junit.jupiter.api.*;
import tw.teddysoft.ucontract.PreconditionViolationException;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

/**
 * User Command Methods 測試
 *
 * 測試 User aggregate 的所有 command methods，包括：
 * 1. activate
 * 2. deactivate
 * 3. changePassword
 * 4. changeEmail
 * 5. changeNickname
 * 6. markAsDeleted
 * 7. loginSuccess
 * 8. loginFail
 */
@DisplayName("User Command Methods 測試")
public class UserCommandMethodsTest {

    private UserId userId;
    private String username;
    private String password;
    private String email;
    private String nickname;
    private Role role;
    private Instant testTime;
    private String executorUserId;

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
        executorUserId = "executor-user-id";
    }

    @AfterEach
    void tearDown() {
        // 清理 DateProvider
        DateProvider.reset();
    }

    @Nested
    @DisplayName("activate() 方法測試")
    class ActivateTests {

        @Test
        @DisplayName("Successfully activate a deactivated user")
        void activate_a_deactivated_user() {
            // Arrange: 創建一個未啟用的使用者
            User user = new User(userId, username, password, email, nickname, role, false);
            user.clearDomainEvents();

            // Act
            user.activate(executorUserId);

            // Assert - 驗證狀態
            assertTrue(user.isActivated(), "User 已啟用");

            // Assert - 驗證 Domain Event
            var lastEventOpt = user.getLastDomainEvent();
            assertTrue(lastEventOpt.isPresent(), "產生領域事件");
            assertInstanceOf(UserEvents.UserActivated.class, lastEventOpt.get(), "產生 UserActivated 領域事件");

            UserEvents.UserActivated event = (UserEvents.UserActivated) lastEventOpt.get();
            assertEquals(userId, event.userId(), "Event userId 正確");
            assertEquals(executorUserId, event.executorUserId(), "Event executorUserId 正確");
            assertNotNull(event.eventId(), "Event id 不為 null");
        }

        @Test
        @DisplayName("Idempotent: activate an already activated user should not generate event")
        void activate_an_already_activated_user_is_idempotent() {
            // Arrange: 創建一個已啟用的使用者
            User user = new User(userId, username, password, email, nickname, role, true);
            user.clearDomainEvents();

            // Act
            user.activate(executorUserId);

            // Assert - 沒有產生新事件（idempotent）
            var lastEventOpt = user.getLastDomainEvent();
            assertFalse(lastEventOpt.isPresent(), "不產生領域事件（idempotent）");
            assertTrue(user.isActivated(), "User 保持啟用狀態");
        }

        @Test
        @DisplayName("Cannot activate with null executor user id")
        void activate_with_null_executor_user_id_should_throw_exception() {
            // Arrange
            User user = new User(userId, username, password, email, nickname, role, false);

            // Act & Assert
            PreconditionViolationException exception = assertThrows(
                    PreconditionViolationException.class,
                    () -> user.activate(null),
                    "拋出 PreconditionException"
            );

            assertTrue(exception.getMessage().contains("Executor user id"), "例外訊息包含 'Executor user id'");
        }

        @Test
        @DisplayName("Cannot activate a deleted user")
        void activate_a_deleted_user_should_throw_exception() {
            // Arrange: 創建並刪除使用者
            User user = new User(userId, username, password, email, nickname, role, false);
            user.markAsDeleted(executorUserId);

            // Act & Assert
            PreconditionViolationException exception = assertThrows(
                    PreconditionViolationException.class,
                    () -> user.activate(executorUserId),
                    "拋出 PreconditionException"
            );

            assertTrue(exception.getMessage().contains("User must not be deleted"), "例外訊息包含 'User must not be deleted'");
        }
    }

    @Nested
    @DisplayName("deactivate() 方法測試")
    class DeactivateTests {

        @Test
        @DisplayName("Successfully deactivate an activated user")
        void deactivate_an_activated_user() {
            // Arrange: 創建一個已啟用的使用者
            User user = new User(userId, username, password, email, nickname, role, true);
            user.clearDomainEvents();

            // Act
            user.deactivate(executorUserId);

            // Assert - 驗證狀態
            assertFalse(user.isActivated(), "User 已停用");

            // Assert - 驗證 Domain Event
            var lastEventOpt = user.getLastDomainEvent();
            assertTrue(lastEventOpt.isPresent(), "產生領域事件");
            assertInstanceOf(UserEvents.Unregistered.class, lastEventOpt.get(), "產生 Unregistered 領域事件");

            UserEvents.Unregistered event = (UserEvents.Unregistered) lastEventOpt.get();
            assertEquals(userId, event.userId(), "Event userId 正確");
            assertEquals(executorUserId, event.executorUserId(), "Event executorUserId 正確");
            assertNotNull(event.eventId(), "Event id 不為 null");
        }

        @Test
        @DisplayName("Idempotent: deactivate an already deactivated user should not generate event")
        void deactivate_an_already_deactivated_user_is_idempotent() {
            // Arrange: 創建一個未啟用的使用者
            User user = new User(userId, username, password, email, nickname, role, false);
            user.clearDomainEvents();

            // Act
            user.deactivate(executorUserId);

            // Assert - 沒有產生新事件（idempotent）
            var lastEventOpt = user.getLastDomainEvent();
            assertFalse(lastEventOpt.isPresent(), "不產生領域事件（idempotent）");
            assertFalse(user.isActivated(), "User 保持停用狀態");
        }

        @Test
        @DisplayName("Cannot deactivate with null executor user id")
        void deactivate_with_null_executor_user_id_should_throw_exception() {
            // Arrange
            User user = new User(userId, username, password, email, nickname, role, true);

            // Act & Assert
            PreconditionViolationException exception = assertThrows(
                    PreconditionViolationException.class,
                    () -> user.deactivate(null),
                    "拋出 PreconditionException"
            );

            assertTrue(exception.getMessage().contains("Executor user id"), "例外訊息包含 'Executor user id'");
        }

        @Test
        @DisplayName("Cannot deactivate a deleted user")
        void deactivate_a_deleted_user_should_throw_exception() {
            // Arrange: 創建並刪除使用者
            User user = new User(userId, username, password, email, nickname, role, true);
            user.markAsDeleted(executorUserId);

            // Act & Assert
            PreconditionViolationException exception = assertThrows(
                    PreconditionViolationException.class,
                    () -> user.deactivate(executorUserId),
                    "拋出 PreconditionException"
            );

            assertTrue(exception.getMessage().contains("User must not be deleted"), "例外訊息包含 'User must not be deleted'");
        }
    }

    @Nested
    @DisplayName("changePassword() 方法測試")
    class ChangePasswordTests {

        @Test
        @DisplayName("Successfully change password")
        void change_password() {
            // Arrange
            User user = new User(userId, username, password, email, nickname, role, true);
            user.clearDomainEvents();
            String newPassword = "newPwd456";

            // Act
            user.changePassword(newPassword);

            // Assert - 驗證狀態
            assertEquals(newPassword, user.getPassword(), "Password 已變更");

            // Assert - 驗證 Domain Event
            var lastEventOpt = user.getLastDomainEvent();
            assertTrue(lastEventOpt.isPresent(), "產生領域事件");
            assertInstanceOf(UserEvents.PasswordChanged.class, lastEventOpt.get(), "產生 PasswordChanged 領域事件");

            UserEvents.PasswordChanged event = (UserEvents.PasswordChanged) lastEventOpt.get();
            assertEquals(userId, event.userId(), "Event userId 正確");
            assertEquals(password, event.oldPassword(), "Event oldPassword 正確");
            assertEquals(newPassword, event.newPassword(), "Event newPassword 正確");
            assertNotNull(event.eventId(), "Event id 不為 null");
        }

        @Test
        @DisplayName("Ignore password change when new password is the same")
        void change_password_with_same_value_should_not_generate_event() {
            // Arrange
            User user = new User(userId, username, password, email, nickname, role, true);
            user.clearDomainEvents();

            // Act
            user.changePassword(password); // 使用相同的密碼

            // Assert - 沒有產生新事件
            var lastEventOpt = user.getLastDomainEvent();
            assertFalse(lastEventOpt.isPresent(), "不產生領域事件（相同密碼）");
            assertEquals(password, user.getPassword(), "Password 保持不變");
        }

        @Test
        @DisplayName("Cannot change password with null")
        void change_password_with_null_should_throw_exception() {
            // Arrange
            User user = new User(userId, username, password, email, nickname, role, true);

            // Act & Assert
            PreconditionViolationException exception = assertThrows(
                    PreconditionViolationException.class,
                    () -> user.changePassword(null),
                    "拋出 PreconditionException"
            );

            assertTrue(exception.getMessage().contains("New password"), "例外訊息包含 'New password'");
        }

        @Test
        @DisplayName("Cannot change password of a deleted user")
        void change_password_of_deleted_user_should_throw_exception() {
            // Arrange: 創建並刪除使用者
            User user = new User(userId, username, password, email, nickname, role, true);
            user.markAsDeleted(executorUserId);

            // Act & Assert
            PreconditionViolationException exception = assertThrows(
                    PreconditionViolationException.class,
                    () -> user.changePassword("newPwd"),
                    "拋出 PreconditionException"
            );

            assertTrue(exception.getMessage().contains("User must not be deleted"), "例外訊息包含 'User must not be deleted'");
        }
    }

    @Nested
    @DisplayName("changeEmail() 方法測試")
    class ChangeEmailTests {

        @Test
        @DisplayName("Successfully change email")
        void change_email() {
            // Arrange
            User user = new User(userId, username, password, email, nickname, role, true);
            user.clearDomainEvents();
            String newEmail = "new@example.com";

            // Act
            user.changeEmail(newEmail);

            // Assert - 驗證狀態
            assertEquals(newEmail, user.getEmail(), "Email 已變更");

            // Assert - 驗證 Domain Event
            var lastEventOpt = user.getLastDomainEvent();
            assertTrue(lastEventOpt.isPresent(), "產生領域事件");
            assertInstanceOf(UserEvents.EmailChanged.class, lastEventOpt.get(), "產生 EmailChanged 領域事件");

            UserEvents.EmailChanged event = (UserEvents.EmailChanged) lastEventOpt.get();
            assertEquals(userId, event.userId(), "Event userId 正確");
            assertEquals(email, event.oldEmail(), "Event oldEmail 正確");
            assertEquals(newEmail, event.newEmail(), "Event newEmail 正確");
            assertNotNull(event.eventId(), "Event id 不為 null");
        }

        @Test
        @DisplayName("Ignore email change when new email is the same")
        void change_email_with_same_value_should_not_generate_event() {
            // Arrange
            User user = new User(userId, username, password, email, nickname, role, true);
            user.clearDomainEvents();

            // Act
            user.changeEmail(email); // 使用相同的 email

            // Assert - 沒有產生新事件
            var lastEventOpt = user.getLastDomainEvent();
            assertFalse(lastEventOpt.isPresent(), "不產生領域事件（相同 email）");
            assertEquals(email, user.getEmail(), "Email 保持不變");
        }

        @Test
        @DisplayName("Cannot change email with null")
        void change_email_with_null_should_throw_exception() {
            // Arrange
            User user = new User(userId, username, password, email, nickname, role, true);

            // Act & Assert
            PreconditionViolationException exception = assertThrows(
                    PreconditionViolationException.class,
                    () -> user.changeEmail(null),
                    "拋出 PreconditionException"
            );

            assertTrue(exception.getMessage().contains("New email"), "例外訊息包含 'New email'");
        }

        @Test
        @DisplayName("Cannot change email of a deleted user")
        void change_email_of_deleted_user_should_throw_exception() {
            // Arrange: 創建並刪除使用者
            User user = new User(userId, username, password, email, nickname, role, true);
            user.markAsDeleted(executorUserId);

            // Act & Assert
            PreconditionViolationException exception = assertThrows(
                    PreconditionViolationException.class,
                    () -> user.changeEmail("new@example.com"),
                    "拋出 PreconditionException"
            );

            assertTrue(exception.getMessage().contains("User must not be deleted"), "例外訊息包含 'User must not be deleted'");
        }
    }

    @Nested
    @DisplayName("changeNickname() 方法測試")
    class ChangeNicknameTests {

        @Test
        @DisplayName("Successfully change nickname")
        void change_nickname() {
            // Arrange
            User user = new User(userId, username, password, email, nickname, role, true);
            user.clearDomainEvents();
            String newNickname = "newNickname";

            // Act
            user.changeNickname(newNickname);

            // Assert - 驗證狀態
            assertEquals(newNickname, user.getNickname(), "Nickname 已變更");

            // Assert - 驗證 Domain Event
            var lastEventOpt = user.getLastDomainEvent();
            assertTrue(lastEventOpt.isPresent(), "產生領域事件");
            assertInstanceOf(UserEvents.NicknameChanged.class, lastEventOpt.get(), "產生 NicknameChanged 領域事件");

            UserEvents.NicknameChanged event = (UserEvents.NicknameChanged) lastEventOpt.get();
            assertEquals(userId, event.userId(), "Event userId 正確");
            assertEquals(nickname, event.oldNickname(), "Event oldNickname 正確");
            assertEquals(newNickname, event.newNickname(), "Event newNickname 正確");
            assertNotNull(event.eventId(), "Event id 不為 null");
        }

        @Test
        @DisplayName("Idempotent: change nickname with same value should not generate event")
        void change_nickname_with_same_value_is_idempotent() {
            // Arrange
            User user = new User(userId, username, password, email, nickname, role, true);
            user.clearDomainEvents();

            // Act
            user.changeNickname(nickname); // 使用相同的 nickname

            // Assert - 沒有產生新事件（idempotent）
            var lastEventOpt = user.getLastDomainEvent();
            assertFalse(lastEventOpt.isPresent(), "不產生領域事件（idempotent）");
            assertEquals(nickname, user.getNickname(), "Nickname 保持不變");
        }

        @Test
        @DisplayName("Cannot change nickname with null")
        void change_nickname_with_null_should_throw_exception() {
            // Arrange
            User user = new User(userId, username, password, email, nickname, role, true);

            // Act & Assert
            PreconditionViolationException exception = assertThrows(
                    PreconditionViolationException.class,
                    () -> user.changeNickname(null),
                    "拋出 PreconditionException"
            );

            assertTrue(exception.getMessage().contains("New nickname"), "例外訊息包含 'New nickname'");
        }

        @Test
        @DisplayName("Cannot change nickname of a deleted user")
        void change_nickname_of_deleted_user_should_throw_exception() {
            // Arrange: 創建並刪除使用者
            User user = new User(userId, username, password, email, nickname, role, true);
            user.markAsDeleted(executorUserId);

            // Act & Assert
            PreconditionViolationException exception = assertThrows(
                    PreconditionViolationException.class,
                    () -> user.changeNickname("newNickname"),
                    "拋出 PreconditionException"
            );

            assertTrue(exception.getMessage().contains("User must not be deleted"), "例外訊息包含 'User must not be deleted'");
        }
    }

    @Nested
    @DisplayName("markAsDeleted() 方法測試")
    class MarkAsDeletedTests {

        @Test
        @DisplayName("Successfully mark user as deleted")
        void mark_user_as_deleted() {
            // Arrange
            User user = new User(userId, username, password, email, nickname, role, true);
            user.clearDomainEvents();

            // Act
            user.markAsDeleted(executorUserId);

            // Assert - 驗證狀態
            assertTrue(user.isDeleted(), "User 已被標記為刪除");

            // Assert - 驗證 Domain Event
            var lastEventOpt = user.getLastDomainEvent();
            assertTrue(lastEventOpt.isPresent(), "產生領域事件");
            assertInstanceOf(UserEvents.UserDeleted.class, lastEventOpt.get(), "產生 UserDeleted 領域事件");

            UserEvents.UserDeleted event = (UserEvents.UserDeleted) lastEventOpt.get();
            assertEquals(userId, event.userId(), "Event userId 正確");
            assertNotNull(event.eventId(), "Event id 不為 null");
        }

        @Test
        @DisplayName("UserDeleted should implement DestructionEvent")
        void user_deleted_should_implement_destruction_event() {
            // Arrange
            User user = new User(userId, username, password, email, nickname, role, true);
            user.clearDomainEvents();

            // Act
            user.markAsDeleted(executorUserId);

            // Assert
            var eventOpt = user.getLastDomainEvent();
            assertTrue(eventOpt.isPresent(), "Event 存在");
            assertInstanceOf(tw.teddysoft.ezddd.entity.InternalDomainEvent.DestructionEvent.class,
                    eventOpt.get(), "UserDeleted 實作 DestructionEvent");
        }

        @Test
        @DisplayName("Cannot mark as deleted with null executor user id")
        void mark_as_deleted_with_null_executor_user_id_should_throw_exception() {
            // Arrange
            User user = new User(userId, username, password, email, nickname, role, true);

            // Act & Assert
            PreconditionViolationException exception = assertThrows(
                    PreconditionViolationException.class,
                    () -> user.markAsDeleted(null),
                    "拋出 PreconditionException"
            );

            assertTrue(exception.getMessage().contains("Executor user id"), "例外訊息包含 'Executor user id'");
        }

        @Test
        @DisplayName("Cannot mark as deleted twice")
        void mark_as_deleted_twice_should_throw_exception() {
            // Arrange
            User user = new User(userId, username, password, email, nickname, role, true);
            user.markAsDeleted(executorUserId);

            // Act & Assert
            PreconditionViolationException exception = assertThrows(
                    PreconditionViolationException.class,
                    () -> user.markAsDeleted(executorUserId),
                    "拋出 PreconditionException"
            );

            assertTrue(exception.getMessage().contains("User must not already be deleted"), "例外訊息包含 'User must not already be deleted'");
        }
    }

    @Nested
    @DisplayName("loginSuccess() 方法測試")
    class LoginSuccessTests {

        @Test
        @DisplayName("Successfully record login success")
        void record_login_success() {
            // Arrange
            User user = new User(userId, username, password, email, nickname, role, true);
            user.clearDomainEvents();

            // Act
            user.loginSuccess();

            // Assert - 驗證 Domain Event
            var lastEventOpt = user.getLastDomainEvent();
            assertTrue(lastEventOpt.isPresent(), "產生領域事件");
            assertInstanceOf(UserEvents.UserLoggedIn.class, lastEventOpt.get(), "產生 UserLoggedIn 領域事件");

            UserEvents.UserLoggedIn event = (UserEvents.UserLoggedIn) lastEventOpt.get();
            assertEquals(userId, event.userId(), "Event userId 正確");
            assertNotNull(event.eventId(), "Event id 不為 null");
        }

        @Test
        @DisplayName("Cannot login success for deleted user")
        void login_success_for_deleted_user_should_throw_exception() {
            // Arrange: 創建並刪除使用者
            User user = new User(userId, username, password, email, nickname, role, true);
            user.markAsDeleted(executorUserId);

            // Act & Assert
            PreconditionViolationException exception = assertThrows(
                    PreconditionViolationException.class,
                    () -> user.loginSuccess(),
                    "拋出 PreconditionException"
            );

            assertTrue(exception.getMessage().contains("User must not be deleted"), "例外訊息包含 'User must not be deleted'");
        }

        @Test
        @DisplayName("Cannot login success for deactivated user")
        void login_success_for_deactivated_user_should_throw_exception() {
            // Arrange: 創建一個未啟用的使用者
            User user = new User(userId, username, password, email, nickname, role, false);

            // Act & Assert
            PreconditionViolationException exception = assertThrows(
                    PreconditionViolationException.class,
                    () -> user.loginSuccess(),
                    "拋出 PreconditionException"
            );

            assertTrue(exception.getMessage().contains("User must be activated"), "例外訊息包含 'User must be activated'");
        }
    }

    @Nested
    @DisplayName("loginFail() 方法測試")
    class LoginFailTests {

        @Test
        @DisplayName("Successfully record login fail")
        void record_login_fail() {
            // Arrange
            User user = new User(userId, username, password, email, nickname, role, true);
            user.clearDomainEvents();

            // Act
            user.loginFail();

            // Assert - 驗證 Domain Event
            var lastEventOpt = user.getLastDomainEvent();
            assertTrue(lastEventOpt.isPresent(), "產生領域事件");
            assertInstanceOf(UserEvents.UserLoggedInFail.class, lastEventOpt.get(), "產生 UserLoggedInFail 領域事件");

            UserEvents.UserLoggedInFail event = (UserEvents.UserLoggedInFail) lastEventOpt.get();
            assertEquals(userId, event.userId(), "Event userId 正確");
            assertNotNull(event.eventId(), "Event id 不為 null");
        }

        @Test
        @DisplayName("Cannot login fail for deleted user")
        void login_fail_for_deleted_user_should_throw_exception() {
            // Arrange: 創建並刪除使用者
            User user = new User(userId, username, password, email, nickname, role, true);
            user.markAsDeleted(executorUserId);

            // Act & Assert
            PreconditionViolationException exception = assertThrows(
                    PreconditionViolationException.class,
                    () -> user.loginFail(),
                    "拋出 PreconditionException"
            );

            assertTrue(exception.getMessage().contains("User must not be deleted"), "例外訊息包含 'User must not be deleted'");
        }

        @Test
        @DisplayName("Can record login fail for deactivated user")
        void login_fail_for_deactivated_user_is_allowed() {
            // Arrange: 創建一個未啟用的使用者
            User user = new User(userId, username, password, email, nickname, role, false);
            user.clearDomainEvents();

            // Act - 應該成功（deactivated user 可以記錄登入失敗）
            assertDoesNotThrow(() -> user.loginFail());

            // Assert
            var lastEventOpt = user.getLastDomainEvent();
            assertTrue(lastEventOpt.isPresent(), "產生領域事件");
            assertInstanceOf(UserEvents.UserLoggedInFail.class, lastEventOpt.get(), "產生 UserLoggedInFail 領域事件");
        }
    }
}
