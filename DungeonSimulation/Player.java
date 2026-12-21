/**
 * This class represents player in dungeon.
 * It tracks player's HP, shield value and key status.
 */
public class Player {
    private int healthPoint;
    public final int maxHealth;
    private boolean keyStatus;
    private int shieldValue;

    public Player(int maxHealth) {
        this.maxHealth = maxHealth;
        this.healthPoint = maxHealth;
    }
    public void setShieldValue(int shieldValue){
        this.shieldValue = shieldValue;
    }
    public int getShieldValue(){
        return shieldValue;
    }
    public int getHealthPoint(){
        return healthPoint;
    }
    public void setHealthPoint(int healthPoint) {
        if (healthPoint > maxHealth){
            this.healthPoint = maxHealth;
        }
        else {
            this.healthPoint = healthPoint;
        }

    }
    public boolean getKeyStatus(){
        return keyStatus;
    }
    public void setKeyStatus(boolean keyStatus) {
        this.keyStatus = keyStatus;
    }
}
