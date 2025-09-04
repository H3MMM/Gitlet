package gitlet;



import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.*;

import static gitlet.Utils.*;



/** Represents a gitlet repository.
 *  does at a high level.
 *
 *
 */
public class Repository {
    /*
     *
     * List all instance variables of the Repository class here with a useful
     * comment above them describing what that variable represents and how that
     * variable is used. We've provided two examples for you.
     */

    /** The current working directory. */
    public static final File CWD = new File(System.getProperty("user.dir"));
    /** The .gitlet directory. */
    public static final File GITLET_DIR = join(CWD, ".gitlet");
    //.gitlet文件夹
    public static final File OBJECT_DIR = join(GITLET_DIR, "Objects");
    //object文件夹，存commit和blob
    public static final File COMMITS_DIR = join(OBJECT_DIR, "Commits");
    //commit文件夹
    public static final File BLOBS_DIR = join(OBJECT_DIR, "Blobs");
    //blob文件夹
    public static final File ADDSTAGES_DIR = join(GITLET_DIR, "addStages");
    //add暂存区
    public static final File REMOVESTAGES_DIR = join(GITLET_DIR, "removeStages");
    //remove暂存区
    public static final File BRANCHES_DIR = join(GITLET_DIR, "Branches");
    //branch文件夹
    public static final File INDEX = join(ADDSTAGES_DIR, "index.txt");
    //index.txt 存储addstage对应关系
    public static final File MASTER = join(GITLET_DIR, "Master.txt");
    //master.txt存储主分支头节点
    public static final File HEAD = join(GITLET_DIR, "HEAD.txt");
    //head.txt存储当前所在分支名称
    public static final File REMOVEFILES = join(REMOVESTAGES_DIR, "removeFiles.txt");
    //removeFile.txt文件，存储removeStage对应关系
    public static final File REMOTEDIR = join(GITLET_DIR, "Remote");
    //remote文件夹，存储远程仓库
    private static HashMap<String, String> addStage = load(INDEX);
    private static HashMap<String, String> removeStages = load(REMOVEFILES);

    //===================  初始化函数  ===================
    static void init() {
        if (isInitialed()) {
            message("A Gitlet version-control system already "
                    + "exists in the current directory.");
            return;
        }
        Commit initCommit = new Commit("initial commit", null);
        GITLET_DIR.mkdir();
        OBJECT_DIR.mkdir();
        ADDSTAGES_DIR.mkdir();
        REMOVESTAGES_DIR.mkdir();
        COMMITS_DIR.mkdir();
        BLOBS_DIR.mkdir();
        BRANCHES_DIR.mkdir();
        REMOTEDIR.mkdir();
        String initID = initCommit.getBlobID();
        File initCommitDir = join(COMMITS_DIR, initID.substring(0, 6));
        initCommitDir.mkdir();
        File initCommitF = join(initCommitDir, initID.substring(6) + ".txt");
        File master = join(BRANCHES_DIR, "master.txt");
        try {
            HEAD.createNewFile();
            MASTER.createNewFile();
            INDEX.createNewFile();
            REMOVEFILES.createNewFile();
            initCommitF.createNewFile();
            master.createNewFile();
            writeObject(initCommitF, initCommit);
            writeContents(master, initCommit.getBlobID());
            updateHead("master");
        } catch (IOException e) {
            System.out.println(e.toString());
            System.exit(0);
        }
    }

    //===================  一些辅助函数  ===================
    public static boolean isInitialed() {
        File f = join(CWD, ".gitlet");
        return f.exists();
    }
    private static HashMap<String, String> load(File indexFile) {
        if (indexFile.exists()) {
            return (HashMap<String, String>) readObject(indexFile, HashMap.class);
        } else {
            return new HashMap<>();
        }
    }

    public static void updateIndex() { //将两个暂存区的内容写入文件，持久化
        writeObject(INDEX, addStage);
        writeObject(REMOVEFILES, removeStages);
    }
    private static void updateHead(String branchName) {  //更新头文件，指向当前分支
        writeContents(HEAD, branchName);
    }


    private static String getCurBranch() {  //得到分支名称
        return readContentsAsString(HEAD);
    }

    private static void updateBranches(Commit c) {  //更新分支头节点
        String curBranch = getCurBranch();
        File f = join(BRANCHES_DIR, curBranch + ".txt");
        writeContents(f, c.getBlobID());
    }

    //这里原本的copyFileTo不安全，不能把二进制数据当作文本，否则复制文件时内容可能会发生变动
    //正确的方法是按字节数组(二进制数据读取)，再按二进制数据写入
    private static void copyFileTo(File source, String fileName, File goal) {
        File newFile = join(goal, fileName);
        byte[] data = readContents(source); // 按字节读
        writeContents(newFile, data);       // 按字节写
    }


