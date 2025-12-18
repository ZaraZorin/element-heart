package net.zz.zzeh.subscriber;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.zz.zzeh.items;
import net.zz.zzeh.zzeh;

@Mod.EventBusSubscriber(modid=zzeh.MODID)
public class FrostHeartSubscriber
{
    private static Map<UUID,Integer> hmap = new HashMap<>();
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event)
    {
        if(event.phase != TickEvent.Phase.END||event.player.level().isClientSide)
        {
            return;
        }
        Player player = event.player;
        ItemStack heart = player.getItemBySlot(EquipmentSlot.CHEST);
        if(heart.getItem()!=items.FROST_HEART.get())
        {
            return;
        }
        if(hmap.getOrDefault(player.getUUID(),0)%4==0)
        {
            Inventory inventory = player.getInventory();
            ItemStack firstSlot = inventory.getItem(0);
            if(firstSlot.is(Items.SNOWBALL))
            {
                if(firstSlot.getCount() < 16)
                {
                    firstSlot.setCount(16);
                }
            }
            else
            {
                if(firstSlot.isEmpty())
                {
                    ItemStack snowballs = new ItemStack(Items.SNOWBALL,16);
                    inventory.setItem(0,snowballs);
                }
            }
            for(int x=-2;x<=2;++x)
            {
                for(int y=-2;y<=2;++y)
                {
                    for(int z=-2;z<=2;++z)
                    {
                        BlockPos targetPos = player.blockPosition().offset(x,y,z);
                        BlockState targetState = player.level().getBlockState(targetPos);
                        Block targetBlock = targetState.getBlock();
                        if(targetBlock==Blocks.WATER)
                        {
                            player.level().setBlockAndUpdate(targetPos,Blocks.FROSTED_ICE.defaultBlockState());
                        }
                        if(targetBlock==Blocks.PACKED_ICE||(targetState.hasProperty(BlockStateProperties.WATERLOGGED)&&targetState.getValue(BlockStateProperties.WATERLOGGED)))
                        {
                            player.level().setBlockAndUpdate(targetPos,Blocks.BLUE_ICE.defaultBlockState());
                        }
                    }
                }
            }
            for(int x=-1;x<=1;++x)
            {
                for(int y=-1;y<=1;++y)
                {
                    for(int z=-1;z<=1;++z)
                    {
                        BlockPos targetPos = player.blockPosition().offset(x,y,z);
                        BlockPos abovePos = targetPos.above();
                        if(player.level().getBlockState(abovePos).isAir())
                        {
                            BlockState baseState = player.level().getBlockState(targetPos);
                            if(baseState.isFaceSturdy(player.level(),targetPos,Direction.UP))
                            {
                                player.level().setBlockAndUpdate(abovePos,Blocks.SNOW.defaultBlockState());
                            }
                        }
                    }
                }
            }
        }
        if(hmap.getOrDefault(player.getUUID(),0)%20==0)
        {
            BlockPos pos = player.blockPosition();
            Holder<Biome> biomeHolder = player.level().getBiome(pos);
            Biome.Precipitation precipitationType = biomeHolder.get().getPrecipitationAt(pos);
            if(precipitationType == Biome.Precipitation.SNOW)
            {
                player.heal(1);
            }
            hmap.put(player.getUUID(),0);
        }
        hmap.put(player.getUUID(),hmap.get(player.getUUID())+1);
    }
    @SubscribeEvent
    public static void onProjectileImpact(ProjectileImpactEvent event)
    {
        if(!(event.getProjectile() instanceof Snowball snowball))
        {
            return;
        }
        if(!(event.getRayTraceResult() instanceof EntityHitResult entityHitResult))
        {
            return;
        }
        Entity target = entityHitResult.getEntity();
        Entity shooter = snowball.getOwner();
        if(target == shooter)
        {
            return;
        }
        if(shooter instanceof Player player&&!snowball.level().isClientSide)
        {
            ItemStack heart = player.getItemBySlot(EquipmentSlot.CHEST);
            if(heart.getItem()==items.FROST_HEART.get())
            {
                DamageSource damageSource = snowball.damageSources().playerAttack(player);
                target.hurt(damageSource,2);
            }
        }
        snowball.discard();
    }
}
