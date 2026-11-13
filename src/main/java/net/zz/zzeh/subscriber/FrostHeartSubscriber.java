package net.zz.zzeh.subscriber;

import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.UUID;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.TickEvent.ServerTickEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.zz.zzeh.KeyHoldStatus;
import net.zz.zzeh.items;
import net.zz.zzeh.zzeh;

@Mod.EventBusSubscriber(modid=zzeh.MODID)
public class FrostHeartSubscriber
{
    private static int r=10;
    private static final Direction[] DIRECTIONS = Direction.values();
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
        Inventory inventory = player.getInventory();
        ItemStack slot = inventory.getItem(0);
        if(slot.is(Items.SNOWBALL))
        {
            if(slot.getCount() < 16)
            {
                slot.setCount(16);
            }
        }
        else if(slot.isEmpty())
        {
            ItemStack snowballs = new ItemStack(Items.SNOWBALL,16);
            inventory.setItem(0,snowballs);
        }
        for(int i=1;i<36;++i)
        {
            slot = inventory.getItem(i);
            if(slot.is(Items.SNOWBALL))
            {
                inventory.removeItem(slot);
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
        player.setTicksFrozen(0);
        if(hmap.getOrDefault(player.getUUID(),0)%20==0)
        {
            BlockPos pos = player.blockPosition();
            Holder<Biome> biomeHolder = player.level().getBiome(pos);
            Biome.Precipitation precipitationType = biomeHolder.get().getPrecipitationAt(pos);
            if(precipitationType == Biome.Precipitation.SNOW)
            {
                player.heal(1);
            }
            if(player.isInPowderSnow)
            {
                player.heal(2);
            }
            if(player.isOnFire())
            {
                player.hurt(player.damageSources().inFire(),1);
            }
            if(player.level().dimension() == Level.NETHER)
            {
                player.setSecondsOnFire(1);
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
        Entity shooter = snowball.getOwner();
        if(!(shooter instanceof Player player))
        {
            return;
        }
        ItemStack heart = player.getItemBySlot(EquipmentSlot.CHEST);
        if(heart.getItem()!=items.FROST_HEART.get())
        {
            return;
        }
        if(event.getRayTraceResult() instanceof EntityHitResult result)
        {
            Entity target = result.getEntity();
            if(target == shooter)
            {
                return;
            }
            if(!snowball.level().isClientSide)
            {
                DamageSource damageSource = snowball.damageSources().playerAttack(player);
                target.hurt(damageSource,2);
            }
        }
        else if(event.getRayTraceResult() instanceof BlockHitResult result&&!snowball.level().isClientSide)
        {
            BlockPos pos=result.getBlockPos();
            if(player.level().getBlockState(pos).getBlock()==Blocks.BLUE_ICE)
            {
                player.level().explode(player,pos.getX(),pos.getY(),pos.getZ(),8,false,Level.ExplosionInteraction.BLOCK);
            }
            else if(player.level().getBlockState(pos).getBlock()==Blocks.PACKED_ICE)
            {
                player.level().explode(player,pos.getX(),pos.getY(),pos.getZ(),5,false,Level.ExplosionInteraction.BLOCK);
            }
            else if(player.level().getBlockState(pos).getBlock()==Blocks.ICE)
            {
                player.level().explode(player,pos.getX(),pos.getY(),pos.getZ(),4,false,Level.ExplosionInteraction.BLOCK);
            }
            else if(player.level().getBlockState(pos).getBlock()==Blocks.FROSTED_ICE)
            {
                player.level().explode(player,pos.getX(),pos.getY(),pos.getZ(),3,false,Level.ExplosionInteraction.BLOCK);
            }
            else if(player.level().getBlockState(pos).getBlock()==Blocks.SNOW_BLOCK)
            {
                player.level().explode(player,pos.getX(),pos.getY(),pos.getZ(),2,false,Level.ExplosionInteraction.BLOCK);
            }
        }
        snowball.discard();
    }
    @SubscribeEvent 
    public static void onServerTick(ServerTickEvent event)
    {
        UUID l[]=new UUID[KeyHoldStatus.ch.size()];
        int i=0;
        for(UUID uuid:KeyHoldStatus.ch)
        {
            ServerPlayer player=event.getServer().getPlayerList().getPlayer(uuid);
            if(player==null)
            {
                l[i]=uuid;
                i++;
                continue;
            }
            if(player.getFoodData().getFoodLevel()==0)
            {
                continue;
            }
            BlockPos pos=player.blockPosition(),canpos,relpos,candidate;
            BlockPos center=pos;
            PriorityQueue<BlockPos> best = new PriorityQueue<>(8, (a, b) -> {
                double da = a.distSqr(center);
                double db = b.distSqr(center);
                return Double.compare(db, da);
            });
            BlockState rel;
            int X=pos.getX(),Y=pos.getY(),Z=pos.getZ();
            boolean ok;
            for(int x=X-r;x<=X+r;++x)
            {
                for(int y=Y-r;y<=Y+r;++y)
                {
                    for(int z=Z-r;z<=Z+r;++z)
                    {
                        canpos = new BlockPos(x,y,z);
                        if(shouldAvoidBlock(player.level(),canpos))
                        {
                            continue;
                        }
                        ok=false;
                        for(Direction dir:DIRECTIONS)
                        {
                            relpos = canpos.relative(dir);
                            rel = player.level().getBlockState(relpos);
                            if(rel.isAir()||rel.canBeReplaced()||false)         //#########freezed water block
                            {
                                ok=true;
                            }
                        }
                        if (ok)
                        {
                            candidate = canpos.immutable();
                            if (best.size() < 8)
                            {
                                best.offer(candidate);
                            }
                            else if (best.comparator().compare(candidate, best.peek()) > 0)
                            {
                                best.poll();
                                best.offer(candidate);
                            }
                        }
                    }
                }
            }
            for (BlockPos p : best)
            {
                player.level().destroyBlock(p, true);
                player.level().setBlockAndUpdate(p,Blocks.BLUE_ICE.defaultBlockState());
                player.causeFoodExhaustion(0.1f);
            }
        }
        for(i=i-1;i>=0;--i)
        {
            KeyHoldStatus.ch.remove(l[i]);
        }
    }
    private static boolean shouldAvoidBlock(LevelReader level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.is(Blocks.WATER))
        {
            return false;
        }
        if (state.isAir()||state.canBeReplaced()||state.is(Blocks.BLUE_ICE)) {//REPLACEMENT
            return true;
        }
        float hardness = state.getDestroySpeed(level, pos);
        if (hardness < 0 || hardness >= 4.0F) {
            return true;
        }
        float blastResistance = state.getExplosionResistance(level, pos, null);
        if (blastResistance >= 10.0F) {
            return true;
        }

        return false;
    }
}