    private static void changeCWDContents(String fileName, String fileID) {
        File f = join(BLOBS_DIR, fileID + ".txt");
        copyFileTo(f, fileName, CWD);
    }

    private static Commit getHeadCommit() {
        String branchName = readContentsAsString(HEAD);
        return getBranchCommit(branchName);
    }

    private static void formatPrint(Commit c) {
        String id = c.getBlobID();
        Date date = c.getDate();
        String mes = c.getMessage();
        ArrayList<Commit> parent = c.getParent();
        System.out.println("===");
        Formatter f = new Formatter(Locale.US); //Locale.US表示用英文格式输出
        f.format("commit %s", id);
        System.out.println(f.toString());
        //二战转折点  开始判断是merge还是普通commit
        if (parent.size() >= 2) {
            Commit head = parent.get(0);
            Commit goal = parent.get(1);
            String headID = head.getBlobID().substring(0, 7);
            String goalID = goal.getBlobID().substring(0, 7);
            f = new Formatter(); //清空之前的内容
            f.format("Merge: %s %s", headID, goalID);
            System.out.println(f.toString());
        }
        f = new Formatter(Locale.US); //清空之前的内容
        f.format("%ta %<tb %<td %<tT %<tY %<tz", date);
        System.out.println("Date: " + f.toString());
        System.out.println(mes);
        System.out.println();

    }

    private static void printTitle(String title) {
        System.out.println("=== " + title + " ===");
    }

    private static ArrayList<String> getModificationsNotStaged() {
        ArrayList<String> ans = new ArrayList<>();
        Commit head = getHeadCommit();
        HashMap<String, String> headFiles = head.getFiles();
        List<String> fileInCWD = plainFilenamesIn(CWD); //CWD中的文件(不包含文件夹)
        //对于目前commit追踪的文件有两种符合情况：
        //1.在CWD中变了内容，但是没有add
        //2.从CWD中删除了，却没有加入remove
        for (Map.Entry<String, String> entry: headFiles.entrySet()) {
            //键值对<文件名称，文件sha1ID>
            //分别获取CWD文件ID和commit文件ID，做对比
            String fileName = entry.getKey();
            String fileIDinCommit = entry.getValue();
            //情况2.如果存在于commit中且已经删除且不在remove中
            //文件不可能同时存在修改和删除两种状态，所以用if-else结构
            if (!fileInCWD.contains(fileName)) {
                if (!removeStages.containsKey(fileName)) {
                    ans.add(fileName + " (deleted)");
                }
            } else { //文件存在于CWD的时候
                File fInCWD = join(CWD, fileName); //临时文件，看下内容是否与commit追踪的相同
                //1.在CWD中变了内容，但是没有add
                String fileIDInCWD = sha1(readContents(fInCWD));
                if (!fileIDinCommit.equals(fileIDInCWD) && !addStage.containsValue(fileIDInCWD)) {
                    ans.add(fileName + " (modified)");
                }
            }
        }
        //Commit的内容完结，接下来看addStage中的，也有两种情况
        //1.存在addStage中，但内容不相同(ID不同了)
        //2.存在addStage中，但在CWD中被用户删了
        for (Map.Entry<String, String> entry : addStage.entrySet()) {
            //分别获取CWD文件ID和Stage文件ID，做对比
            String fileName = entry.getKey();
            String fileIDinStage = entry.getValue();
            //文件不可能同时存在修改和删除两种状态，所以用if-else结构
            if (!fileInCWD.contains(fileName)) {
                ans.add(fileName + " (deleted)");
            } else { //文件存在于CWD的时候
                File fInCWD = join(CWD, fileName);
                String fileIDInCWD = sha1(readContents(fInCWD));
                if (!fileIDinStage.equals(fileIDInCWD)) {
                    ans.add(fileName + " (modified)");
                }
            }
        }
        return ans;
    }

    private static ArrayList<String> getUntracked() {
        ArrayList<String> ans = new ArrayList<>();
        List<String> fileInCWD = plainFilenamesIn(CWD);
        Commit head = getHeadCommit();
        HashMap<String, String> headFiles = head.getFiles();
        for (String fileName : fileInCWD) {
            if (!addStage.containsKey(fileName) && !headFiles.containsKey(fileName)) {
                ans.add(fileName);
            }
        }
        return ans;
    }

    private static Commit getBranchCommit(String branch) {
        File branchF = join(BRANCHES_DIR, branch + ".txt");
        if (branch.contains("/")) {
            String[] parts = branch.split("/");
            String dir = parts[0];
            branch = parts[1];
            branchF = join(BRANCHES_DIR, dir);
            branchF = join(branchF, branch + ".txt");
        }
        String commitID = readContentsAsString(branchF);
        return getCommit(commitID);
    }

