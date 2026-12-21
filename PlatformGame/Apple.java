public class Apple extends GameObject{
    private final int appleSpeed = 2;
    private final int totalFrames = 17;
    public Apple(String path, double w, double h) {
        super(path, w, h);
    }

    @Override
    public void update(){
        animate(totalFrames, appleSpeed);
    }
}