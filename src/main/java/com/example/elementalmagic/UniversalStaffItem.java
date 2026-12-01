package com.example.elementalmagic;

import com.example.elementalmagic.magic.Element;

public class UniversalStaffItem extends StaffItem {
    public UniversalStaffItem(Properties props) {
        super(Element.LIGHT, 18, props); // 18 слотов
    }

    @Override
    public float multiplier(Element spellElement) {
        return 1.10f; // +10% всегда
    }
}