    private static boolean isExist(String branchName) {
        List<String> curBranches = plainFilenamesIn(BRANCHES_DIR);
        if (branchName.contains("/")) {
            String[] parts = branchName.split("/");
            String dir = parts[0];
            branchName = parts[1];
            File f = join(BRANCHES_DIR, dir);
            curBranches = plainFilenamesIn(f);
        }
        if (curBranches.contains(branchName + ".txt")) {
            return true;
        }
        return false;
    }

    private static File getBlobFileHelper(File blobsDir, String fileID) {
        File f = join(blobsDir, fileID + ".txt");
        if (!f.exists()) {
            message("No file with that id exists.");
        }
        return f;
    }

    private static File getBlobFile(String fileID) {
        return getBlobFileHelper(BLOBS_DIR, fileID);
    }

    private static Commit findSplitPoint(Commit c1, Commit c2) {
        Map<String, Integer> ancestorA = ancestors(c1);
        Map<String, Integer> ancestorB = ancestors(c2);
        String minKey = null;
        int minValue = Integer.MAX_VALUE;
        for (Map.Entry<String, Integer> entry : ancestorB.entrySet()) {
            String ancestorID = entry.getKey();
            if (ancestorA.containsKey(ancestorID) && ancestorA.get(ancestorID) < minValue) {
                minKey = ancestorID;
                minValue = entry.getValue();
            }
        }
        if (minKey != null) {
            return getCommit(minKey);
        }
        return null;
    }

    private static Map<String, Integer> ancestors(Commit start) {
        Deque<Commit> commits = new ArrayDeque<>();
        Map<String, Integer> ancestor = new HashMap<>();
        Set<String> visited = new HashSet<>();
        commits.add(start);
        ancestor.put(start.getBlobID(), 0);
        while (!commits.isEmpty()) {
            Commit c = commits.pop();
            int curDist = ancestor.get(c.getBlobID());
            for (Commit parent : c.getParent()) {
                if (parent != null && !visited.contains(parent.getBlobID())) {
                    String pID = parent.getBlobID();
                    visited.add(pID);
                    ancestor.put(pID, curDist + 1);
                    commits.add(parent);
                }
            }
        }
        return ancestor;
    }

    //===================  功能性函数  ===================
    public static void add(String fileName) {
        //文件名：sha1(原文件内容)，文件内容：序列化(原文件内容)
        //这里的f是CWD下要放进暂存区的文件
        File f = join(CWD, fileName);
        if (!f.exists()) {
            message("File does not exist.");
            return; //注意这里不是错误，不需要throw error
        }
        Commit headCommit = getHeadCommit();
        String newFileId = sha1(readContents(f)); //对文件使用sha1哈希函数
        HashMap<String, String> headFile = headCommit.getFiles();
        //如果和目前的commit相同，不做任何操作
        if (headFile.containsKey(fileName) && headFile.get(fileName).equals(newFileId)) {
            //如果已经在暂存区中则取出
            if (removeStages.containsKey(fileName)) {
                removeStages.remove(fileName); //删除
            }
        } else {
            //和commit不同则执行：1.添加映射关系到Index索引 2.添加处理后的文件到Blobs文件夹
            //1.添加映射关系到Index索引
            if (addStage != null) {
                addStage.put(fileName, newFileId);
            } else {
                addStage = new HashMap<String, String>();
                addStage.put(fileName, newFileId);
            }
            //2.添加处理后的文件到Blobs文件夹
            File newFileF = join(BLOBS_DIR, newFileId + ".txt");
            try {
                newFileF.createNewFile();
                //注意要把f中的内容读取出来，否则序列化的东西不是一个字符串
                writeContents(newFileF, readContents(f));
            } catch (IOException e) {
                System.out.println(e.toString());
                System.exit(0);
            }
        }
    }

    private static void commitHelper(String msg, ArrayList<Commit> parents) {
        if (msg.isEmpty()) {
            Utils.message("Please enter a commit message.");
            return;
        } //msg为空，打印错误信息，注意这里不是一个错误，不用throw error
        boolean isChanged = false;
        Commit firstParent = parents.get(0);
        Commit newNode = new Commit(msg, firstParent);
        if (parents.size() >= 2) {
            isChanged = true;   //merge的特殊化处理
            Commit secondParent = parents.get(1);
            newNode.addParent(secondParent);
            //如果是merge，则改变newNode引用到SplitPoint;
        }
        HashMap<String, String> newNodeFile = newNode.getFiles();
        if (!addStage.isEmpty()) {
            //第一步：将文件ID添加到集合并将addStages文件复制到Blob中
            newNodeFile.putAll(addStage);
            //添加到commit的files变量中
            //第二步：清空addStages
            addStage.clear();
            isChanged = true;
        }
        if (!removeStages.isEmpty()) {
            //第三步：由于files从父commit继承，所以要把removeStage中的文件删除
            for (Map.Entry<String, String> entry : removeStages.entrySet()) {
                if (newNodeFile.containsKey(entry.getKey())) {
                    newNodeFile.remove(entry.getKey());
                    isChanged = true;
                }
            }
            removeStages.clear();
        }
        //第四步：添加本commit信息到Commit文件夹
        String newNodeID = newNode.getBlobID();
        String dirName = newNodeID.substring(0, 6);
        String fileName = newNodeID.substring(6);
        File newDir = join(COMMITS_DIR, dirName);
        File newNodeF = join(newDir, fileName + ".txt");
        try {
            newDir.mkdir();
            newNodeF.createNewFile();
            writeContents(newNodeF, serialize(newNode));
        } catch (IOException e) {
            System.out.println(e.toString());
            System.exit(0);
        }
        //第五步：更新head,master指针和Branch文件夹
        updateHead(getCurBranch());
        updateBranches(newNode);

        if (!isChanged) {
            Utils.message("No changes added to the commit.");
        }
    }

