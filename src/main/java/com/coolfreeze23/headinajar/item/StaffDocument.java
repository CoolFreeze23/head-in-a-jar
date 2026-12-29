package com.coolfreeze23.headinajar.item;

import com.coolfreeze23.headinajar.staff.StaffFile;
import net.minecraft.nbt.CompoundTag;

/** The identity shown on a condolence card, retirement certificate or separation notice. */
final class StaffDocument {
    private StaffDocument() {}

    static void writeIdentity(CompoundTag tag, StaffFile file) {
        tag.putInt("Number", file.number);
        tag.putString("Species", file.species);
        if (file.customName != null) tag.putString("CustomName", file.customName);
        else tag.putInt("NameIndex", file.nameIndex);
    }

    /** Restore only the fields used to format the name, species and staff number. */
    static StaffFile readIdentity(CompoundTag tag) {
        StaffFile file = new StaffFile();
        file.number = tag.getInt("Number");
        file.species = tag.getString("Species");
        file.customName = tag.contains("CustomName") ? tag.getString("CustomName") : null;
        file.nameIndex = tag.contains("NameIndex") ? tag.getInt("NameIndex") : 0;
        return file;
    }
}
