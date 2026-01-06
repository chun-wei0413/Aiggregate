package com.example.aiggregate.user;

import com.example.aiggregate.common.DateProvider;
import tw.teddysoft.ezddd.entity.AggregateRoot;

import java.util.HashMap;
import java.util.UUID;

import static java.lang.String.format;
import static tw.teddysoft.ucontract.Contract.*;

/**
 * User Aggregate Root - State-based 實作
 *
 * 使用者聚合根，管理使用者的註冊、啟用狀態等業務邏輯
 */
public class User extends AggregateRoot<UserId, UserEvents> {
    public static final String CATEGORY = "User";

    private UserId userId;
    private String username;
    private String password;
    private String email;
    private String nickname;
    private Role role;
    private boolean isActivated;
    private boolean isDeleted;

    /**
     * 建構子：註冊新使用者
     *
     * @param userId 使用者 ID
     * @param username 使用者名稱
     * @param password 密碼
     * @param email 電子郵件
     * @param nickname 暱稱
     * @param role 角色
     * @param isActivated 是否啟用
     */
    public User(UserId userId, String username, String password, String email,
                String nickname, Role role, boolean isActivated) {
        super();

        // Step 1: Preconditions - 驗證所有必要參數
        requireNotNull("User id", userId);
        requireNotNull("Username", username);
        requireNotNull("Password", password);
        requireNotNull("Email", email);
        requireNotNull("Nickname", nickname);
        requireNotNull("Role", role);

        // Step 2: 初始化狀態 + 發布事件
        // State-based: 先修改狀態
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.email = email;
        this.nickname = nickname;
        this.role = role;
        this.isActivated = isActivated;
        this.isDeleted = false;  // 默認未刪除

        // 發布 UserRegistered 事件
        apply(new UserEvents.UserRegistered(
                userId,
                username,
                password,
                email,
                nickname,
                role,
                isActivated,
                new HashMap<>(),  // metadata
                UUID.randomUUID(),
                DateProvider.now()
        ));

        // Step 3: Postconditions - 驗證狀態和事件
        ensure(format("User id is '%s'", userId), () -> getId().equals(userId));
        ensure(format("Username is '%s'", username), () -> this.username.equals(username));
        ensure(format("Password is '%s'", password), () -> this.password.equals(password));
        ensure(format("Email is '%s'", email), () -> this.email.equals(email));
        ensure(format("Nickname is '%s'", nickname), () -> this.nickname.equals(nickname));
        ensure(format("Role is %s", role), () -> this.role.equals(role));
        ensure(format("isActivated is %s", isActivated), () -> this.isActivated == isActivated);
        ensure("isDeleted is false", () -> !this.isDeleted);

        // 驗證 UserRegistered 事件正確產生
        ensure("A UserRegistered event is generated correctly", () -> {
            var lastEventOpt = getLastDomainEvent();
            if (lastEventOpt.isEmpty()) return false;
            var lastEvent = lastEventOpt.get();
            return lastEvent instanceof UserEvents.UserRegistered event &&
                   event.userId().equals(userId) &&
                   event.username().equals(username) &&
                   event.password().equals(password) &&
                   event.email().equals(email) &&
                   event.nickname().equals(nickname) &&
                   event.role().equals(role) &&
                   event.isActivated().equals(isActivated);
        });
    }

    public UserId getId() {
        return userId;
    }

    public String getCategory() {
        return CATEGORY;
    }

    public boolean isDeleted() {
        return isDeleted;
    }

    public void ensureInvariant() {
        // 檢查 Category 正確
        invariant(format("Category is '%s'", CATEGORY), () -> getCategory().equals(CATEGORY));

        // 檢查 ID 不為 null
        invariantNotNull("User Id", userId);

        // 考慮 isDeleted 狀態：已刪除的 User 有不同的不變式要求
        if (!isDeleted) {
            invariantNotNull("Username", username);
            invariantNotNull("Password", password);
            invariantNotNull("Email", email);
            invariantNotNull("Nickname", nickname);
            invariantNotNull("Role", role);
        }
    }

    // Getters
    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getEmail() {
        return email;
    }

    public String getNickname() {
        return nickname;
    }

    public Role getRole() {
        return role;
    }

    public boolean isActivated() {
        return isActivated;
    }