    public static void commit(String msg) {
        ArrayList<Commit> parent = new ArrayList<>();
        parent.add(getHeadCommit());
        commitHelper(msg, parent);
    }

    public static void checkout(Commit commit, String fileName) {
        //分两种情况，第一种，CWD中已经有这份文件，直接用writeContents覆写，第二种，CWD中没有这份文件，用CopyToFile
        List<String> cWDFiles = plainFilenamesIn(CWD);
        HashMap<String, String> commitFiles = commit.getFiles();
        //这里的fileID只是ID，没有“.txt”后缀
        String fileId = commitFiles.get(fileName);
        if (fileId == null) {
            message("File does not exist in that commit.");
            return;
        }
        //要转移的文件  注意这里Blobs里文件以哈希码命名
        File f = join(BLOBS_DIR, fileId + ".txt");
        if (!cWDFiles.contains(fileName)) {
            copyFileTo(f, fileName, CWD);
        } else {
            File fileToChange = join(CWD, fileName);
            writeContents(fileToChange, readContentsAsString(f));
        }
    }

    public static void checkoutFileName(String fileName) {
        Commit headCommit = getHeadCommit();
        checkout(headCommit, fileName);
    }

    public static void checkoutCommit(String commitID, String fileName) {
        //注意，这里的commitID是短的，小于40位
        String dirName = commitID.substring(0, 6);
        File dir = join(COMMITS_DIR, dirName);
        if (!dir.exists()) {
            message("No commit with that id exists.");
            return;
        }
        List<String> commitIDs = plainFilenamesIn(dir);
        String fileID = commitID.substring(6);
        if (commitIDs != null) {
            boolean find = false;
            for (String commitFName : commitIDs) {
                String iDToFind = commitFName.substring(0, fileID.length());
                if (iDToFind.equals(fileID)) {
                    find = true;
                    File commitF = join(dir, commitFName);
                    Commit commitToFind = readObject(commitF, Commit.class);
                    checkout(commitToFind, fileName);
                    break;
                }
            }
            if (!find) {
                message("No commit with that id exists.");
            }
        }
    }

    private static Commit getCommit(String commitID) {
        String dir = commitID.substring(0, 6);
        String fileName = commitID.substring(6);
        File dirF = join(COMMITS_DIR, dir);
        File file = join(dirF, fileName + ".txt");
        return readObject(file, Commit.class);
    }

    private static void checkoutWithCommitID(String commitID) {
        String curBranch = getCurBranch();
        //先找到这个commit下的文件，再检查有没有untracked的，没有则copy到CWD
        Commit cur = getBranchCommit(curBranch);
        Commit goal = getCommit(commitID);
        HashMap<String, String> curFiles = cur.getFiles();
        HashMap<String, String> goalFiles = goal.getFiles();
        List<String> filesInCWD = plainFilenamesIn(CWD);
        for (String fileInCWD : filesInCWD) {
            if (!curFiles.containsKey(fileInCWD) && goalFiles.containsKey(fileInCWD)) {
                message("There is an untracked file in the way; "
                        + "delete it, or add and commit it first.");
                System.exit(0);
            }
            //如果目标branch中不含当前文件且该文件已经被当前curCommit追踪(否则过不了第一个if)，则删除
            if (!goalFiles.containsKey(fileInCWD)) {
                File f = join(CWD, fileInCWD);
                restrictedDelete(f);
            }
        }
        //将要checkout的branch中的文件复制到CWD
        for (Map.Entry<String, String> entry : goalFiles.entrySet()) {
            String newFileName = entry.getKey();
            String newFileID = entry.getValue();
            File newFile = join(BLOBS_DIR, newFileID + ".txt");
            copyFileTo(newFile, newFileName, CWD);
        }
    }
    public static void checkoutBranch(String branch) {
        if (!isExist(branch)) {
            message("No such branch exists.");
            return;
        }
        if (branch.equals(getCurBranch())) {
            message("No need to checkout the current branch.");
            return;
        }
        Commit goal = getBranchCommit(branch);
        String goalID = goal.getBlobID();
        checkoutWithCommitID(goalID);
        //更新HEAD 跳转到目标branch
        updateHead(branch);
        updateBranches(goal);
    }


