package org.springblade.im.user.enums;

/**
 * @author Tyd
 * @date 2020/12/18 14:27
 */
public enum Sex {
    NONE(0,"未设定"),
    MALE(1,"男"),
    FEMALE(2,"女"),
    NEUTRAL(3,"中性");
    Sex (int value,String desc) {
        this.value = value;
        this.desc = desc;
    }
    int value;
    String desc;

    public int getValue() {
        return value;
    }
}
