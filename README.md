# Gitlet: A Git-like Version Control System in Java

Gitlet 是一个使用 Java 实现的简化版分布式版本控制系统。它在功能和设计上模仿了 Git 的核心工作原理，支持提交、分支、合并、检出等关键操作。

该项目作为课程作业完成，并取得了**满分**。现在将其独立整理发布，作为我的个人项目。

---

## 特性 (Features)

- **仓库初始化**: 通过 `init` 命令创建 `.gitlet` 目录，用于跟踪和管理版本。
- **暂存区管理**: 使用 `add` 和 `rm` 命令，精确控制下一次提交要包含哪些文件变更。
- **原子性提交**: 通过 `commit` 命令将暂存区的文件快照永久保存为一个提交记录。
- **分支与检出**: 支持 `branch` 创建分支、`checkout` 切换分支或恢复文件，实现了高效的并行开发工作流。
- **历史追溯**: `log` 和 `global-log` 命令可以查看提交历史，帮助开发者理解项目演变过程。
- **合并操作**: `merge` 命令用于合并不同分支的修改，并能自动检测和提示合并冲突。
- **持久化存储**: 所有对象（如提交、文件快照）都被序列化并存储在 `.gitlet` 目录中，确保数据在程序关闭后不丢失。

---

## 安装与使用 (Installation & Usage)

### 环境依赖

- Java Development Kit (JDK) 8 或更高版本。

### 编译项目

1.  克隆或下载本项目到本地。
2.  打开终端，进入项目根目录。
3.  执行以下命令编译 Java 源文件：

    ```bash
    # 假设源文件位于 gitlet/ 目录下，编译输出到 bin/ 目录
    mkdir bin
    javac -d bin gitlet/*.java
    ```

### 如何运行

Gitlet 通过命令行进行操作，基本格式如下：

```bash
java -cp bin gitlet.Main <command> [args]
```

- `<command>`: 你想要执行的 Gitlet 命令，例如 `init`, `add`, `commit`。
- `[args]`: 该命令所需要的参数，例如文件名或提交信息。

---

## 示例 (Examples)

以下是一个基本的工作流演示：

1.  **初始化仓库**
    在一个空目录下，执行 `init` 命令。这会创建一个 `.gitlet` 子目录。

    ```bash
    java -cp bin gitlet.Main init
    ```

2.  **创建文件并提交**
    创建一个新文件，使用 `add` 将其添加到暂存区，然后用 `commit` 提交。

    ```bash
    # 创建一个文件
    echo "hello world" > hello.txt
    
    # 添加到暂存区
    java -cp bin gitlet.Main add hello.txt
    
    # 提交
    java -cp bin gitlet.Main commit "Initial commit: add hello.txt"
    ```

3.  **创建分支并切换**
    基于当前 `master` 分支创建一个名为 `feature` 的新分支，并切换过去。

    ```bash
    # 创建新分支
    java -cp bin gitlet.Main branch feature
    
    # 切换到新分支
    java -cp bin gitlet.Main checkout feature
    ```

4.  **在新分支上修改并合并**
    在 `feature` 分支上修改文件并提交，然后切换回 `master` 分支进行合并。

    ```bash
    # 修改文件并提交
    echo "hello feature" >> hello.txt
    java -cp bin gitlet.Main add hello.txt
    java -cp bin gitlet.Main commit "Update hello.txt in feature branch"
    
    # 切换回 master 分支
    java -cp bin gitlet.Main checkout master
    
    # 合并 feature 分支的修改
    java -cp bin gitlet.Main merge feature
    ```

---

## 项目结构 (Project Structure)

项目主要由 Java 源代码、测试脚本和文档构成。

```
Gitlet/
├── .gitlet/              # Gitlet 仓库数据存储目录 (由 init 命令自动创建)
├── bin/                  # 存放编译后的 .class 文件
├── gitlet/
│   ├── Main.java         # 程序主入口，负责解析和分发命令
│   ├── Repository.java   # 封装了所有 Gitlet 命令的核心逻辑
│   ├── Commit.java       # 定义了“提交”对象的数据结构
│   ├── Utils.java        # 提供文件读写、序列化等工具函数
│   └── ...               # 其他辅助类
│
├── testing/
│   ├── runner.py         # 自动化测试运行器
│   └── samples/          # 存放各类功能的测试用例
│
└── README.md             # 本文档
```

---

## 开发者信息 (Developer Info)

### 贡献

欢迎通过提交 Pull Requests 或报告 Issues 来为本项目做出贡献。请确保您的代码风格与项目保持一致，并通过现有测试。

### 致谢

感谢加州大学伯克利分校 CS61B 课程提供了本项目的初始框架。

### 感想

学计算机一年来，一直很感谢自己当初选对了专业，每次代码跑起来，达到了预期的效果，甚至没达到预期的效果，通过我自己的努力做出的东西，一直让我感到很踏实，Gitlet这个项目从一年前便有所耳闻，直到今年八月份自己上手做完，才感叹自己已经走了这么远。

这是我的第一个小型项目，但绝不是最后一个，希望自己一直能保有这份初心，继续做自己喜欢的事情

祝自己越来越好！

### License

本项目采用 [MIT License](LICENSE.txt) 开源协议。