    public static void log() {
        Commit curCommit = getHeadCommit();
        while (curCommit != null) {
            formatPrint(curCommit);
            ArrayList<Commit> parent = curCommit.getParent();
            curCommit = parent.get(0);
        }
    }

    public static void globalLog() {
        File[] dirs = COMMITS_DIR.listFiles();
        if (dirs != null) {
            for (File dir : dirs) {
                for (File f : dir.listFiles()) {
                    Commit c = readObject(f, Commit.class);
                    formatPrint(c);
                }
            }
        }
    }
    
    public static void rm(String fileName) {
        boolean shouldRm = false;
        //判断一：是不是在addStages里 在的话移除  注意fileName已经带有txt了
        if (addStage != null && addStage.containsKey(fileName)) {
            addStage.remove(fileName);
            shouldRm = true;
        }
        //判断二：如果在commit中  添加到removeStage并删除
        Commit head = getHeadCommit();
        HashMap<String, String> commitFiles = head.getFiles();
        if (commitFiles.containsKey(fileName)) {
            shouldRm = true;
            String fileID = commitFiles.get(fileName);
            File file = join(CWD, fileName);
            restrictedDelete(file);
            removeStages.put(fileName, fileID);  //添加到removeStages
        }
        if (!shouldRm) {
            Utils.message("No reason to remove the file.");
            Utils.error("No reason to remove the file.");
        }
    }

    public static void status() {
        //printBranches
        printTitle("Branches");
        String branch = "*" + getCurBranch();
        List<String> f = plainFilenamesIn(BRANCHES_DIR);
        for (String file : f) {
            file = file.substring(0, file.length() - 4);
            if (!branch.contains(file)) {
                branch += "\n" + file;
            }
        }
        System.out.println(branch);
        System.out.println();
        //printStaged Files
        printTitle("Staged Files");
        for (String s : addStage.keySet()) {
            System.out.println(s);
        }
        System.out.println();
        //printRemoved Files
        printTitle("Removed Files");
        for (String s : removeStages.keySet()) {
            System.out.println(s);
        }
        System.out.println();
        //printModifications
        printTitle("Modifications Not Staged For Commit");
        ArrayList<String> ans = getModificationsNotStaged();
        for (String s : ans) {
            System.out.println(s);
        }
        System.out.println();
        //printUntracked
        printTitle("Untracked Files");
        ans = getUntracked();
        for (String s : ans) {
            System.out.println(s);
        }
        System.out.println();
    }

    public static void find(String msg) {
        StringBuffer commits = new StringBuffer();
        File[] dirs = COMMITS_DIR.listFiles();
        if (dirs != null) {
            for (File dir : dirs) {
                List<String> files = plainFilenamesIn(dir);
                if (!files.isEmpty()) {
                    for (String fileName : files) {
                        File f = join(dir, fileName);
                        Commit c = readObject(f, Commit.class);
                        if (c.getMessage().equals(msg)) {
                            commits.append(c.getBlobID() + "\n");
                        }
                    }
                }
            }
        }
        if (commits.isEmpty()) {
            message("Found no commit with that message.");
            System.exit(0);
        }
        System.out.print(commits);
    }


    public static void branch(String branchName) {
        //先检查要创建的branch是不是已存在，不存在则新建txt文件到branches文件夹并写入ID
        if (isExist(branchName)) {
            message("A branch with that name already exists.");
            return;
        }
        Commit head = getHeadCommit();
        String headID = head.getBlobID();
        File newBranch = join(BRANCHES_DIR, branchName + ".txt");
        try {
            newBranch.createNewFile();
            writeContents(newBranch, headID);
        } catch (IOException e) {
            System.out.println(e.toString());
            System.exit(0);
        }
    }

    public static void rmBranch(String branchName) {
        //检查是否存在该分支，不存在则打印错误信息
        if (!isExist(branchName)) {
            message("A branch with that name does not exist.");
            return;
        }
        //检查删除分支是否为当前分支，是则打印错误信息
        String curBranch = getCurBranch();
        if (curBranch.equals(branchName)) {
            //字符串比较要用.equals  我将牢记一辈子
            message("Cannot remove the current branch.");
            return;
        }
        //找到分支文件开始删除
        File f = join(BRANCHES_DIR, branchName + ".txt");
        f.delete();
    }

