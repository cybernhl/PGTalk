package org.springblade.im.live.enums;

public enum ConsumptionType {

    GIFT(0, "礼物"), ROOM_PAY(1, "房间付费"), RANDOM_GIFT(2, "隨機禮物"), ACTIVITY_GIFT(3, "活動禮物");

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
