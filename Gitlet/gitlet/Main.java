package gitlet;



/** Driver class for Gitlet, a subset of the Git version-control system.
 *
 */
public class Main {

    /** Usage: java gitlet.Main ARGS, where ARGS contains
     *  <COMMAND> <OPERAND1> <OPERAND2> ... 
     */
    public static void main(String[] args) {
        boolean isInitialed = false;
        if (args.length == 0) {
            Utils.message("Please enter a command.");
            System.exit(0);
        }
        //检查是否已经初始化
        if (Repository.isInitialed()) {
            isInitialed = true;
        }
        String firstArg = args[0];
        switch(firstArg) {
            //java gitlet.Main init
            case "init":
                Repository.init();
                break;
            //java gitlet.Main add [file name]
            case "add":
                if (!isInitialed) {
                    Utils.message("Not in an initialized Gitlet directory.");
                    System.exit(0);
                }
                if (args.length != 2) {
                    Utils.message("Incorrect operands.");
                    System.exit(0);
                }
                Repository.add(args[1]);
                break;
            //java gitlet.Main commit [message]
            case "commit":
                if (!isInitialed) {
                    Utils.message("Not in an initialized Gitlet directory.");
                    System.exit(0);
                }
                if (args.length != 2) {
                    Utils.message("Incorrect operands.");
                    System.exit(0);
                }
                Repository.commit(args[1]);
                break;
            case "checkout":
                if (!isInitialed) {
                    Utils.message("Not in an initialized Gitlet directory.");
                    System.exit(0);
                }
                //java gitlet.Main checkout [branch name]
                if (args.length == 2) {
                    Repository.checkoutBranch(args[1]);
                }
                //java gitlet.Main checkout -- [file name]
                else if (args.length == 3) {
                    if (!args[1].equals("--")) {
                        Utils.message("Incorrect operands.");
                        System.exit(0);
                    }
                    Repository.checkoutFileName(args[2]);
                }
                //java gitlet.Main checkout [commit id] -- [file name]
                else if (args.length == 4) {
                    if (!args[2].equals("--")) {
                        Utils.message("Incorrect operands.");
                        System.exit(0);
                    }
                    Repository.checkoutCommit(args[1], args[3]);
                }
                else {
                    Utils.message("Incorrect operands.");
                    System.exit(0);
                }
                break;
            //java gitlet.Main log
            case "log":
                if (!isInitialed) {
                    Utils.message("Not in an initialized Gitlet directory.");
                    System.exit(0);
                }
                if (args.length != 1) {
                    Utils.message("Incorrect operands.");
                    System.exit(0);
                }
                Repository.log();
                break;
            //java gitlet.Main global-log
            case "global-log":
                if (!isInitialed) {
                    Utils.message("Not in an initialized Gitlet directory.");
                    System.exit(0);
                }
                if (args.length != 1) {
                    Utils.message("Incorrect operands.");
                    System.exit(0);
                }
                Repository.globalLog();
                break;
            //java gitlet.Main rm [file name]
            case "rm":
                if (!isInitialed) {
                    Utils.message("Not in an initialized Gitlet directory.");
                    System.exit(0);
                }
                if (args.length != 2) {
                    Utils.message("Incorrect operands.");
                    System.exit(0);
                }
                Repository.rm(args[1]);
                break;
            //java gitlet.Main status
            case "status":
                if (!isInitialed) {
                    Utils.message("Not in an initialized Gitlet directory.");
                    System.exit(0);
                }
                if (args.length != 1) {
                    Utils.message("Incorrect operands.");
                    System.exit(0);
                }
                Repository.status();
                break;
            //java gitlet.Main find [commit message]
            case "find":
                if (!isInitialed) {
                    Utils.message("Not in an initialized Gitlet directory.");
                    System.exit(0);
                }
                if (args.length != 2) {
                    Utils.message("Incorrect operands.");
                    System.exit(0);
                }
                Repository.find(args[1]);
                break;
            //java gitlet.Main branch [branch name]
            case "branch":
                if (!isInitialed) {
                    Utils.message("Not in an initialized Gitlet directory.");
                    System.exit(0);
                }
                if (args.length != 2) {
                    Utils.message("Incorrect operands.");
                    System.exit(0);
                }
                Repository.branch(args[1]);
                break;
            //java gitlet.Main rm-branch [branch name]
            case "rm-branch":
                if (!isInitialed) {
                    Utils.message("Not in an initialized Gitlet directory.");
                    System.exit(0);
                }
                if (args.length != 2) {
                    Utils.message("Incorrect operands.");
                    System.exit(0);
                }
                Repository.rmBranch(args[1]);
                break;
            //java gitlet.Main reset [commit id]
            case "reset":
                if (!isInitialed) {
                    Utils.message("Not in an initialized Gitlet directory.");
                    System.exit(0);
                }
                if (args.length != 2) {
                    Utils.message("Incorrect operands.");
                    System.exit(0);
                }
                Repository.reset(args[1]);
                break;
            //java gitlet.Main merge [branch name]
            case "merge":
                if (!isInitialed) {
                    Utils.message("Not in an initialized Gitlet directory.");
                    System.exit(0);
                }
                if (args.length != 2) {
                    Utils.message("Incorrect operands.");
                    System.exit(0);
                }
                Repository.merge(args[1]);
                break;
            //java gitlet.Main add-remote [remote name] [name of remote directory]/.gitlet
            case "add-remote":
                if (args.length != 3) {
                    Utils.message("Incorrect operands.");
                    System.exit(0);
                }
                Repository.addRemote(args[1], args[2]);
                break;
            //java gitlet.Main rm-remote [remote name]
            case "rm-remote":
                if (args.length != 2) {
                    Utils.message("Incorrect operands.");
                    System.exit(0);
                }
                Repository.removeRemote(args[1]);
                break;
            //java gitlet.Main push [remote name] [remote branch name]
            case "push":
                if (args.length != 3) {
                    Utils.message("Incorrect operands.");
                    System.exit(0);
                }
                Repository.push(args[1], args[2]);
                break;
            //java gitlet.Main fetch [remote name] [remote branch name]
            case "fetch":
                if (args.length != 3) {
                    Utils.message("Incorrect operands.");
                    System.exit(0);
                }
                Repository.fetch(args[1], args[2]);
                break;
            //java gitlet.Main pull [remote name] [remote branch name]
            case "pull":
                if (args.length != 3) {
                    Utils.message("Incorrect operands.");
                    System.exit(0);
                }
                Repository.pull(args[1], args[2]);
                break;
            default:
                Utils.message("No command with that name exists.");
                System.exit(0);
        }
        Repository.updateIndex();
    }
}
