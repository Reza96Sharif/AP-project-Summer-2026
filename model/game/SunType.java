package Ap.Sut.model.game;

public enum SunType {
    NORMAL(25),
    SPECIAL(100),
    RADIOACTIVE(50);

    private int value;

    SunType(int value) {
        this.value = value;
    }

    public int getValue() { return value; }
}
