package com.example.elementalmagic;

import com.example.elementalmagic.magic.Element;

public class UniversalSpellbookItem extends SpellbookItem {
    public UniversalSpellbookItem(Properties props) {
        super(Element.LIGHT, 15, props); // 15 слотов, стихия-заглушка
    }

    @Override
    public float getDamageMultiplier(Element spellElement) {
        return 1.0f; // Нет бонуса
    }
}
