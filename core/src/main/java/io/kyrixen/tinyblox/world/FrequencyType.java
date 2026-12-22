package io.kyrixen.tinyblox.world;

// Frequency enum
public enum FrequencyType {

    FLAT(0.003f),
    NORMAL(0.007f),
    MOUNTAINOUS(0.012f),
    EXTREME(0.025f),
    GOOD_LUCK_BRO(0.045f);


    private final float frequency;

    FrequencyType(float frequency) {
        this.frequency = frequency;
    }

    public float getFrequency() { return this.frequency; }


    public static FrequencyType getFromValue(float value) {
        for(FrequencyType type : values()) { if(Math.abs(type.frequency - value) < 0.0001f) return type; }
        return FLAT;
    }

}