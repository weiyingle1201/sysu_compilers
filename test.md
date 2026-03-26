# 测试文档 - 议程管理系统

## 测试环境

- **Java 版本**：JDK 1.5 或更高
- **操作系统**：Windows/Linux/MacOS
- **编译**：运行 `build.bat` 编译
- **运行**：运行 `agenda.bat` 启动应用，或使用 `batch [fileName]` 运行测试用例

## 测试用例概览

| 测试用例 | 描述 | 测试目的 |
|---------|------|---------|
| test01_basic.txt | 基本用户操作 | 验证注册、添加、查询功能 |
| test02_errors.txt | 错误处理 | 验证异常处理机制 |
| test03_overlap.txt | 时间重叠检测 | 验证冲突检测功能 |
| test04_delete_clear.txt | 删除和清除操作 | 验证会议移除功能 |
| test05_complex.txt | 复杂多用户场景 | 验证系统可扩展性 |

---

## 测试用例 1：基本操作

**文件**：`testcases/test01_basic.txt`

**测试目的**：验证基本的注册、会议创建和查询操作。

**预期结果**：
1. 用户 "Alice" 和 "Bob" 成功注册
2. 三个会议成功添加
3. 3月20日查询 Alice 返回 2 个会议
4. 3月21日查询 Bob 返回 1 个会议
5. 查询 Alice 所有日期返回 3 个会议

**成功标准**：
- 所有注册命令成功
- 所有添加命令成功
- 查询结果数量符合预期

**预期输出示例**：
```
Successfully registered user 'Alice'
Successfully registered user 'Bob'
Successfully added meeting 'Project Discussion'
Successfully added meeting 'Code Review'
Successfully added meeting 'Planning Meeting'
Found 2 meeting(s):
----------------------------------------
Title:   Project Discussion
Sponsor: Alice
Other:   Bob
Start:   2024-03-20 09:00
End:     2024-03-20 10:00
----------------------------------------
...
Found 1 meeting(s):
...
Found 3 meeting(s):
...
```

### 实际运行截图：

![测试1 - 基本操作](images/test01_basic.png)

> **如果没有显示图片，请运行测试并将截图保存为 `images/test01_basic.png`**

---

## 测试用例 2：错误处理

**文件**：`testcases/test02_errors.txt`

**测试目的**：验证正确的错误处理和异常信息。

**测试场景**：

| 场景 | 输入 | 预期行为 |
|------|------|---------|
| 重复用户 | 两次注册相同用户名 | 第二次注册失败并显示错误信息 |
| 不存在的用户 | 与未注册用户添加会议 | 抛出 UserNotFoundException |
| 错误密码 | 使用错误密码添加会议 | 抛出 PasswordIncorrectException |
| 无效日期格式 | 日期格式 "2024/03/20" | 抛出 InvalidMeetingException |
| 结束时间早于开始时间 | 结束时间更早 | 抛出 InvalidMeetingException |

**预期输出示例**：
```
Error: User 'Alice' already exists.
Error: User 'NonExistent' not found.
Error: Password incorrect for user 'UserA'.
Error: Invalid date format: 2024/03/20. Expected format: yyyy-MM-dd HH:mm
Error: Start time cannot be after end time
```

### 实际运行截图：

![测试2 - 错误处理](images/test02_errors.png)

> **如果没有显示图片，请运行测试并将截图保存为 `images/test02_errors.png`**

**成功标准**：
- 所有错误条件产生适当的错误信息
- 错误后系统继续正常运行
- 无崩溃或意外行为

---

## 测试用例 3：时间重叠检测

**文件**：`testcases/test03_overlap.txt`

**测试目的**：验证正确检测并拒绝重叠的会议。

**测试场景**：

| 场景 | 时间 | 是否应成功 |
|------|------|-----------|
| 初始会议 | 09:00-10:00 | 是 |
| 相同时间 | 09:30-10:30 | 否（重叠） |
| 被包含 | 09:15-09:45 | 否（重叠） |
| 包含 | 08:30-10:30 | 否（重叠） |
| 相邻 | 10:00-11:00 | 是（不重叠） |

**预期结果**：
- 第一个会议成功添加
- 会议 2、3、4 被拒绝并显示重叠错误
- 会议 5 成功添加
- 最终查询显示只有 2 个会议

**预期输出示例**：
```
Successfully added meeting 'Meeting1'
Error: Sponsor 'User1' has a time conflict with the new meeting
Error: User 'User1' has a time conflict with the new meeting
Error: User 'User1' has a time conflict with the new meeting
Successfully added meeting 'Meeting5'
Found 2 meeting(s):
----------------------------------------
Title:   Meeting1
Sponsor: User1
Other:   User2
Start:   2024-03-20 09:00
End:     2024-03-20 10:00
----------------------------------------
...
```

### 实际运行截图：

![测试3 - 时间重叠检测](images/test03_overlap.png)

> **如果没有显示图片，请运行测试并将截图保存为 `images/test03_overlap.png`**

**成功标准**：
- 所有尝试后恰好存在 2 个会议
- 只有非重叠的会议被接受

---

## 测试用例 4：删除和清除操作

