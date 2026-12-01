package com.example.elementalmagic;

import com.example.elementalmagic.magic.Element;

public class UniversalStaffItem extends StaffItem {
    public UniversalStaffItem(int maxSpells, Properties props) {
        super(Element.LIGHT, maxSpells, props);
    }

    @Override
    public float multiplier(Element spellElement) {
        return 1.10f;
    }
}
