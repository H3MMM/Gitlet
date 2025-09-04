# Gitlet – 迷你版分布式版本控制系统（Java 实现）

本项目是对 Git 的简化实现，使用 Java 开发。  
它支持提交、分支、合并、检出等核心功能，模拟了 Git 的基本工作原理。  

该项目作为课程作业完成，并取得了**满分**。现在将其独立整理发布，作为我的个人项目。  

---

## 功能特性

- **初始化仓库**：创建 `.gitlet` 目录，开始跟踪文件  
- **提交（Commit）**：保存文件快照与提交信息  
- **暂存区（Stage）**：文件添加与删除操作在提交前进入暂存区  
- **分支管理**：支持创建、切换分支  
- **检出（Checkout）**：恢复指定提交或分支的文件  
- **合并（Merge）**：合并两个分支的修改，包含冲突检测与解决  
- **持久化存储**：所有提交与文件对象序列化保存，支持跨程序运行恢复  

---

## 技术要点

- **开发语言**：Java（JDK 8+）  
- **实现核心**：
  - 文件 I/O 与对象序列化（持久化数据）  
  - 提交图（commit graph）与分支管理  
  - 基于 `HashMap`、`ArrayList`、`HashSet` 的数据结构设计  
  - 图遍历算法（寻找 merge 的 split point）  
  - 冲突文件的格式化输出与处理  

---

## 项目结构

│  Makefile
│  pom.xml
│
├─gitlet
│      Commit.class
│      Commit.java
│      Dumpable.class
│      Dumpable.java
│      DumpObj.class
│      DumpObj.java
│      GitletException.class
│      GitletException.java
│      Main.class
│      Main.java
│      Makefile
│      Repository.class
│      Repository.java
│      sentinel
│      Utils1.class
│      Utils.class
│      Utils.java
│
├─target
│ 
│
└─testing
    │  Makefile
    │  runner.py
    │  staff-runner.py
    │  tester.py
    │  testing文件夹构成.png
    │
    └─samples
    		一系列测试文件

---

## 使用方法

### 1. 克隆项目
```bash
git clone https://github.com/<你的用户名>/gitlet.git
cd gitlet  
```

### 2. 编译

```
javac -d out src/gitlet/*.java
```

### 3. 运行示例

```
# 初始化仓库
java -cp out gitlet.Main init

# 添加文件并提交
java -cp out gitlet.Main add hello.txt
java -cp out gitlet.Main commit "添加 hello.txt"

# 创建并切换分支
java -cp out gitlet.Main branch feature
java -cp out gitlet.Main checkout feature

# 合并分支
java -cp out gitlet.Main checkout master
java -cp out gitlet.Main merge feature
```

## 项目收获

- 深入理解 Git 的底层原理（提交图、分支、合并）
- 掌握 Java 文件 I/O 与序列化的实际应用
- 设计与实现复杂数据结构以支撑实际功能
- 处理合并冲突与边界情况的完整流程

------

## 感想

学计算机一年来，一直很感谢自己当初选对了专业，每次代码跑起来，达到了预期的效果，甚至没达到预期的效果，通过我自己的努力做出的东西，一直让我感到很踏实，Gitlet这个项目从一年前便有所耳闻，直到今年八月份自己上手做完，才感叹自己已经走了这么远。

这是我的第一个小型项目，但绝不是最后一个，希望自己一直能保有这份初心，继续做自己喜欢的事情

祝自己越来越好！