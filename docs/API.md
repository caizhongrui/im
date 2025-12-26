# API 接口文档

## 基础信息

- **Base URL**: `http://localhost:8080/api`
- **认证方式**: JWT Bearer Token
- **内容类型**: `application/json`

## 通用响应格式

```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

### 状态码说明

| 状态码 | 说明 |
|--------|------|
| 200 | 成功 |
| 400 | 请求参数错误 |
| 401 | 未认证 |
| 403 | 无权限 |
| 404 | 资源不存在 |
| 500 | 服务器错误 |

---

## 1. 认证模块

### 1.1 用户注册

**POST** `/auth/register`

**请求参数**
```json
{
  "username": "string",    // 用户名，4-20字符
  "password": "string",    // 密码，6-20字符
  "nickname": "string",    // 昵称，可选
  "email": "string",       // 邮箱，可选
  "phone": "string"        // 手机号，可选
}
```

**响应**
```json
{
  "code": 200,
  "message": "注册成功",
  "data": {
    "id": 1,
    "username": "testuser",
    "nickname": "测试用户",
    "avatar": null,
    "createdAt": "2024-01-01T00:00:00"
  }
}
```

### 1.2 用户登录

**POST** `/auth/login`

**请求参数**
```json
{
  "username": "string",
  "password": "string"
}
```

**响应**
```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "user": {
      "id": 1,
      "username": "testuser",
      "nickname": "测试用户",
      "avatar": "https://..."
    }
  }
}
```

### 1.3 刷新 Token

**POST** `/auth/refresh`

**请求头**
```
Authorization: Bearer <token>
```

**响应**
```json
{
  "code": 200,
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9..."
  }
}
```

---

## 2. 用户模块

### 2.1 获取当前用户信息

**GET** `/users/me`

**响应**
```json
{
  "code": 200,
  "data": {
    "id": 1,
    "username": "testuser",
    "nickname": "测试用户",
    "avatar": "https://...",
    "email": "test@example.com",
    "phone": "13800138000",
    "status": "ACTIVE",
    "lastLoginTime": "2024-01-01T12:00:00",
    "createdAt": "2024-01-01T00:00:00"
  }
}
```

### 2.2 更新用户信息

**PUT** `/users/me`

**请求参数**
```json
{
  "nickname": "string",
  "avatar": "string",
  "email": "string",
  "phone": "string"
}
```

### 2.3 修改密码

**PUT** `/users/me/password`

**请求参数**
```json
{
  "oldPassword": "string",
  "newPassword": "string"
}
```

### 2.4 搜索用户

**GET** `/users/search?keyword={keyword}`

**响应**
```json
{
  "code": 200,
  "data": [
    {
      "id": 2,
      "username": "user2",
      "nickname": "用户2",
      "avatar": "https://..."
    }
  ]
}
```

---

## 3. 会话模块

### 3.1 创建会话

**POST** `/conversations`

**请求参数**
```json
{
  "type": "PRIVATE|GROUP",       // 会话类型
  "targetUserId": 2,             // 私聊目标用户ID
  "name": "string",              // 群聊名称
  "avatar": "string",            // 群聊头像
  "memberIds": [2, 3, 4]         // 群聊成员ID列表
}
```

**响应**
```json
{
  "code": 200,
  "data": {
    "id": 1,
    "type": "PRIVATE",
    "name": "用户2",
    "avatar": "https://...",
    "ownerId": null,
    "lastMessage": null,
    "lastMessageTime": null,
    "unreadCount": 0,
    "isPinned": false,
    "isMuted": false,
    "createdAt": "2024-01-01T00:00:00"
  }
}
```

### 3.2 获取或创建私聊会话

**POST** `/conversations/private/{targetUserId}`

### 3.3 获取会话列表

**GET** `/conversations`

**响应**
```json
{
  "code": 200,
  "data": [
    {
      "id": 1,
      "type": "PRIVATE",
      "name": "用户2",
      "avatar": "https://...",
      "lastMessage": {
        "id": 100,
        "type": "TEXT",
        "content": "你好",
        "senderId": 2,
        "senderName": "用户2",
        "sendTime": "2024-01-01T12:00:00"
      },
      "lastMessageTime": "2024-01-01T12:00:00",
      "unreadCount": 3,
      "isPinned": true,
      "isMuted": false
    }
  ]
}
```

### 3.4 获取会话详情

**GET** `/conversations/{conversationId}`

### 3.5 置顶会话

**PUT** `/conversations/{conversationId}/pin?isPinned={true|false}`

### 3.6 静音会话

**PUT** `/conversations/{conversationId}/mute?isMuted={true|false}`

### 3.7 标记会话已读

**PUT** `/conversations/{conversationId}/read?lastMessageId={messageId}`

### 3.8 删除会话

**DELETE** `/conversations/{conversationId}`

### 3.9 获取会话成员

**GET** `/conversations/{conversationId}/members`

---

## 4. 消息模块

### 4.1 发送消息

**POST** `/messages`

**请求参数**
```json
{
  "conversationId": 1,
  "type": "TEXT|IMAGE|FILE|CODE",
  "content": "消息内容",
  "replyToId": null,              // 回复消息ID，可选
  "atUserIds": [2, 3],            // @用户ID列表，可选
  "clientMessageId": "uuid"       // 客户端消息ID，用于去重
}
```

**响应**
```json
{
  "code": 200,
  "data": {
    "id": 101,
    "conversationId": 1,
    "senderId": 1,
    "senderName": "测试用户",
    "senderAvatar": "https://...",
    "type": "TEXT",
    "content": "消息内容",
    "replyToId": null,
    "replyTo": null,
    "atUserIds": [2, 3],
    "status": "SENT",
    "sendTime": "2024-01-01T12:00:00",
    "createdAt": "2024-01-01T12:00:00"
  }
}
```

### 4.2 获取会话消息列表

**GET** `/messages/conversation/{conversationId}?beforeMessageId={id}&limit={50}`

**参数说明**
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| beforeMessageId | Long | 否 | 获取此ID之前的消息 |
| limit | int | 否 | 返回数量，默认50，最大100 |

**响应**
```json
{
  "code": 200,
  "data": [
    {
      "id": 100,
      "conversationId": 1,
      "senderId": 2,
      "senderName": "用户2",
      "senderAvatar": "https://...",
      "type": "TEXT",
      "content": "你好",
      "replyToId": null,
      "replyTo": null,
      "atUserIds": null,
      "status": "SENT",
      "sendTime": "2024-01-01T11:59:00"
    }
  ]
}
```

### 4.3 获取消息详情

**GET** `/messages/{messageId}`

### 4.4 撤回消息

**POST** `/messages/{messageId}/revoke`

> 只能撤回自己发送的消息，且发送时间不超过2分钟

### 4.5 删除消息

**DELETE** `/messages/{messageId}`

### 4.6 获取未读消息

**GET** `/messages/unread/{conversationId}`

### 4.7 批量获取消息

**POST** `/messages/batch`

**请求参数**
```json
[101, 102, 103]
```

---

## 5. 群组模块

### 5.1 创建群组

**POST** `/groups`

**请求参数**
```json
{
  "name": "群组名称",
  "avatar": "https://...",
  "description": "群组描述",
  "memberIds": [2, 3, 4],
  "maxMembers": 500
}
```

**响应**
```json
{
  "code": 200,
  "data": {
    "id": 1,
    "name": "群组名称",
    "avatar": "https://...",
    "description": "群组描述",
    "ownerId": 1,
    "ownerName": "测试用户",
    "type": "NORMAL",
    "maxMembers": 500,
    "memberCount": 4,
    "conversationId": 10,
    "createdAt": "2024-01-01T00:00:00"
  }
}
```

### 5.2 获取群组详情

**GET** `/groups/{groupId}`

### 5.3 获取我的群组列表

**GET** `/groups`

### 5.4 更新群组信息

**PUT** `/groups/{groupId}`

**请求参数**
```json
{
  "name": "新名称",
  "avatar": "https://...",
  "description": "新描述"
}
```

### 5.5 解散群组

**DELETE** `/groups/{groupId}`

> 仅群主可操作

### 5.6 添加群成员

**POST** `/groups/{groupId}/members`

**请求参数**
```json
[5, 6, 7]
```

### 5.7 移除群成员

**DELETE** `/groups/{groupId}/members/{memberId}`

### 5.8 退出群组

**POST** `/groups/{groupId}/leave`

### 5.9 获取群成员列表

**GET** `/groups/{groupId}/members`

**响应**
```json
{
  "code": 200,
  "data": [
    {
      "userId": 1,
      "nickname": "测试用户",
      "avatar": "https://...",
      "role": "OWNER",
      "groupNickname": "群主昵称",
      "joinTime": "2024-01-01T00:00:00"
    }
  ]
}
```

### 5.10 转让群主

**POST** `/groups/{groupId}/transfer?newOwnerId={userId}`

### 5.11 设置管理员

**POST** `/groups/{groupId}/admin/{memberId}?isAdmin={true|false}`

### 5.12 设置群昵称

**PUT** `/groups/{groupId}/nickname?nickname={nickname}`

### 5.13 创建群公告

**POST** `/groups/{groupId}/announcements`

**请求参数**
```json
{
  "content": "公告内容",
  "isPinned": false
}
```

### 5.14 获取群公告列表

**GET** `/groups/{groupId}/announcements`

**响应**
```json
{
  "code": 200,
  "data": [
    {
      "id": 1,
      "groupId": 1,
      "content": "公告内容",
      "publisherId": 1,
      "publisherName": "测试用户",
      "publisherAvatar": "https://...",
      "isPinned": true,
      "createdAt": "2024-01-01T00:00:00"
    }
  ]
}
```

### 5.15 删除群公告

**DELETE** `/groups/{groupId}/announcements/{announcementId}`

### 5.16 置顶群公告

**PUT** `/groups/{groupId}/announcements/{announcementId}/pin?isPinned={true|false}`

---

## 6. WebSocket 接口

### 连接地址

```
ws://localhost:8081/ws?token={jwt_token}
```

### 消息格式

**发送消息**
```json
{
  "type": "MESSAGE",
  "data": {
    "conversationId": 1,
    "type": "TEXT",
    "content": "消息内容"
  },
  "timestamp": 1704067200000
}
```

**心跳**
```json
{"type": "PING"}
```

**输入状态**
```json
{
  "type": "TYPING",
  "data": {
    "conversationId": 1,
    "targetUserId": 2
  }
}
```

### 接收消息类型

| 类型 | 说明 |
|------|------|
| MESSAGE | 新消息 |
| PONG | 心跳响应 |
| NOTIFY | 系统通知 |
| READ | 已读回执 |
| TYPING | 对方正在输入 |
| REVOKE | 消息撤回 |
| ONLINE | 用户上线 |
| OFFLINE | 用户下线 |
| ERROR | 错误消息 |

---

## 7. 错误码说明

| 错误码 | 说明 |
|--------|------|
| 1001 | 参数校验失败 |
| 1002 | 业务逻辑错误 |
| 2001 | 用户不存在 |
| 2002 | 用户名已存在 |
| 2003 | 密码错误 |
| 2004 | 账号已禁用 |
| 3001 | Token 无效 |
| 3002 | Token 已过期 |
| 4001 | 资源不存在 |
| 4002 | 无操作权限 |
| 4003 | 操作不允许 |
| 5001 | 服务器内部错误 |
