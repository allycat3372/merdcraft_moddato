package io.github.allycat3372.esalazioni.oggetti;

import io.github.allycat3372.esalazioni.Esalazioni;
import io.github.allycat3372.esalazioni.Registri;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;

/** Annulla il soffocamento da gas; si consuma solo mentre protegge. */
public class MascheraStoffa extends ArmorItem {
    /** Un punto di durata ogni 5 secondi dentro il gas. */
    public static final int TICK_PER_PUNTO = 100;
    private static final int DURATA = 120; // 10 minuti di gas

    public MascheraStoffa() {
        super(Stoffa.STOFFA, Type.HELMET, new Item.Properties());
    }

    public static boolean indossata(LivingEntity creatura) {
        return creatura.getItemBySlot(EquipmentSlot.HEAD).is(Registri.MASCHERA_STOFFA.get());
    }

    public static void consuma(LivingEntity creatura) {
        if (indossata(creatura)) {
            creatura.getItemBySlot(EquipmentSlot.HEAD)
                    .hurtAndBreak(1, creatura, c -> c.broadcastBreakEvent(EquipmentSlot.HEAD));
        }
    }

    @Override
    public void appendHoverText(ItemStack pila, Level level, List<Component> righe, TooltipFlag modo) {
        righe.add(Component.translatable("item.esalazioni.maschera_stoffa.aiuto").withStyle(ChatFormatting.GRAY));
    }

    private enum Stoffa implements ArmorMaterial {
        STOFFA;

        @Override
        public int getDurabilityForType(Type tipo) {
            return DURATA;
        }

        @Override
        public int getDefenseForType(Type tipo) {
            return 0;
        }

        @Override
        public int getEnchantmentValue() {
            return 10;
        }

        @Override
        public SoundEvent getEquipSound() {
            return SoundEvents.ARMOR_EQUIP_LEATHER;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return Ingredient.of(ItemTags.WOOL);
        }

        @Override
        public String getName() {
            return Esalazioni.MODID + ":stoffa";
        }

        @Override
        public float getToughness() {
            return 0;
        }

        @Override
        public float getKnockbackResistance() {
            return 0;
        }
    }
}
