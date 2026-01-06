package com.example.aiggregate.user;

import tw.teddysoft.ezddd.entity.DomainEventTypeMapper;
import tw.teddysoft.ezddd.entity.InternalDomainEvent;

import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * User Domain Events
 */
public sealed interface UserEvents extends InternalDomainEvent permits
        UserEvents.UserRegistered,
        UserEvents.UserActivated,
        UserEvents.Unregistered,
        UserEvents.PasswordChanged,
        UserEvents.EmailChanged,
        UserEvents.NicknameChanged,
        UserEvents.UserDeleted,
        UserEvents.UserLoggedIn,
        UserEvents.UserLoggedInFail {

    UserId userId();

    @Override
    default String source() {
        return userId().value();
    }

    /**
     * 使用者註冊事件
     */
    record UserRegistered(
            UserId userId,
            String username,
            String password,
            String email,
            String nickname,
            Role role,
            Boolean isActivated,
            Map<String, String> metadata,
            UUID id,
            Instant occurredOn
    ) implements UserEvents, ConstructionEvent {
        public UserRegistered {
            Objects.requireNonNull(userId, "User id cannot be null");
            Objects.requireNonNull(username, "Username cannot be null");
            Objects.requireNonNull(password, "Password cannot be null");
            Objects.requireNonNull(email, "Email cannot be null");
            Objects.requireNonNull(nickname, "Nickname cannot be null");
            Objects.requireNonNull(role, "Role cannot be null");
            Objects.requireNonNull(isActivated, "IsActivated cannot be null");
            Objects.requireNonNull(metadata, "Metadata cannot be null");
            Objects.requireNonNull(id, "Id cannot be null");
            Objects.requireNonNull(occurredOn, "OccurredOn cannot be null");
        }

        @Override
        public Map<String, String> metadata() {
            return metadata;
        }

        public UUID eventId() {
            return id;
        }
    }

    /**
     * 使用者啟用事件
     */
    record UserActivated(
            UserId userId,
            String executorUserId,
            Map<String, String> metadata,
            UUID id,
            Instant occurredOn
    ) implements UserEvents {
        public UserActivated {
            Objects.requireNonNull(userId, "User id cannot be null");
            Objects.requireNonNull(executorUserId, "Executor user id cannot be null");
            Objects.requireNonNull(metadata, "Metadata cannot be null");
            Objects.requireNonNull(id, "Id cannot be null");
            Objects.requireNonNull(occurredOn, "OccurredOn cannot be null");
        }

        @Override
        public Map<String, String> metadata() {
            return metadata;
        }

        public UUID eventId() {
            return id;
        }
    }

    /**
     * 使用者取消註冊事件
     */
    record Unregistered(
            UserId userId,
            String executorUserId,
            Map<String, String> metadata,
            UUID id,
            Instant occurredOn
    ) implements UserEvents {
        public Unregistered {
            Objects.requireNonNull(userId, "User id cannot be null");
            Objects.requireNonNull(executorUserId, "Executor user id cannot be null");
            Objects.requireNonNull(metadata, "Metadata cannot be null");
            Objects.requireNonNull(id, "Id cannot be null");
            Objects.requireNonNull(occurredOn, "OccurredOn cannot be null");
        }

        @Override
        public Map<String, String> metadata() {
            return metadata;
        }

        public UUID eventId() {
            return id;
        }
    }

    /**
     * 密碼變更事件
     */
    record PasswordChanged(
            UserId userId,
            String oldPassword,
            String newPassword,
            Map<String, String> metadata,
            UUID id,
            Instant occurredOn
    ) implements UserEvents {
        public PasswordChanged {
            Objects.requireNonNull(userId, "User id cannot be null");
            Objects.requireNonNull(oldPassword, "Old password cannot be null");
            Objects.requireNonNull(newPassword, "New password cannot be null");
            Objects.requireNonNull(metadata, "Metadata cannot be null");
            Objects.requireNonNull(id, "Id cannot be null");
            Objects.requireNonNull(occurredOn, "OccurredOn cannot be null");
        }

        @Override
        public Map<String, String> metadata() {
            return metadata;
        }

        public UUID eventId() {
            return id;
        }
    }

    /**
     * Email 變更事件
     */
    record EmailChanged(
            UserId userId,
            String oldEmail,
            String newEmail,
            Map<String, String> metadata,
            UUID id,
            Instant occurredOn
    ) implements UserEvents {
        public EmailChanged {
            Objects.requireNonNull(userId, "User id cannot be null");
            Objects.requireNonNull(oldEmail, "Old email cannot be null");
            Objects.requireNonNull(newEmail, "New email cannot be null");
            Objects.requireNonNull(metadata, "Metadata cannot be null");
            Objects.requireNonNull(id, "Id cannot be null");
            Objects.requireNonNull(occurredOn, "OccurredOn cannot be null");
        }

        @Override
        public Map<String, String> metadata() {
            return metadata;
        }

        public UUID eventId() {
            return id;
        }
    }

    /**
     * Nickname 變更事件
     */
    record NicknameChanged(
            UserId userId,
            String oldNickname,
            String newNickname,
            Map<String, String> metadata,
            UUID id,
            Instant occurredOn
    ) implements UserEvents {
        public NicknameChanged {
            Objects.requireNonNull(userId, "User id cannot be null");
            Objects.requireNonNull(oldNickname, "Old nickname cannot be null");
            Objects.requireNonNull(newNickname, "New nickname cannot be null");
            Objects.requireNonNull(metadata, "Metadata cannot be null");
            Objects.requireNonNull(id, "Id cannot be null");
            Objects.requireNonNull(occurredOn, "OccurredOn cannot be null");
        }

        @Override
        public Map<String, String> metadata() {
            return metadata;
        }

        public UUID eventId() {
            return id;
        }
    }

    /**
     * 使用者刪除事件
     */
    record UserDeleted(
            UserId userId,
            Map<String, String> metadata,
            UUID id,
            Instant occurredOn
    ) implements UserEvents, DestructionEvent {
        public UserDeleted {
            Objects.requireNonNull(userId, "User id cannot be null");
            Objects.requireNonNull(metadata, "Metadata cannot be null");
            Objects.requireNonNull(id, "Id cannot be null");
            Objects.requireNonNull(occurredOn, "OccurredOn cannot be null");
        }

        @Override
        public Map<String, String> metadata() {
            return metadata;
        }

        public UUID eventId() {
            return id;
        }
    }

    /**
     * 使用者登入成功事件
     */
    record UserLoggedIn(
            UserId userId,
            Map<String, String> metadata,
            UUID id,
            Instant occurredOn
    ) implements UserEvents {
        public UserLoggedIn {
            Objects.requireNonNull(userId, "User id cannot be null");
            Objects.requireNonNull(metadata, "Metadata cannot be null");
            Objects.requireNonNull(id, "Id cannot be null");
            Objects.requireNonNull(occurredOn, "OccurredOn cannot be null");
        }

        @Override
        public Map<String, String> metadata() {
            return metadata;
        }

        public UUID eventId() {
            return id;
        }
    }

    /**
     * 使用者登入失敗事件
     */
    record UserLoggedInFail(
            UserId userId,
            Map<String, String> metadata,
            UUID id,
            Instant occurredOn
    ) implements UserEvents {
        public UserLoggedInFail {
            Objects.requireNonNull(userId, "User id cannot be null");
            Objects.requireNonNull(metadata, "Metadata cannot be null");
            Objects.requireNonNull(id, "Id cannot be null");
            Objects.requireNonNull(occurredOn, "OccurredOn cannot be null");
        }

        @Override
        public Map<String, String> metadata() {
            return metadata;
        }

        public UUID eventId() {
            return id;
        }
    }

    /**
     * TypeMapper 用於事件序列化/反序列化
     */
    class TypeMapper extends DomainEventTypeMapper.DefaultMapper {
        public static final String MAPPING_TYPE_PREFIX = "UserEvents$";
        public static final String USER_REGISTERED = MAPPING_TYPE_PREFIX + "UserRegistered";
        public static final String USER_ACTIVATED = MAPPING_TYPE_PREFIX + "UserActivated";
        public static final String UNREGISTERED = MAPPING_TYPE_PREFIX + "Unregistered";
        public static final String PASSWORD_CHANGED = MAPPING_TYPE_PREFIX + "PasswordChanged";
        public static final String EMAIL_CHANGED = MAPPING_TYPE_PREFIX + "EmailChanged";
        public static final String NICKNAME_CHANGED = MAPPING_TYPE_PREFIX + "NicknameChanged";
        public static final String USER_DELETED = MAPPING_TYPE_PREFIX + "UserDeleted";
        public static final String USER_LOGGED_IN = MAPPING_TYPE_PREFIX + "UserLoggedIn";
        public static final String USER_LOGGED_IN_FAIL = MAPPING_TYPE_PREFIX + "UserLoggedInFail";

        private static final DomainEventTypeMapper mapper;

        static {
            mapper = DomainEventTypeMapper.create();
            mapper.put(USER_REGISTERED, UserEvents.UserRegistered.class);
            mapper.put(USER_ACTIVATED, UserEvents.UserActivated.class);
            mapper.put(UNREGISTERED, UserEvents.Unregistered.class);
            mapper.put(PASSWORD_CHANGED, UserEvents.PasswordChanged.class);
            mapper.put(EMAIL_CHANGED, UserEvents.EmailChanged.class);
            mapper.put(NICKNAME_CHANGED, UserEvents.NicknameChanged.class);
            mapper.put(USER_DELETED, UserEvents.UserDeleted.class);
            mapper.put(USER_LOGGED_IN, UserEvents.UserLoggedIn.class);
            mapper.put(USER_LOGGED_IN_FAIL, UserEvents.UserLoggedInFail.class);
        }

        public static DomainEventTypeMapper getInstance() {
            return mapper;
        }
    }

    static DomainEventTypeMapper mapper() {
        return TypeMapper.getInstance();
    }
}
