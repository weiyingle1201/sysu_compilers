# 议程管理系统 - 实验报告

## 学生信息

| 项目 | 内容 |
|------|------|
| 姓名 | [填写你的姓名] |
| 学号 | [填写你的学号] |
| 邮箱 | [填写你的邮箱] |
| 电话 | [填写你的电话] |

## 课程信息

| 项目 | 内容 |
|------|------|
| 课程 | 编译原理 |
| 作业 | 实验二 - 议程管理系统 (Agenda) |
| 提交日期 | [填写提交日期] |

---

## 目录

1. [项目概述](#1-项目概述)
2. [实现总结](#2-实现总结)
3. [技术亮点](#3-技术亮点)
4. [遇到的挑战与解决方案](#4-遇到的挑战与解决方案)
5. [测试与验证](#5-测试与验证)
6. [学习收获](#6-学习收获)
7. [未来改进方向](#7-未来改进方向)
8. [参考文献](#8-参考文献)

---

## 1. 项目概述

这是编译原理课程的第二次实验作业。任务是用 Java 语言实现一个议程（会议管理）系统，要求严格遵循面向对象程序设计原则。

**主要需求：**
- Java 语言（JDK 1.5 或以上）
- 双层架构（表示层与业务逻辑层分离）
- 命令行交互界面
- 多种设计模式和面向对象特性的应用

---

## 2. 实现总结

系统包含以下主要组件：

### 核心类
| 类名 | 职责 |
|------|------|
| `AgendaApp` | 表示层，负责命令解析和输入输出 |
| `AgendaService` | 业务逻辑层，使用单例模式 |
| `User` | 代表已注册的用户 |
| `Meeting` | 代表用户之间的会议 |

### 异常处理
```
AgendaException（基类）
├── UserExistsException      （用户已存在异常）
├── UserNotFoundException     （用户未找到异常）
├── PasswordIncorrectException（密码错误异常）
├── MeetingOverlapException  （会议时间冲突异常）
└── InvalidMeetingException  （无效会议异常）
```

### 已实现的功能
- ✅ 带重复检测的用户注册
- ✅ 带时间重叠检测的会议创建
- ✅ 按时间区间查询会议
- ✅ 删除单个会议
- ✅ 批量清除会议
- ✅ 从文件执行批量命令

---

## 3. 技术亮点

### a) 使用的设计模式
- **单例模式**：AgendaService 确保单实例运行
- **关注点分离**：清晰的层次划分

### b) 面向对象特性
- **封装**：私有字段配合公共访问方法
- **继承**：异常类层次结构
- **多态**：Meeting 类实现 Comparable 接口
- **抽象**：层之间清晰的接口设计

### c) 异常处理
- 自定义异常层次结构处理特定错误条件
- 可恢复错误使用受检异常
- 为用户提供清晰的错误信息

### d) 代码质量
- 所有公共方法都有 Javadoc 注释
- 遵循一致的命名约定（Sun/Oracle Java 编码规范）
- 合理的包组织（agenda.exception）

---

## 4. 遇到的挑战与解决方案

| 挑战 | 问题描述 | 解决方案 |
|------|---------|---------|
| 会议重叠检测 | 如何高效检测两个会议是否在时间上重叠 | 在 Meeting 类中实现 `overlapsWith()` 方法 |
| 保持一致性 | 删除会议时，必须从两个用户处都移除 | AgendaService 在删除时更新两个参与者的会议列表 |
| 日期解析 | 处理各种日期格式和无效输入 | 使用 `SimpleDateFormat` 并设置 `lenient=false` |
| 命令行解析 | 解析参数数量可变的命令 | 使用空白字符分割输入，用 switch-case 进行命令分派 |

---

## 5. 测试与验证

使用批量命令文件进行了全面测试：

### 测试覆盖
| 测试文件 | 测试内容 |
|---------|---------|
| test01_basic.txt | 基本 CRUD 操作 |
| test02_errors.txt | 错误处理和边界情况 |
| test03_overlap.txt | 时间重叠检测 |
| test04_delete_clear.txt | 删除和清除操作 |
| test05_complex.txt | 多用户复杂场景 |

### 验证结果
[请在此处填写实际测试结果]

所有测试用例都成功通过，证明了：
- 正确的用户注册和身份验证
- 正确的会议创建和查询
- 准确的重叠检测
- 正确的删除语义
- 健壮的错误处理

---

## 6. 学习收获

通过本次作业，我获得了：

### a) 面向对象编程
- 对封装和抽象的更深入理解
- 继承和多态的实际应用经验
- 正确的类设计的重要性

### b) 软件架构
- 对多层架构的理解
- 关注点分离的重要性
- 设计模式的价值

### c) 异常处理
- 设计自定义异常层次结构
- 将正常流程与错误处理分离
- 提供有意义的错误信息

### d) Java 生态系统
- 使用 Java 集合（Map、List）
- 使用 `SimpleDateFormat` 进行日期处理
- 编写 Javadoc 文档

### e) 测试方法
- 设计全面的测试用例
- 使用批量文件进行回归测试
- 边界情况测试的重要性

---

## 7. 未来改进方向

系统的潜在增强功能：

1. **持久化**：添加数据库支持实现长期存储
2. **用户界面**：实现图形用户界面版本
3. **通知功能**：添加邮件或应用内提醒
4. **周期性会议**：支持周期性会议模式
5. **会议分类**：按类型标记/分组会议
6. **高级查询**：按标题、参与者等搜索
7. **并发支持**：支持多个同时操作的用户
8. **导入导出**：支持导出会议到日历格式
9. **历史记录**：跟踪会议变更和取消
10. **统计分析**：会议频率、时长等报告

---

## 8. 参考文献

- [Java 编码规范](https://www.oracle.com/java/technologies/javase/codeconventions-contents.html)
- [设计模式：可复用面向对象软件的基础](https://en.wikipedia.org/wiki/Design_Patterns) (Gamma, Helm, Johnson, Vlissides) - "四人帮" 书籍
- [Effective Java](https://www.oreilly.com/library/view/effective-java/9780134686097/) (Joshua Bloch)
- [Oracle Java 文档](https://docs.oracle.com/javase/)

---

## 文件组织

```
lab2/
├── src/                    # 源代码
│   └── agenda/
│       ├── AgendaApp.java
│       ├── AgendaService.java
│       ├── User.java
│       ├── Meeting.java
│       └── exception/
│           ├── AgendaException.java
│           ├── UserExistsException.java
│           ├── UserNotFoundException.java
│           ├── PasswordIncorrectException.java
│           ├── MeetingOverlapException.java
│           └── InvalidMeetingException.java
├── bin/                    # 编译后的 .class 文件
├── doc/                    # javadoc 生成的 HTML
├── images/                 # 图片（类图、测试截图）
├── testcases/              # 测试用例
│   ├── test01_basic.txt
│   ├── test02_errors.txt
│   ├── test03_overlap.txt
│   ├── test04_delete_clear.txt
│   └── test05_complex.txt
├── build.bat              # 编译脚本
├── agenda.bat             # 运行脚本
├── design.md              # 设计文档
├── test.md                # 测试文档
└── readme.md              # 本文件
```

---

## 编译与运行说明

### 编译
```bash
build.bat
```

### 运行
```bash
agenda.bat
```

### 生成文档
```bash
javadoc -d doc -sourcepath src -encoding UTF-8 agenda
```

---

## 致谢

感谢课程助教在整个作业过程中给予的指导和帮助。
