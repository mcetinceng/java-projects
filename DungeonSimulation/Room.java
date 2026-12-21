/**
 * It is the base class for room in dungeon.
 * It keeps the coordinates of the room.
 * Also, it applies the effects and undo them.
 */
public abstract class Room {
    private final int row;
    private final int column;
    private boolean isVisited;
    public Room(int row, int column){
        this.row = row;
        this.column = column;
        isVisited = false;
    }

    public int getRow(){
        return row;
    }
    public int getColumn(){
        return column;
    }
    public void setIsVisited(boolean isVisited){
        this.isVisited = isVisited;
    }
    public boolean getIsVisited(){
        return isVisited;
    }

    /**
     * When player enters the room, it applies the effect of that specific room.
     * @param player The player object that will be affected by the effect.
     */
    public abstract void applyEffect(Player player);

    /**
     * During the backtracking process, when exiting the room, it reverses all the changes that the applyEffect method made to the player.
     * @param player The player object whose status will be restored to its before condition.
     */
    public abstract void undoEffect(Player player);
}
class HealingRoom extends Room{
    private int oldHealthPoint;
    public HealingRoom(int row, int column){
        super(row, column);
    }

    @Override
    public void applyEffect(Player player) {
        oldHealthPoint = player.getHealthPoint();
        player.setHealthPoint(player.getHealthPoint() + 15);
    }

    @Override
    public void undoEffect(Player player) {
        player.setHealthPoint(oldHealthPoint);
    }
}
class TrapRoom extends Room{
    private int oldHealthPoint;
    private int oldShieldValue;

    public TrapRoom(int row, int column){
        super(row,column);
    }

    @Override
    public void applyEffect(Player player) {
        oldHealthPoint = player.getHealthPoint();
        oldShieldValue = player.getShieldValue();
        if (player.getShieldValue() != 0) {
            player.setHealthPoint(player.getHealthPoint() + player.getShieldValue() - 20);
        } else {
            player.setHealthPoint(player.getHealthPoint() - 20);
        }
        player.setShieldValue(0);
    }

    @Override
    public void undoEffect(Player player) {
        player.setHealthPoint(oldHealthPoint);
        player.setShieldValue(oldShieldValue);
    }
}
class MonsterRoom extends Room {
    private int oldShieldValue;
    private int oldHealthPoint;

    public MonsterRoom(int row, int column) {
        super(row, column);
    }

    @Override
    public void applyEffect(Player player) {
        oldHealthPoint = player.getHealthPoint();
        oldShieldValue = player.getShieldValue();
        if (player.getShieldValue() != 0) {
            player.setHealthPoint(player.getHealthPoint() + oldShieldValue - 30);
        } else {
            player.setHealthPoint(player.getHealthPoint() - 30);
        }
        player.setShieldValue(0);
    }

    @Override
    public void undoEffect(Player player) {
        player.setHealthPoint(oldHealthPoint);
        player.setShieldValue(oldShieldValue);
    }
}

class KeyRoom extends Room{
    public KeyRoom(int row, int column){
        super(row,column);
    }

    @Override
    public void applyEffect(Player player) {
        player.setKeyStatus(true);
    }

    @Override
    public void undoEffect(Player player) {
        player.setKeyStatus(false);
    }
}
class EmptyRoom extends Room{
    public EmptyRoom(int row, int column){
        super(row,column);
    }

    @Override
    public void applyEffect(Player player) {
    }

    @Override
    public void undoEffect(Player player) {
    }
}
class ArtifactRoom extends Room{
    private int oldHealthPoint;
    private final char artifactType;
    private int oldShieldValue;
    public ArtifactRoom(int row, int column, char artifactType){
        super(row,column);
        this.artifactType = artifactType;
    }
    @Override
    public void applyEffect(Player player) {
        oldHealthPoint = player.getHealthPoint();
        switch (artifactType){
            case 'B' : player.setShieldValue(4);
            break;
            case 'A' : player.setShieldValue(6);
            break;
            case 'L' : player.setHealthPoint(player.getHealthPoint() + 10);
            break;
        }
    }
    @Override
    public void undoEffect(Player player) {
        switch (artifactType) {
            case 'B' :
            case 'A' :
                player.setShieldValue(oldShieldValue);
            break;
            case 'L' : player.setHealthPoint(oldHealthPoint);
            break;
        }
    }
}
class GoalRoom extends Room{
    public GoalRoom(int row, int column){
        super(row,column);
    }

    @Override
    public void applyEffect(Player player) {
    }

    @Override
    public void undoEffect(Player player) {
    }
}