    public static void reset(String commitID) {
        String dirName = commitID.substring(0, 6);
        String fileName = commitID.substring(6);
        File dir = join(COMMITS_DIR, dirName);
        if (!dir.exists()) {
            message("No commit with that id exists.");
            return;
        }
        File f = join(dir, fileName + ".txt");
        if (!f.exists()) {
            message("No commit with that id exists.");
            return;
        }
        checkoutWithCommitID(commitID);
        String curBranch = getCurBranch();
        File curBranchF = join(BRANCHES_DIR, curBranch + ".txt");
        writeContents(curBranchF, commitID);
        addStage.clear();
        removeStages.clear();
    }

    private static boolean isDiffrent(HashMap<String, String> split, HashMap<String, String> c,
                                   String fileName) {
        return !split.get(fileName).equals(c.get(fileName));
    }
    private static boolean mergeCheck(String branchName) {
        //先检查各类失败情况
        //1.暂存区未清空
        if (!addStage.isEmpty() || !removeStages.isEmpty()) {
            message("You have uncommitted changes.");
            return false;
        }
        //2.所给branch不存在
        if (!isExist(branchName)) {
            message("A branch with that name does not exist.");
            return false;
        }
        //3.合并自己
        if (branchName.equals(getCurBranch())) {
            message("Cannot merge a branch with itself.");
            return false;
        }
        //4.有未追踪文件
        if (!getUntracked().isEmpty()) {
            message("There is an untracked file in the way; "
                    + "delete it, or add and commit it first.");
            System.exit(0);
        }
        return true;
    }
    public static void merge(String branchName) {
        boolean isConflict = false;
        if (!mergeCheck(branchName)) {
            return;
        }
        //第一步，先找splitPoint
        Commit head = getHeadCommit();
        Commit goal = getBranchCommit(branchName);
        Commit split = findSplitPoint(head, goal);

        //如果split point和other分支的commit相同，意味着otherBranch与HEAD在一个分支上并且滞后于HEAD，什么都不做
        if (split.getBlobID().equals(goal.getBlobID())) {
            message("Given branch is an ancestor of the current branch.");
            return;
        }
        //如果split point和HEAD分支的Commit相同，意味着otherBranch与HEAD在一个分支上并且超前于HEAD
        if (split.getBlobID().equals(head.getBlobID())) {
            //感觉这种情况不会发生，后面调试的时候再写
            checkoutBranch(branchName);
            message("Current branch fast-forwarded.");
            return;
        }
        HashMap<String, String> headFile = head.getFiles();
        HashMap<String, String> goalFile = goal.getFiles();
        HashMap<String, String> splitFile = split.getFiles();
        HashMap<String, String> allFiles = new HashMap<>();
        allFiles.putAll(headFile);
        allFiles.putAll(goalFile);
        allFiles.putAll(splitFile);
        isConflict = mergeAction(allFiles, splitFile, goalFile, headFile, false);
        String mergeMsg = "Merged " + branchName + " into " + getCurBranch() + ".";
        ArrayList<Commit> parents = new ArrayList<>();
        parents.add(head);
        parents.add(goal);
        commitHelper(mergeMsg, parents);
        if (isConflict) {
            message("Encountered a merge conflict.");
        }
    }
    private  static boolean mergeAction(HashMap<String, String> allFiles,
                                        HashMap<String, String> splitFile,
                                        HashMap<String, String> goalFile,
                                        HashMap<String, String> headFile,
                                        boolean isConflict) {
        for (Map.Entry<String, String> entry : allFiles.entrySet()) {
            String fileName = entry.getKey();
            //情况1、存在于split中，在goal中修改，head中未修改->goal
            if (splitFile.containsKey(fileName) && goalFile.containsKey(fileName)
                    && headFile.containsKey(fileName) && isDiffrent(splitFile, goalFile, fileName)
                    && !isDiffrent(splitFile, headFile, fileName)) {
                changeCWDContents(fileName, goalFile.get(fileName));
                add(fileName);
            } else if (splitFile.containsKey(fileName)
                    && !goalFile.containsKey(fileName)
                    && headFile.containsKey(fileName)
                    && !isDiffrent(splitFile, headFile, fileName)) {
                //情况2、存在于split和head中，且head中未修改->删除
                restrictedDelete(fileName);
                removeStages.put(fileName, headFile.get(fileName));
            } else if (!splitFile.containsKey(fileName) && goalFile.containsKey(fileName)
                    && !headFile.containsKey(fileName)) {
                //情况6、只存在于goal中->goal
                changeCWDContents(fileName, goalFile.get(fileName));
                add(fileName);
            } else if (splitFile.containsKey(fileName) && goalFile.containsKey(fileName)
                    && headFile.containsKey(fileName)
                    && headFile.get(fileName).equals(goalFile.get(fileName))) {
                //情况7、三个commit都存在，在head和goal中以同样方式修改->修改为goal/head
                // 情况7.1在head和goal中修改为相同内容->修改文件内容为head和goal都可以
                changeCWDContents(fileName, splitFile.get(fileName));
            } else if (splitFile.containsKey(fileName) && !goalFile.containsKey(fileName)
                    && !headFile.containsKey(fileName)) {
                //情况7.2在head和goal中都删除了->删除
                restrictedDelete(fileName);
                removeStages.put(fileName, splitFile.get(fileName));
            } else if (splitFile.containsKey(fileName) && headFile.containsKey(fileName)
                    //情况8、head和goal都做修改，但修改内容不同
                    //情况8.1、三个commit都存在，head和goal修改内容不同
                    && goalFile.containsKey(fileName)
                    && isDiffrent(headFile, goalFile, fileName)
                    && isDiffrent(headFile, splitFile, fileName)
                    && isDiffrent(goalFile, splitFile, fileName)) {
                isConflict = true;
                String headID = headFile.get(fileName);
                String headContents = readContentsAsString(getBlobFile(headID));
                String goalID = goalFile.get(fileName);
                String goalContents = readContentsAsString(getBlobFile(goalID));
                String conflictMsg = "<<<<<<< HEAD\n" + headContents
                        + "=======\n" + goalContents + ">>>>>>>\n";
                File f = join(CWD, fileName);
                writeContents(f, conflictMsg);
                add(fileName);
            } else if (splitFile.containsKey(fileName) && !headFile.containsKey(fileName)
                    //情况8.2、head中删除了，goal中作修改
                    && goalFile.containsKey(fileName)
                    && isDiffrent(splitFile, goalFile, fileName)) {
                isConflict = true;
                String headContents = "";
                String goalID = goalFile.get(fileName);
                String goalContents = readContentsAsString(getBlobFile(goalID));
                String conflictMsg = "<<<<<<< HEAD\n" + headContents
                        + "=======\n" + goalContents + ">>>>>>>\n";
                File f = join(CWD, fileName);
                writeContents(f, conflictMsg);
                add(fileName);
            } else if (splitFile.containsKey(fileName) && headFile.containsKey(fileName)
                    //情况8.3、goal中删除了，head中作修改
                    && !goalFile.containsKey(fileName)
                    && isDiffrent(splitFile, headFile, fileName)) {
                isConflict = true;
                String headID = headFile.get(fileName);
                String headContents = readContentsAsString(getBlobFile(headID));
                String goalContents = "";
                String conflictMsg = "<<<<<<< HEAD\n" + headContents
                        + "=======\n" + goalContents + ">>>>>>>\n";
                File f = join(CWD, fileName);
                writeContents(f, conflictMsg);
                add(fileName);
            }
        }
        return isConflict;
    }

