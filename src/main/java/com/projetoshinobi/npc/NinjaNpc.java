package com.projetoshinobi.npc;

import com.projetoshinobi.village.Names;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.OpenDoorGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.npc.Npc;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** Morador da vila. A aparência, o papel e as falas vêm do {@link NpcLook}. */
public class NinjaNpc extends PathfinderMob implements Npc {
    public static final float CHILD_SCALE = 0.65F;
    private static final EntityDataAccessor<Integer> LOOK = SynchedEntityData.defineId(NinjaNpc.class, EntityDataSerializers.INT);

    private int nextLine;

    public NinjaNpc(EntityType<? extends NinjaNpc> type, Level level) {
        super(type, level);
        getNavigation().setCanOpenDoors(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 40).add(Attributes.MOVEMENT_SPEED, 0.3);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new OpenDoorGoal(this, true));
        goalSelector.addGoal(2, new MoveTowardsRestrictionGoal(this, 0.8));
        goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 5));
        goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.7));
        goalSelector.addGoal(5, new RandomLookAroundGoal(this));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(LOOK, NpcLook.CIVILIAN_A.ordinal());
    }

    public NpcLook getLook() {
        return NpcLook.byId(entityData.get(LOOK));
    }

    public void setLook(NpcLook look) {
        entityData.set(LOOK, look.ordinal());
        refreshDimensions();
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
        super.onSyncedDataUpdated(accessor);
        if (LOOK.equals(accessor)) {
            refreshDimensions();
        }
    }

    @Override
    protected EntityDimensions getDefaultDimensions(Pose pose) {
        EntityDimensions base = super.getDefaultDimensions(pose);
        return getLook().isChild() ? base.scale(CHILD_SCALE) : base;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putString("look", getLook().getSerializedName());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        String id = input.getStringOr("look", "");
        for (NpcLook look : NpcLook.values()) {
            if (look.getSerializedName().equals(id)) {
                setLook(look);
            }
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }
        if (!level().isClientSide()) {
            Object[] names = new Object[Names.DIALOGUE_ARGS.length];
            for (int i = 0; i < names.length; i++) {
                names[i] = Component.translatable(Names.DIALOGUE_ARGS[i]);
            }
            NpcLook look = getLook();
            Component line = Component.translatable(look.roleKey() + ".fala" + (nextLine++ % look.lines() + 1), names);
            player.sendSystemMessage(Component.translatable("npc.projetoshinobi.formato", getDisplayName(), line));
            getLookControl().setLookAt(player);
            getNavigation().stop();
            playSound(SoundEvents.VILLAGER_AMBIENT, 0.6F, look.isChild() ? 1.6F : 1.0F);
        }
        return InteractionResult.SUCCESS;
    }

    /** Moradores não morrem: a vila é o lugar seguro do jogador. Só /kill e o vazio removem. */
    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        return source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && super.hurtServer(level, source, damage);
    }

    @Override
    public boolean removeWhenFarAway(double distanceSqr) {
        return false;
    }
}