    /**
     * 啟用使用者
     *
     * @param executorUserId 執行者 ID
     */
    public void activate(String executorUserId) {
        // Step 1: Preconditions
        requireNotNull("Executor user id", executorUserId);
        require("User must not be deleted", () -> !isDeleted);

        // Step 2: Early Exit - idempotent
        if (ignore("User is already activated", () -> isActivated)) {
            return;
        }

        // Step 3: Action
        this.isActivated = true;

        apply(new UserEvents.UserActivated(
                userId,
                executorUserId,
                new HashMap<>(),
                UUID.randomUUID(),
                DateProvider.now()
        ));

        // Step 4: Postconditions
        ensure("User is activated", () -> isActivated);
        ensure("A UserActivated event is generated correctly", () -> {
            var lastEventOpt = getLastDomainEvent();
            if (lastEventOpt.isEmpty()) return false;
            var lastEvent = lastEventOpt.get();
            return lastEvent instanceof UserEvents.UserActivated event &&
                   event.userId().equals(userId) &&
                   event.executorUserId().equals(executorUserId);
        });
    }

    /**
     * 停用使用者（取消註冊）
     *
     * @param executorUserId 執行者 ID
     */
    public void deactivate(String executorUserId) {
        // Step 1: Preconditions
        requireNotNull("Executor user id", executorUserId);
        require("User must not be deleted", () -> !isDeleted);

        // Step 2: Early Exit - idempotent
        if (ignore("User is already deactivated", () -> !isActivated)) {
            return;
        }

        // Step 3: Action
        this.isActivated = false;

        apply(new UserEvents.Unregistered(
                userId,
                executorUserId,
                new HashMap<>(),
                UUID.randomUUID(),
                DateProvider.now()
        ));

        // Step 4: Postconditions
        ensure("User is deactivated", () -> !isActivated);
        ensure("An Unregistered event is generated correctly", () -> {
            var lastEventOpt = getLastDomainEvent();
            if (lastEventOpt.isEmpty()) return false;
            var lastEvent = lastEventOpt.get();
            return lastEvent instanceof UserEvents.Unregistered event &&
                   event.userId().equals(userId) &&
                   event.executorUserId().equals(executorUserId);
        });
    }

    /**
     * 變更密碼
     *
     * @param newPassword 新密碼
     */
    public void changePassword(String newPassword) {
        // Step 1: Preconditions
        requireNotNull("New password", newPassword);
        require("User must not be deleted", () -> !isDeleted);

        // Step 2: Early Exit - 不是 idempotent，但避免無意義的變更
        if (ignore("Password unchanged", () -> this.password.equals(newPassword))) {
            return;
        }

        // Step 3: Action
        var oldPassword = this.password;
        this.password = newPassword;

        apply(new UserEvents.PasswordChanged(
                userId,
                oldPassword,
                newPassword,
                new HashMap<>(),
                UUID.randomUUID(),
                DateProvider.now()
        ));

        // Step 4: Postconditions
        ensure(format("Password is changed to '%s'", newPassword), () -> this.password.equals(newPassword));
        ensure("Password is different from old", () -> !this.password.equals(oldPassword));
        ensure("A PasswordChanged event is generated correctly", () -> {
            var lastEventOpt = getLastDomainEvent();
            if (lastEventOpt.isEmpty()) return false;
            var lastEvent = lastEventOpt.get();
            return lastEvent instanceof UserEvents.PasswordChanged event &&
                   event.userId().equals(userId) &&
                   event.oldPassword().equals(oldPassword) &&
                   event.newPassword().equals(newPassword);
        });
    }

    /**
     * 變更 Email
     *
     * @param newEmail 新 Email
     */
    public void changeEmail(String newEmail) {
        // Step 1: Preconditions
        requireNotNull("New email", newEmail);
        require("User must not be deleted", () -> !isDeleted);

        // Step 2: Early Exit - 不是 idempotent，但避免無意義的變更
        if (ignore("Email unchanged", () -> this.email.equals(newEmail))) {
            return;
        }

        // Step 3: Action
        var oldEmail = this.email;
        this.email = newEmail;

        apply(new UserEvents.EmailChanged(
                userId,
                oldEmail,
                newEmail,
                new HashMap<>(),
                UUID.randomUUID(),
                DateProvider.now()
        ));

        // Step 4: Postconditions
        ensure(format("Email is changed to '%s'", newEmail), () -> this.email.equals(newEmail));
        ensure("Email is different from old", () -> !this.email.equals(oldEmail));
        ensure("An EmailChanged event is generated correctly", () -> {
            var lastEventOpt = getLastDomainEvent();
            if (lastEventOpt.isEmpty()) return false;
            var lastEvent = lastEventOpt.get();
            return lastEvent instanceof UserEvents.EmailChanged event &&
                   event.userId().equals(userId) &&
                   event.oldEmail().equals(oldEmail) &&
                   event.newEmail().equals(newEmail);
        });
    }

