# 议程管理系统 - 设计文档

## 1. 系统概述

议程管理系统是一个基于命令行界面的应用程序，用于管理已注册用户之间的会议安排。系统采用双层架构，清晰地分离了表示层和业务逻辑层。

### 1.1 系统架构

```
┌─────────────────────────────────────────────────────────────────┐
│                     表示层 (Presentation Tier)                  │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │                      AgendaApp                           │  │
│  │  - 命令解析                                               │  │
│  │  - 用户交互                                               │  │
│  │  - 输出格式化                                             │  │
│  └────────────────────┬─────────────────────────────────────┘  │
│                       │                                        │
└───────────────────────│────────────────────────────────────────┘
                        │
┌───────────────────────▼────────────────────────────────────────┐
│                   业务逻辑层 (Business Logic Tier)              │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │                   AgendaService                          │  │
│  │  (单例模式 Singleton)                                    │  │
│  │  - 用户管理                                               │  │
│  │  - 会议管理                                               │  │
│  │  - 身份验证                                               │  │
│  └────────────┬──────────────────────┬──────────────────────┘  │
│               │                      │                         │
│  ┌────────────▼──────────┐ ┌────────▼──────────────────────┐ │
│  │       User            │ │     Meeting                     │ │
│  │  - username           │ │  - sponsor (发起人)             │ │
│  │  - password           │ │  - other (被预约人)             │ │
│  │  - initiatedMeetings  │ │  - startTime (开始时间)          │ │
│  │  - scheduledMeetings  │ │  - endTime (结束时间)            │ │
│  └───────────────────────┘ └─────────────────────────────────┘ │
│                                                               │
│  ┌────────────────────────────────────────────────────────┐  │
│  │               自定义异常 (Custom Exceptions)            │  │
│  │  AgendaException (基类)                                 │  │
│  │    ├── UserExistsException      (用户已存在)            │  │
│  │    ├── UserNotFoundException     (用户未找到)            │  │
│  │    ├── PasswordIncorrectException (密码错误)            │  │
│  │    ├── MeetingOverlapException  (会议时间冲突)          │  │
│  │    └── InvalidMeetingException  (无效会议)              │  │
│  └────────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────────┘
```

## 2. 类设计

### 2.1 User（用户类）

**用途**：代表系统中注册的用户。

**属性**：
- `username` (String)：用户的唯一标识
- `password` (String)：用户密码，用于身份验证
- `initiatedMeetings` (List<Meeting>)：用户发起的会议列表
- `scheduledMeetings` (List<Meeting>)：用户被预约的会议列表

**主要方法**：
- `verifyPassword(String password)`：验证用户密码
- `addInitiatedMeeting(Meeting meeting)`：添加发起的会议
- `addScheduledMeeting(Meeting meeting)`：添加被预约的会议
- `removeMeeting(Meeting meeting)`：移除会议
- `isAvailable(Meeting newMeeting)`：检查是否有时间冲突
- `getAllMeetings()`：获取涉及该用户的所有会议

### 2.2 Meeting（会议类）

**用途**：代表两个用户之间的会议。

**属性**：
- `sponsor` (String)：发起会议的用户
- `other` (String)：被预约的用户
- `startTime` (Date)：会议开始时间
- `endTime` (Date)：会议结束时间
- `title` (String)：会议标题/标识

**主要方法**：
- `overlapsWith(Meeting otherMeeting)`：检查时间是否重叠
- `involvesUser(String userName)`：检查用户是否参与会议
- `getOtherParticipant(String userName)`：获取另一参与者

### 2.3 AgendaService（议程服务类）

**用途**：核心业务逻辑类（单例模式）。

**属性**：
- `users` (Map<String, User>)：所有已注册用户的映射
- `allMeetings` (List<Meeting>)：所有会议的列表
- `dateFormat` (SimpleDateFormat)：日期格式化器

**主要方法**：
- `register(String userName, String password)`：注册新用户
- `authenticate(String userName, String password)`：用户身份验证
- `addMeeting(...)`：创建并添加会议
- `queryMeetings(...)`：查询指定时间范围内的会议
- `deleteMeeting(...)`：删除会议
- `clearMeetings(...)`：清除用户发起的所有会议

### 2.4 AgendaApp（应用主类）

**用途**：表示层，处理命令行交互。

**主要方法**：
- `run()`：主程序循环
- `processCommand(...)`：分派命令到服务层
- `handleRegister(...)`、`handleAdd(...)` 等：各命令处理器

### 2.5 异常层次结构

```
Exception
    └── AgendaException (基类)
            ├── UserExistsException      (用户已存在异常)
            ├── UserNotFoundException     (用户未找到异常)
            ├── PasswordIncorrectException (密码错误异常)
            ├── MeetingOverlapException  (会议时间冲突异常)
            └── InvalidMeetingException  (无效会议异常)
```

## 3. 使用的设计模式

