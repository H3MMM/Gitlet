# Gitlet

2025.7.29 学计算机一年来最伟大的工程开工了！

## 简介

![image-20250729105702956](attachments/image-20250729105702956.png)

![image-20250729130104609](attachments/image-20250729130104609.png)

Gitlet的思维模型以及各功能区的作用

![image-20250729114158717](attachments/image-20250729114158717.png)

![image-20250729143732050](attachments/image-20250729143732050.png)

每个commit应该怎么实现和不同文件夹的blob.txt的文件的交互

![image-20250729144145076](attachments/image-20250729144145076.png)

不应该使用计数commit1，2……而是采用sha1函数生成特定哈希值，保证特殊性

做的过程中可以仿照真正的git，看看.git文件夹里面的文件结构

## Gitlet和Git的区别

Gitlet是简单版的git，使用checkout时会重置整个文件夹的状态，使用不会有头节点分离的情况出现

1.  **使用“扁平目录”，不处理子目录**

- 真正的 Git 会处理目录结构（比如有子文件夹），而 Gitlet **只处理一个没有子目录的“扁平目录”**。
- 每个提交只存储这个扁平目录下的文件内容，不处理嵌套结构。

🧠 **简化点**：不用处理文件夹结构，少了很多复杂路径的管理。

------

2.  **限制合并操作只允许两个父节点**

- 在 Git 里，一个合并提交可以有**多个父提交**（比如 octopus merge）。
- Gitlet 简化为：**一个合并最多只能有两个父节点**（典型的“两个分支合并成一个”情况）。

🧠 **简化点**：合并逻辑简单了，只需要考虑两条历史线。

------

3.  **简化提交的元数据**

- 真正的 Git 可能记录作者、邮箱、签名、提交对象等丰富元信息。
- Gitlet 中的每个提交只包含：
  - 日志信息（log message）
  - 时间戳（timestamp）
  - 文件名到 blob 的映射（即文件快照）
  - 父提交引用（parent）
  - 如果是合并提交，还会多一个第二父引用（second parent）

🧠 **简化点**：不存复杂信息，仅保留核心用于记录和还原。

Git中使用SHA-1(Secure Hash 1)来计算一个commit的id(运用内容的字节)，哈希冲突的概率很小很小，可以忽略

注意点：

需要一个.gitlet的隐藏文件夹来存储所有旧文件的copy和元数据

绝大多数命令有时间和空间要求

有一些特殊的错误情况需要打印相应的提示语句

## 各命令实现要点

### init

在当前目录创建一个.gitlet文件夹，并初始化构造第一个commit(branch=master,timestamp=00:00:00 UTC, Thursday, 1 January 1970)

运行时间：常数

错误情况：避免重复初始化

## Utils辅助函数

### sha1(Object ..)

对传进来的对象使用sha1哈希函数，有Object和List两种重载

### restrictedDelete(File f)

如果f不是文件夹，则删除f这个文件，有File和String两种重载

### readContents(FIle f)

若文件存在，返回一个包含文件内容的字节数组

### readContentsAsString(File file)

若文件存在，将文件内容读取为字符串并返回

### writeContents(File file, Object... contents)

向指定文件写入内容

### writeObject(File file, Serializable obj)

向指定文件写入对象(需实现Serializable接口)

### readObject(File f,Class<T> expectedClass)

从指定文件读取指定类型的对象

### plainFilenamesIn(File dir)

以字符串链表的形式返回dir这个目录下的所有文件名称

### join(String first, String... others)

把两个参数拼在一起形成一个文件路径，并返回这个文件指针

### serialize(Serializable obj)

把obj序列化

### GitletException error(String msg, Object... args)

返回一个GitletException类型的错误

### message(String msg, Object... args)

打印一个错误信息