    /**
     * 變更 Nickname
     *
     * @param newNickname 新 Nickname
     */
    public void changeNickname(String newNickname) {
        // Step 1: Preconditions
        requireNotNull("New nickname", newNickname);
        require("User must not be deleted", () -> !isDeleted);

        // Step 2: Early Exit - idempotent
        if (ignore("Nickname unchanged", () -> this.nickname.equals(newNickname))) {
            return;
        }

        // Step 3: Action
        var oldNickname = this.nickname;
        this.nickname = newNickname;

        apply(new UserEvents.NicknameChanged(
                userId,
                oldNickname,
                newNickname,
                new HashMap<>(),
                UUID.randomUUID(),
                DateProvider.now()
        ));

        // Step 4: Postconditions
        ensure(format("Nickname is changed to '%s'", newNickname), () -> this.nickname.equals(newNickname));
        ensure("Nickname is different from old", () -> !this.nickname.equals(oldNickname));
        ensure("A NicknameChanged event is generated correctly", () -> {
            var lastEventOpt = getLastDomainEvent();
            if (lastEventOpt.isEmpty()) return false;
            var lastEvent = lastEventOpt.get();
            return lastEvent instanceof UserEvents.NicknameChanged event &&
                   event.userId().equals(userId) &&
                   event.oldNickname().equals(oldNickname) &&
                   event.newNickname().equals(newNickname);
        });
    }

    /**
     * 標記使用者為已刪除（軟刪除）
     *
     * @param executorUserId 執行者 ID
     */
    public void markAsDeleted(String executorUserId) {
        // Step 1: Preconditions
        requireNotNull("Executor user id", executorUserId);
        require("User must not already be deleted", () -> !isDeleted);

        // Step 2: 無 Early Exit - NOT idempotent

        // Step 3: Action
        this.isDeleted = true;

        apply(new UserEvents.UserDeleted(
                userId,
                new HashMap<>(),
                UUID.randomUUID(),
                DateProvider.now()
        ));

        // Step 4: Postconditions
        ensure("User is marked as deleted", () -> isDeleted);
        ensure("A UserDeleted event is generated correctly", () -> {
            var lastEventOpt = getLastDomainEvent();
            if (lastEventOpt.isEmpty()) return false;
            var lastEvent = lastEventOpt.get();
            return lastEvent instanceof UserEvents.UserDeleted event &&
                   event.userId().equals(userId);
        });
    }

    /**
     * 使用者登入成功
     */
    public void loginSuccess() {
        // Step 1: Preconditions
        require("User must not be deleted", () -> !isDeleted);
        require("User must be activated", () -> isActivated);

        // Step 2: 無 Early Exit - NOT idempotent

        // Step 3: Action
        apply(new UserEvents.UserLoggedIn(
                userId,
                new HashMap<>(),
                UUID.randomUUID(),
                DateProvider.now()
        ));

        // Step 4: Postconditions
        ensure("A UserLoggedIn event is generated correctly", () -> {
            var lastEventOpt = getLastDomainEvent();
            if (lastEventOpt.isEmpty()) return false;
            var lastEvent = lastEventOpt.get();
            return lastEvent instanceof UserEvents.UserLoggedIn event &&
                   event.userId().equals(userId);
        });
    }

    /**
     * 使用者登入失敗
     */
    public void loginFail() {
        // Step 1: Preconditions
        require("User must not be deleted", () -> !isDeleted);

        // Step 2: 無 Early Exit - NOT idempotent

        // Step 3: Action
        apply(new UserEvents.UserLoggedInFail(
                userId,
                new HashMap<>(),
                UUID.randomUUID(),
                DateProvider.now()
        ));

        // Step 4: Postconditions
        ensure("A UserLoggedInFail event is generated correctly", () -> {
            var lastEventOpt = getLastDomainEvent();
            if (lastEventOpt.isEmpty()) return false;
            var lastEvent = lastEventOpt.get();
            return lastEvent instanceof UserEvents.UserLoggedInFail event &&
                   event.userId().equals(userId);
        });
    }
}