    public static void addRemote(String remoteName, String remoteDir) {
        File f = join(REMOTEDIR, remoteName + ".txt");
        if (f.exists()) {
            message("A remote with that name already exists.");
            return;
        }
        try {
            f.createNewFile();
            writeContents(f, remoteDir);
        } catch (IOException e) {
            System.out.println(e.toString());
        }
    }

    public static void removeRemote(String remoteName) {
        File f = join(REMOTEDIR, remoteName + ".txt");
        if (!f.exists()) {
            message("A remote with that name does not exist.");
            return;
        }
        f.delete();
    }

    //java gitlet.Main push [remote name] [remote branch name]
    public static void push(String remoteName, String remoteBranch) {
        File remoteDir = getRemoteDir(remoteName);
        File remoteCommitDir = getRemoteCommitDir(remoteDir);
        if (!remoteDir.exists()) {
            message("Remote directory not found.");
            return;
        }
        Commit remoteC = getRemoteBranchCommit(remoteDir, remoteBranch);
        Commit localC = getHeadCommit();
        String headToWrite = localC.getBlobID();  //提前存储好头节点，待会更新到远程仓库的分支中
        Commit split = findSplitPoint(remoteC, localC);
        if (!split.getBlobID().equals(remoteC.getBlobID())) {
            message("Please pull down remote changes before pushing.");
            return;
        }
        //将split到localHead之间的commit都复制到远程
        while (!localC.getBlobID().equals(split.getBlobID())) {
            String dirName = localC.getBlobID().substring(0, 6);
            String fileName = localC.getBlobID().substring(6);
            File remoteF = join(remoteCommitDir, dirName);
            if (!remoteF.exists()) {
                remoteF.mkdir();
            }
            File localCommitF = getCommitF(COMMITS_DIR, localC.getBlobID());
            copyFileTo(localCommitF, fileName + ".txt", remoteF);
            localC = localC.getParent().get(0);
        }
        //把远程仓库的分支头节点，改为push进去的最新文件
        File remoteBranches = getRemoteBranchDir(remoteDir);
        File f = join(remoteBranches, remoteBranch + ".txt");
        writeContents(f, headToWrite);
    }

