package loy091.attackindicator.indicator;

public enum IconMaterialMode {
    AUTO,   // icon material matches whatever material weapon is actually in hand
    MANUAL, // icon material is fixed per weapon type, chosen by the player in config
    RANDOM  // icon material is re-rolled each time you switch into that weapon type
}