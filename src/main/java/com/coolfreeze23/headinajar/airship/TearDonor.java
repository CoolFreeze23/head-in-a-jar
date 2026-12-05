package com.coolfreeze23.headinajar.airship;

import com.coolfreeze23.headinajar.staff.Staff;
import com.coolfreeze23.headinajar.supplier.Lines;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import javax.annotation.Nullable;

/**
 * 0.8.3, Grief to Joy (3.4): who cried a Ghast Tear the company made, as the item data component
 * {@code headinajar:tear_donor}. A Grief Counsellor's dawn tear names the head ("Ghast Tear (Grief Counsellor No.
 * 0042)"); a Weeping Glands tear names the one wearing the gene ("Ghast Tear (Weeping Glands, Steve)"). The tear's name
 * is put on as vanilla's {@code item_name}, so any game shows it; the component splits stacks by donor (and by whether
 * the donor was Disengaged when it cried), which is how the dried ghast crafted from them can tell who gave most.
 * Tears found, bought or dropped by a ghast carry none. Nothing here needs the supplier: the tears are vanilla's.
 *
 * @param kind   {@link #COUNSELLOR} or {@link #GLANDS}
 * @param number the donor's staff number (0: not on file)
 * @param who    the donor's name as each reader sees it (a Counsellor's given name, or a gene wearer's name)
 * @param sad    the donor was Disengaged when it cried (a Counsellor only)
 */
public record TearDonor(String kind, int number, Component who, boolean sad) {
    public static final String COUNSELLOR = "counsellor", GLANDS = "glands";

    public static final Codec<TearDonor> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.STRING.fieldOf("kind").forGetter(TearDonor::kind),
            Codec.INT.optionalFieldOf("number", 0).forGetter(TearDonor::number),
            ComponentSerialization.CODEC.fieldOf("who").forGetter(TearDonor::who),
            Codec.BOOL.optionalFieldOf("sad", false).forGetter(TearDonor::sad)
    ).apply(i, TearDonor::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, TearDonor> STREAM = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, TearDonor::kind,
            ByteBufCodecs.VAR_INT, TearDonor::number,
            ComponentSerialization.STREAM_CODEC, TearDonor::who,
            ByteBufCodecs.BOOL, TearDonor::sad,
            TearDonor::new);

    /** The same donor, whatever its mood that morning (for "who gave most" and "all one donor"). */
    public String id() {
        return kind + ":" + number + ":" + Component.Serializer.toJson(who, net.minecraft.core.RegistryAccess.EMPTY);
    }

    /** The tear's name: "Ghast Tear (Grief Counsellor No. 0042)", "Ghast Tear (Weeping Glands, Steve)". */
    public Component tearName() {
        if (GLANDS.equals(kind)) return Lines.of("item.headinajar.ghast_tear.glands", who);
        return number > 0 ? Lines.of("item.headinajar.ghast_tear.counsellor", Staff.number(number)) : Lines.of("item.headinajar.ghast_tear.counsellor_unfiled");
    }

    /** Who the donor is, for a file and a lore line: "Grief Counsellor No. 0042", "Weeping Glands (Steve)". */
    public Component title() {
        if (GLANDS.equals(kind)) return Lines.of("staff.headinajar.donor.glands", who);
        return number > 0 ? Lines.of("staff.headinajar.donor.counsellor", Staff.number(number)) : Lines.of("staff.headinajar.donor.counsellor_unfiled");
    }

    /** Puts this donor on a tear stack, in place, with its name. Returns the stack. */
    public ItemStack onto(ItemStack tear) {
        if (!tear.is(Items.GHAST_TEAR)) return tear;
        tear.set(Tears.DONOR.get(), this);
        tear.set(DataComponents.ITEM_NAME, tearName());
        return tear;
    }

    /** The donor on a stack, or null (a found, bought or dropped tear). */
    @Nullable
    public static TearDonor of(ItemStack stack) {
        return stack.isEmpty() ? null : stack.get(Tears.DONOR.get());
    }

    public Tag save() {
        return CODEC.encodeStart(NbtOps.INSTANCE, this).result().orElse(new CompoundTag());
    }

    @Nullable
    public static TearDonor load(Tag tag) {
        return tag == null ? null : CODEC.parse(NbtOps.INSTANCE, tag).result().orElse(null);
    }
}
