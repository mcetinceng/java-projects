import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Scanner;
public class Main {
    static Room[][] dungeon;
    static Player player;
    static int startRow;
    static int startColumn;
    static int exitRow;
    static int exitColumn;

    static ArrayList<String> bestWay;
    static int highestHP;
    static int shortestWay;

    /**
     * Finds the best path from the starting point to the exit using a recursive backtracking algorithm.
     * It explores all possible valid paths and records the path with the highest remaining health
     * (and shortest steps in case of a tie) into the bestWay list.
     * @param currentRow The current row index of the player in the dungeon.
     * @param currentColumn The current column index of the player in the dungeon.
     * @param currentPath A temporary record of rooms visited while exploring the current path.
     */
    public static void pathFinder(int currentRow, int currentColumn, ArrayList<String> currentPath){
        if(currentRow >= dungeon.length || currentRow < 0 || currentColumn >= dungeon[0].length || currentColumn < 0 || dungeon[currentRow][currentColumn].getIsVisited()){
            return;
        }
        dungeon[currentRow][currentColumn].setIsVisited(true);
        dungeon[currentRow][currentColumn].applyEffect(player);
        currentPath.add("(" + currentRow + "," + currentColumn + "," + player.getHealthPoint() + ")");
        if(player.getHealthPoint() > 0){
            if(player.getKeyStatus() && currentRow == exitRow && currentColumn == exitColumn){
                if(player.getHealthPoint() > highestHP){
                    highestHP = player.getHealthPoint();
                    shortestWay = currentPath.size();
                    bestWay = new ArrayList<>(currentPath);
                } else if (player.getHealthPoint() == highestHP) {
                    if(currentPath.size() < shortestWay){
                        shortestWay = currentPath.size();
                        bestWay = new ArrayList<>(currentPath);
                    }
                }
            }
            else {
                pathFinder(currentRow - 1, currentColumn, currentPath);
                pathFinder(currentRow, currentColumn + 1, currentPath);
                pathFinder(currentRow + 1, currentColumn, currentPath);
                pathFinder(currentRow, currentColumn - 1, currentPath);
            }

        }
        currentPath.remove(currentPath.size() - 1);
        dungeon[currentRow][currentColumn].undoEffect(player);
        dungeon[currentRow][currentColumn].setIsVisited(false);

    }

    public static void main(String[] args) throws FileNotFoundException {
        if (args.length < 2) {
            System.out.println("Usage: java Main <inputFile> <outputFile>");
            return;
        }
        String inputFile = args[0];
        String outputFile = args[1];

        File file = new File(inputFile);
        Scanner scan = new Scanner(file);

        int dungeonRow = scan.nextInt();
        int dungeonCol = scan.nextInt();
        dungeon = new Room[dungeonRow][dungeonCol];
        int maxHealth = scan.nextInt();
        player = new Player(maxHealth);
        startRow = scan.nextInt();
        startColumn = scan.nextInt();
        exitRow = scan.nextInt();
        exitColumn = scan.nextInt();
        scan.nextLine();
        boolean keyRoomExist = false;
        for (int row = 0; row < dungeonRow; row++){
            String myRow = scan.nextLine().replace(" ", "");
            for (int col = 0; col < myRow.length(); col++){
                switch (myRow.substring(col, col +1)) {
                    case "H" : dungeon[row][col] = new HealingRoom(row, col);
                        break;
                    case "T" : dungeon[row][col] = new TrapRoom(row, col);
                        break;
                    case "M" : dungeon[row][col] = new MonsterRoom(row, col);
                        break;
                    case "K" : dungeon[row][col] = new KeyRoom(row, col);
                    keyRoomExist = true;
                        break;
                    case "E" : dungeon[row][col] = new EmptyRoom(row, col);
                        break;
                    case "X" : dungeon[row][col] = new GoalRoom(row, col);
                        break;
                    case "A" : dungeon[row][col] = new ArtifactRoom(row, col, 'A');
                        break;
                    case "L" : dungeon[row][col] = new ArtifactRoom(row, col, 'L');
                        break;
                    case "B" : dungeon[row][col] = new ArtifactRoom(row, col, 'B');
                        break;
                }
            }
        }
        scan.close();

        highestHP = -1;
        shortestWay = dungeonRow * dungeonCol + 1;
        ArrayList<String> myPath = new ArrayList<>();
        pathFinder(startRow, startColumn, myPath);

        try {
            java.io.PrintWriter fileWriter = new java.io.PrintWriter(new java.io.File(args[1]));
            if (highestHP != -1) {
                fileWriter.println("RESULT: SUCCESS");
                fileWriter.println("MAX_HEALTH: " + player.maxHealth);
                fileWriter.println("REMAINING_HEALTH: " + highestHP);
                fileWriter.println("STEPS: " + (shortestWay - 1));
                fileWriter.println("PATH:");
                for(int i = 0; i <= bestWay.size() - 2; i++){
                    fileWriter.print(bestWay.get(i) + " -> ");
                }
                fileWriter.println(bestWay.get(bestWay.size()-1));
            }
            else {
                fileWriter.println("RESULT: FAILURE");
                fileWriter.println("MAX_HEALTH: " + player.maxHealth);
                if (!keyRoomExist){
                    fileWriter.print("REASON: No key found.");
                }
                else {
                    fileWriter.println("REASON: Player died before reaching the exit.");
                }
            }
            fileWriter.close();
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }
    }
}