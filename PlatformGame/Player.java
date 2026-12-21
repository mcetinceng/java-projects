public class Player extends GameObject{
    private final int playerSpeed = 2;
    private final int totalFrames = 11;
    public Player(String path, double w, double h) {
        super(path, w, h);
    }

    @Override
    public void update(){
        animate(totalFrames, playerSpeed);
    }
}