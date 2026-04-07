package com.mcr.common.enums.type;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

import java.util.Objects;

@Getter
public enum RecognitionTypeEnum {
//    NULL(0, ""),
    BUD(1, "Flower Bud"),
    FRUIT(2, "Fruit");
    @EnumValue
    private final Integer uid;
    private final String label;

    RecognitionTypeEnum(int uid, String label) {
        this.uid = uid;
        this.label = label;
    }

    public static String getLabelByUid(Integer uid) {
        if (uid == null)
            return null;
        return Objects.requireNonNull(getByUid(uid, true)).getLabel();
    }

    public static RecognitionTypeEnum getByUid(Integer uid, boolean needException) {
        for (RecognitionTypeEnum type : values()) {
            if (Objects.equals(type.getUid(), uid)) return type;
        }
        if (needException) throw new RuntimeException("Unknown code: " + uid);
        return null;
    }
}
