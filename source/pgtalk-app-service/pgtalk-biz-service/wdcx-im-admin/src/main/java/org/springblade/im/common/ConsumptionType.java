package org.springblade.im.common;

public enum ConsumptionType {

    GIFT(0, "礼物"), ROOM_PAY(1, "房间付费");

    private final int value;

    private final String desc;

    public int getValue() {
        return value;
    }

    public String getDesc() {
        return desc;
    }

    ConsumptionType(int value, String desc) {
        this.value = value;
        this.desc = desc;
    }
}
