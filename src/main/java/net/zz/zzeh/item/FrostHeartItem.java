package net.zz.zzeh.item;

import net.minecraft.world.item.ArmorItem;
import net.zz.zzeh.items.ModHeartArmorMaterial;

public class FrostHeartItem extends ArmorItem
{
    public FrostHeartItem(Properties properties)
    {
        super(ModHeartArmorMaterial.FROST_CORE,ArmorItem.Type.CHESTPLATE,properties);
    }
    @Override
    public boolean canBeDepleted()
    {
        return false;
    }
}