    public static void fetch(String remoteName, String remoteBranch) {
        File remoteDir = getRemoteDir(remoteName);
        if (!remoteDir.exists()) {
            message("Remote directory not found.");
            return;
        }
        File remoteBranchDir = getRemoteBranchDir(remoteDir);
        List<String> branches = plainFilenamesIn(remoteBranchDir);
        if (!branches.contains(remoteBranch + ".txt")) {
            message("That remote does not have that branch.");
            return;
        }
        File remoteBlobs = getRemoteBlobDir(remoteDir);
        Commit remoteCommit = getRemoteBranchCommit(remoteDir, remoteBranch);
        createRemoteBranch(remoteName, remoteBranch, remoteCommit);
        Set<String> localHasCommit = new HashSet<>();
        if (COMMITS_DIR.listFiles() != null) {
            for (File f : COMMITS_DIR.listFiles()) {
                localHasCommit.add(f.getName());
            }
        }
        Set<String> visited = new HashSet<>();
        copyCommit(remoteCommit, visited, localHasCommit, remoteBlobs);
    }

    public static void pull(String remoteName, String remoteBranch) {
        fetch(remoteName, remoteBranch);
        String remoteBranchName = remoteName + "/" + remoteBranch;
        merge(remoteBranchName);
    }


    private static void copyCommit(Commit c,
                                   Set<String> visited, Set<String> localHasCommit,
                                   File remoteBlobDir) {
        if (visited.contains(c.getBlobID())) {
            return;
        }
        String commitID = c.getBlobID();
        //包含这个ID的文件夹 就添加到visited
        if (localHasCommit.contains(commitID.substring(0, 6))) {
            visited.add(c.getBlobID());
            return;
        }
        createNewCommitInLocal(c);
        HashMap<String, String> commitFiles = c.getFiles();
        for (Map.Entry<String, String> entry : commitFiles.entrySet()) {
            String fileID = entry.getValue();
            File remoteF = join(remoteBlobDir, fileID + ".txt");
            copyFileTo(remoteF, fileID + ".txt", BLOBS_DIR);
        }
        for (Commit parent : c.getParent()) {
            if (parent != null) {
                copyCommit(parent, visited, localHasCommit, remoteBlobDir);
            }
        }
    }
    private static void createRemoteBranch(String remoteName, String remoteBranch, Commit c) {
        String branchName = remoteName + "/" + remoteBranch;
        File dir = join(BRANCHES_DIR, remoteName);
        dir.mkdir();
        File f = join(dir, remoteBranch + ".txt");
        try {
            f.createNewFile();
            writeContents(f, c.getBlobID());
        } catch (IOException e) {
            System.out.println(e.toString());
            System.exit(0);
        }
    }
    private static void createNewCommitInLocal(Commit c) {
        String commitID = c.getBlobID();
        String dirName = commitID.substring(0, 6);
        String fileName = commitID.substring(6);
        File newDir = join(COMMITS_DIR, dirName);
        File newNodeF = join(newDir, fileName + ".txt");
        try {
            newDir.mkdir();
            newNodeF.createNewFile();
            writeContents(newNodeF, serialize(c));
        } catch (IOException e) {
            System.out.println(e.toString());
            System.exit(0);
        }
    }
    private static File getCommitF(File commitsDir, String commitID) {
        String dirName = commitID.substring(0, 6);
        String fileName = commitID.substring(6);
        File dirF = join(commitsDir, dirName);
        return join(dirF, fileName + ".txt");
    }
    private static Commit getRemoteBranchCommit(File pathToRemote, String branchName) {
        File branchDir = join(pathToRemote, "Branches");
        File branchF = join(branchDir, branchName + ".txt");
        String commitID = readContentsAsString(branchF);
        return getRemoteCommit(pathToRemote, commitID);
    }
    private static Commit getRemoteCommit(File pathToRemote, String commitID) {
        String dir = commitID.substring(0, 6);
        String fileName = commitID.substring(6);
        File objectDir = join(pathToRemote, "Objects");
        File commitDir = join(objectDir, "Commits");
        File dirF = join(commitDir, dir);
        File file = join(dirF, fileName + ".txt");
        return readObject(file, Commit.class);
    }
    private static File getRemoteDir(String remoteName) {
        File f = join(REMOTEDIR, remoteName + ".txt");
        String pathToRemote = readContentsAsString(f);
        return Paths.get(pathToRemote).toFile();
    }
    private static File getRemoteCommitDir(File remoteDir) {
        File objectDir = join(remoteDir, "Objects");
        return join(objectDir, "Commits");
    }
    private static File getRemoteBlobDir(File remoteDir) {
        File f = join(remoteDir, "Objects");
        return join(f, "Blobs");
    }
    private static File getRemoteBranchDir(File remoteDir) {
        return join(remoteDir, "Branches");
    }
}