**文件**：`testcases/test04_delete_clear.txt`

**测试目的**：验证单个会议删除和批量清除用户会议的功能。

**测试设置**：
- 注册 3 个用户：Admin、Worker、Manager
- 在不同用户之间添加 4 个会议

**测试场景**：

| 操作 | 预期结果 |
|------|---------|
| 查询 Admin | 显示 2 个会议 |
| 删除 "Team Standup" | 从 Admin 和 Worker 中移除 "Team Standup" |
| 查询 Admin | 显示 1 个会议 |
| 删除不存在的会议 | 显示错误信息，无变化 |
| 清除 Admin 的会议 | Admin 有 0 个会议 |
| 查询 Admin | 空结果 |
| 查询 Worker | Worker 的会议仍然存在 |

**预期输出示例**：
```
Found 2 meeting(s):
----------------------------------------
Title:   Team Standup
Sponsor: Admin
Other:   Worker
Start:   2024-03-20 09:00
End:     2024-03-20 10:00
----------------------------------------
...
Successfully deleted meeting 'Team Standup'
Found 1 meeting(s):
...
Meeting 'NonExistent' not found
Successfully cleared all meetings for user 'Admin'
No meetings found in the specified time interval
Found 1 meeting(s):  <-- Worker 仍有会议
```

### 实际运行截图：

![测试4 - 删除和清除操作](images/test04_delete_clear.png)

> **如果没有显示图片，请运行测试并将截图保存为 `images/test04_delete_clear.png`**

**成功标准**：
- 删除操作从两个参与者处移除会议
- 清除操作仅影响用户发起的会议
- 其他用户的会议不受影响

---

## 测试用例 5：复杂场景

**文件**：`testcases/test05_complex.txt`

**测试目的**：测试多用户和复杂会议关系场景下的系统功能。

**测试设置**：
- 4 个用户：Alice、Bob、Charlie、Diana
- 在不同用户对之间添加多个会议

**会议分布**：

| 用户 | 发起的会议 | 被预约的会议 | 总计 |
|------|-----------|-------------|------|
| Alice | 3 | 0 | 3 |
| Bob | 2 | 2 | 4 |
| Charlie | 1 | 2 | 3 |
| Diana | 0 | 2 | 2 |

**测试操作**：
1. 查询每个用户的会议（验证数量）
2. 删除 "Daily Standup"
3. 验证 Alice 现在有 2 个会议
4. 验证 Bob 的日程已更新（"Daily Standup" 已消失）

**预期结果**：
- 初始查询显示预期的会议数量
- 删除后，Alice 有 2 个会议，Bob 有 3 个会议
- 所有其他用户日程不受影响

### 实际运行截图：

![测试5 - 复杂场景](images/test05_complex.png)

> **如果没有显示图片，请运行测试并将截图保存为 `images/test05_complex.png`**

**成功标准**：
- 所有初始查询显示正确的会议数量
- 删除正确传播到两个参与者
- 系统正确处理复杂关系

---

## 交互式测试截图

![交互式测试](images/interactive_test.png)

> **如果没有显示图片，请运行交互式测试并将截图保存为 `images/interactive_test.png`**

---

## 运行测试

### 运行单个测试用例

```
$ batch testcases/test01_basic.txt
```

### 运行所有测试

创建批量测试文件 `run_all_tests.txt`：

```
batch testcases/test01_basic.txt
batch testcases/test02_errors.txt
batch testcases/test03_overlap.txt
batch testcases/test04_delete_clear.txt
batch testcases/test05_complex.txt
```

然后运行：
```
$ batch run_all_tests.txt
```

### 交互式测试

使用 `agenda.bat` 启动应用并手动测试命令：
```
$ register testuser testpass
$ add testuser testpass otheruser 2024-03-20 09:00 2024-03-20 10:00 Test
$ query testuser testpass 2024-03-19 00:00 2024-03-21 23:59
$ delete testuser testpass Test
$ quit
```

---

## 测试检查清单

- [ ] 所有用户可以成功注册
- [ ] 重复用户注册被拒绝
- [ ] 会议正确添加
- [ ] 会议出现在两个参与者的日程中
- [ ] 重叠会议被拒绝
- [ ] 无效日期被拒绝
- [ ] 错误密码被拒绝
- [ ] 查询返回正确的会议
- [ ] 删除从两个参与者处移除会议
- [ ] 清除仅影响发起的会议
- [ ] 批量命令顺序执行
- [ ] 错误信息清晰且有帮助

---

## 回归测试

为确保代码修改不破坏现有功能：
1. 任何代码修改后运行所有测试用例
2. 比较输出与预期结果
3. 验证所有测试用例通过

---

## 性能考虑

- 当前实现：会议重叠检查为 O(n)
- 大量用户/会议场景下，可考虑使用区间树等数据结构优化
- 数据库集成可实现大规模应用的持久化

---

## 扩展测试用例（可选增强）

如果扩展系统功能，可添加：
- 并发测试（同时多个操作）
- 性能测试（大量用户和会议）
- 集成测试（与持久层）
- UI 测试（如果添加图形界面）
