package gitlet;


import java.io.Serializable;
import java.util.*;

/** Represents a gitlet commit object.
 *
 *  does at a high level.
 *
 *
 */
public class Commit implements Serializable {
    /**
     *
     *
     * List all instance variables of the Commit class here with a useful
     * comment above them describing what that variable represents and how that
     * variable is used. We've provided one example for `message`.
     */

    /** The message of this Commit. */
    private String message;
    private ArrayList<Commit> parent;
    private Date date;
    private HashMap<String, String> files; //使用一个Map来存储commit的文件内容 映射关系
    private String blobID;

    Commit(String mes, Commit parent) {
        this.message = mes;
        this.date = new Date();
        if (parent == null) {
            date = new Date(0);
            files = new HashMap<String, String>();
        } else {
            this.files = new HashMap<>();
            for (Map.Entry<String, String> entry : parent.getFiles().entrySet()) {
                String fileName = entry.getKey();
                String fileID = entry.getValue();
                this.files.put(fileName, fileID);
            }
        }
        this.parent = new ArrayList<>();
        this.parent.add(parent);
        this.blobID = Utils.sha1(mes, date.toString());
    }

    public String getBlobID() {
        return this.blobID;
    }

    public ArrayList<Commit> getParent() {
        return this.parent;
    }

    public HashMap<String, String> getFiles() {
        return files;
    }

    public Date getDate() {
        return this.date;
    }

    public String getMessage() {
        return this.message;
    }

    public void addParent(Commit second) {
        parent.add(second);
    }
}


