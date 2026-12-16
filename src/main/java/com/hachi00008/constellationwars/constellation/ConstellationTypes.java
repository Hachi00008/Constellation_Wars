package com.hachi00008.constellationwars.constellation;

import net.kyori.adventure.text.Component;

public enum ConstellationTypes {
    ARIES(Component.text("アリエス(牡羊座)")),
    TAURUS(Component.text("タウルス(牡牛座)")),
    GEMINI(Component.text("ジェミニ(双子座)")),
    CANCER(Component.text("カンケル(蟹座)")),
    LEO(Component.text("レオ(獅子座)")),
    VIRGO(Component.text("ヴィルゴ(乙女座)")),
    LIBRA(Component.text("リブラ(天秤座)")),
    SCORPIUS(Component.text("スコルピウス(蠍座)")),
    SAGITTARIUS(Component.text("サギッタリウス(射手座)")),
    CAPRICORNUS(Component.text("カプリコルヌス(山羊座)")),
    AQUARIUS(Component.text("アクアリウス(水瓶座)")),
    PISCES(Component.text("ピスケス(魚座)"));


    private final Component label;

    ConstellationTypes(Component label) {
        this.label = label;
    }

    public Component getLabel() {
        return label;
    }
}