### 3.1 单例模式 (Singleton Pattern)

`AgendaService` 类使用单例模式，确保运行期间只有一个实例。这提供了：
- 业务逻辑的单一访问点
- 一致的状态管理
- 线程安全的访问（通过同步方法）

### 3.2 关注点分离 (Separation of Concerns)

系统遵循清晰的分离原则：
- **表示层** (`AgendaApp`)：处理输入/输出和命令解析
- **业务逻辑层** (`AgendaService`、`User`、`Meeting`)：处理核心功能

### 3.3 封装与信息隐藏

- 私有属性配合公共访问器方法
- 返回不可修改的列表以防止外部修改
- 异常处理将错误逻辑与正常流程分离

## 4. UML 类图

### 生成类图图片的方法：

1. 复制下面的 PlantUML 代码
2. 访问 https://plantuml.com/zh/
3. 粘贴代码，生成图片
4. 下载图片，保存为 `images/class-diagram.png`
5. 图片会自动显示在下面

```plantuml
@startuml

package agenda {
    class AgendaApp {
        - AgendaService service
        - Scanner scanner
        - SimpleDateFormat outputFormat
        + AgendaApp()
        + run()
        - processCommand()
        + close()
    }

    class AgendaService {
        - static AgendaService instance
        - Map<String, User> users
        - List<Meeting> allMeetings
        - SimpleDateFormat dateFormat
        + static getInstance()
        + register(userName, password)
        + authenticate(userName, password)
        + addMeeting(...)
        + queryMeetings(...)
        + deleteMeeting(...)
        + clearMeetings(...)
        + resetInstance()
    }

    class User {
        - String username
        - String password
        - List<Meeting> initiatedMeetings
        - List<Meeting> scheduledMeetings
        + User(username, password)
        + getUsername()
        + verifyPassword()
        + addInitiatedMeeting()
        + addScheduledMeeting()
        + removeMeeting()
        + isAvailable()
        + getAllMeetings()
    }

    class Meeting {
        - String sponsor
        - String other
        - Date startTime
        - Date endTime
        - String title
        + Meeting(sponsor, other, start, end, title)
        + getSponsor()
        + getOther()
        + getStartTime()
        + getEndTime()
        + getTitle()
        + overlapsWith()
        + involvesUser()
        + compareTo()
    }
}

package agenda.exception {
    abstract class AgendaException {
        + AgendaException()
        + AgendaException(message)
    }

    class UserExistsException
    class UserNotFoundException
    class PasswordIncorrectException
    class MeetingOverlapException
    class InvalidMeetingException

    AgendaException <|-- UserExistsException
    AgendaException <|-- UserNotFoundException
    AgendaException <|-- PasswordIncorrectException
    AgendaException <|-- MeetingOverlapException
    AgendaException <|-- InvalidMeetingException
}

AgendaApp --> AgendaService : 使用
AgendaService --> User : 管理
AgendaService --> Meeting : 管理
AgendaService --> agenda.exception.AgendaException : 抛出
User --> Meeting : 包含
Meeting --> agenda.exception.InvalidMeetingException : 抛出

@enduml
```

### 类图显示位置：

![UML 类图](images/class-diagram.png)

> **如果没有显示图片，请先在 `images/` 目录下放置 `class-diagram.png` 文件**

## 5. 异常处理策略

系统使用受检异常（checked exception）处理错误条件：

| 异常类型 | 触发条件 | 处理方式 |
|---------|---------|---------|
| `UserExistsException` | 尝试注册已存在的用户名 | 向用户显示错误信息 |
| `UserNotFoundException` | 操作时用户不存在 | 向用户显示错误信息 |
| `PasswordIncorrectException` | 提供的密码错误 | 向用户显示错误信息 |
| `MeetingOverlapException` | 检测到时间冲突 | 会议不添加，显示提示信息 |
| `InvalidMeetingException` | 无效的会议参数 | 显示详细错误信息 |

## 6. 日期处理

- **格式**：`yyyy-MM-dd HH:mm`（如 "2024-03-20 09:00"）
- **实现**：使用 `SimpleDateFormat`，并禁用宽松解析（lenient=false）
- **时区**：使用系统默认时区

## 7. 命令协议

| 命令 | 参数 | 说明 |
|-----|------|------|
| register | userName, password | 注册新用户 |
| add | userName, password, other, start, end, title | 添加会议 |
| query | userName, password, start, end | 查询会议 |
| delete | userName, password, meetingId | 删除会议 |
| clear | userName, password | 清除会议 |
| batch | fileName | 批量执行命令 |
| quit | - | 退出程序 |

## 8. 测试策略

测试用例涵盖：
1. 基本功能（注册、添加、查询）
2. 错误处理（无效输入、重复用户）
3. 边界情况（时间重叠、边界条件）
4. 复杂场景（多用户、大量会议）

详细测试用例见 `test.md`。
