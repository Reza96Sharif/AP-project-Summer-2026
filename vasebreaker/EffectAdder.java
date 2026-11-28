package Ap.Sut.vasebreaker;

public interface EffectAdder {

    void addEffect(float x, float y, String pamPath, String clipName);
    default void addEffect(float x, float y, String pamPath){
        addEffect(x,y,pamPath,"animation");
    }

}