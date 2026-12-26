package io.github.allycat3372.esalazioni.oggetti;

import io.github.allycat3372.esalazioni.Esalazioni;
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
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;

/** Annulla il soffocamento da gas; si consuma solo mentre protegge. */
public class Maschera extends ArmorItem {
    /** Un punto di durata ogni 5 secondi dentro il gas. */
    public static final int TICK_PER_PUNTO = 100;

    /** Vero se evita anche offuscamento e rallentamento. */
    public final boolean filtraTutto;

    public Maschera(Materiale materiale) {
        super(materiale, Type.HELMET, new Item.Properties());
        this.filtraTutto = materiale == Materiale.FERRO;
    }

    /** La maschera indossata, oppure null. */
    public static Maschera indossata(LivingEntity creatura) {
        return creatura.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof Maschera maschera ? maschera : null;
    }

    public static void consuma(LivingEntity creatura) {
        if (indossata(creatura) != null) {
            creatura.getItemBySlot(EquipmentSlot.HEAD)
                    .hurtAndBreak(1, creatura, c -> c.broadcastBreakEvent(EquipmentSlot.HEAD));
        }
    }

    @Override
    public void appendHoverText(ItemStack pila, Level level, List<Component> righe, TooltipFlag modo) {
        righe.add(Component.translatable(getDescriptionId() + ".aiuto").withStyle(ChatFormatting.GRAY));
    }

    public enum Materiale implements ArmorMaterial {
        /** 10 minuti di gas. */
        STOFFA("stoffa", 120, 0),
        /** 40 minuti di gas. */
        FERRO("ferro", 480, 2);

        private final String nome;
        private final int durata;
        private final int difesa;

        Materiale(String nome, int durata, int difesa) {
            this.nome = nome;
            this.durata = durata;
            this.difesa = difesa;
        }

        @Override
        public int getDurabilityForType(Type tipo) {
            return durata;
        }

        @Override
        public int getDefenseForType(Type tipo) {
            return difesa;
        }

        @Override
        public int getEnchantmentValue() {
            return 10;
        }

        @Override
        public SoundEvent getEquipSound() {
            return this == FERRO ? SoundEvents.ARMOR_EQUIP_IRON : SoundEvents.ARMOR_EQUIP_LEATHER;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return this == FERRO ? Ingredient.of(Items.IRON_INGOT) : Ingredient.of(ItemTags.WOOL);
        }

        @Override
        public String getName() {
            return Esalazioni.MODID + ":" + nome;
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
