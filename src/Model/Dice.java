package Model;

import java.util.Random;

public class Dice {
    private final int maxFaces;
    private final Random random = new Random();

    public Dice(int maxFaces){
        this.maxFaces = maxFaces;
    }

    public int getRandomNumber(){
        return random.nextInt(maxFaces)+1;
    }
}
