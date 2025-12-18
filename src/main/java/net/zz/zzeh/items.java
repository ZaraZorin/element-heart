package net.zz.zzeh;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.zz.zzeh.item.FrostHeartItem;
public class items
{
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS,zzeh.MODID);
    public static final RegistryObject<Item> FROST_CORE = ITEMS.register("frost_core",()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> FROST_HEART = ITEMS.register("frost_heart",()->new FrostHeartItem(new Item.Properties()));
    public enum ModHeartArmorMaterial implements ArmorMaterial
    {
        FROST_CORE("frost_heart");
        private String name;
        private ModHeartArmorMaterial(String name)
        {
            this.name = name;
        }
        @Override
        public int getDurabilityForType(Type type)
        {
            return type==Type.CHESTPLATE?1:0;
        }
        @Override
        public int getDefenseForType(Type type)
        {
            return 0;
        }
        @Override
        public int getEnchantmentValue()
        {
            return 20;
        }
        @Override
        public SoundEvent getEquipSound()
        {
            return SoundEvents.ARMOR_EQUIP_ELYTRA;
        }
        @Override
        public Ingredient getRepairIngredient()
        {
            return Ingredient.of();
        }
        @Override
        public String getName()
        {
            return zzeh.MODID + ":" + this.name;
        }
        @Override
        public float getToughness()
        {
            return 0;
        }
        @Override
        public float getKnockbackResistance()
        {
            return 0;
        }
    }
}
