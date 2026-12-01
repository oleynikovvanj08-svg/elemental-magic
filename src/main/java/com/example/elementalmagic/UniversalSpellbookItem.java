package com.example.elementalmagic;

import com.example.elementalmagic.magic.Element;

public class UniversalSpellbookItem extends SpellbookItem {
    public UniversalSpellbookItem(int maxSpells, Properties props) {
        super(Element.LIGHT, maxSpells, props);
    }

    @Override
    public float getDamageMultiplier(Element spellElement) {
        return 1.0f;
    }
}
