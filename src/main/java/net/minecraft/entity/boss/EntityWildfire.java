package net.minecraft.entity.boss;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.*;
import net.minecraft.world.World;

public class EntityWildfire extends EntityMob implements IBossDisplayData {
    private static final int WATCHER_FLAGS = 16;

    public float eyeOffset = 0.5F;
    public float clientFireTime = 0.0F;
    public float clientExtraSpin = 0.0F;
    private BlockPos spawnPos;

    public EntityWildfire(World worldIn) {
        super(worldIn);
        this.isImmuneToFire = true;
        this.experienceValue = 50;
        this.setSize(0.6F, 1.8F);

        this.isFlyingMob=true;

        this.tasks.addTask(4, new EBlazeAIFireballAttack(this));
        this.tasks.addTask(5, new EntityAIMoveTowardsRestriction(this, 1.0D));
        this.tasks.addTask(7, new EntityAIWander(this, 1.0D));
        this.tasks.addTask(8, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        this.tasks.addTask(8, new EntityAILookIdle(this));
        this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, true));
        this.targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, true));    }

    @Override
    protected void entityInit() {
        super.entityInit();
        // Bit division:
        // 0: Fire active
        // 1: Soul active
        // 2-4: Shield count
        this.dataWatcher.addObject(WATCHER_FLAGS, Byte.valueOf((byte) 16));
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tagCompound) {
        super.writeEntityToNBT(tagCompound);
        tagCompound.setByte("EntityState", this.dataWatcher.getWatchableObjectByte(WATCHER_FLAGS));
        if (this.spawnPos == null) {
            this.spawnPos = new BlockPos(0, 0, 0);
        }
        tagCompound.setInteger("spawnX", this.spawnPos.getX());
        tagCompound.setInteger("spawnY", this.spawnPos.getY());
        tagCompound.setInteger("spawnZ", this.spawnPos.getZ());
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tagCompund) {
        super.readEntityFromNBT(tagCompund);
        if (tagCompund.hasKey("EntityState")) {
            this.dataWatcher.updateObject(WATCHER_FLAGS, Byte.valueOf(tagCompund.getByte("EntityState")));
        }
        this.spawnPos = new BlockPos(
                tagCompund.getInteger("spawnX"),
                tagCompund.getInteger("spawnY"),
                tagCompund.getInteger("spawnZ")
        );
    }

    protected void applyEntityAttributes()
    {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(150.0D);
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(6.0D);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.5D);
        this.getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(48.0D);
    }

    /**
     * Returns the sound this mob makes while it's alive.
     */
    protected String getLivingSound()
    {
        return "mob.blaze.breathe";
    }

    /**
     * Returns the sound this mob makes when it is hurt.
     */
    protected String getHurtSound()
    {
        return "mob.blaze.hit";
    }

    /**
     * Returns the sound this mob makes on death.
     */
    protected String getDeathSound()
    {
        return "mob.blaze.death";
    }

    // Default
    public int getBrightnessForRender(float partialTicks)
    {
        return 15728880;
    }

    /**
     * Gets how bright this entity is.
     */
    public float getBrightness(float partialTicks)
    {
        return 1.0F;
    }


    /**
     * Called frequently so the entity can update its state every tick as required. For example, zombies and skeletons
     * use this to react to sunlight and start to burn.
     */
    public void onLivingUpdate() {
        //Update spawn if null
        if (this.spawnPos == null || this.spawnPos.distanceSq(0, 0, 0) <= 1.0D) {
            this.spawnPos = new BlockPos(this);
        }
        // If falling, make it go back up
        if (!this.onGround && this.motionY < 0.0D) {
            this.motionY *= (this.eyeOffset > -1.0F ? 0.85D : 0.6D);
        }

        // If on a server
        if (this.worldObj.isRemote) {
            if (this.rand.nextInt(24) == 0 && !this.isSilent()) {
                this.worldObj.playSound(
                        this.posX + 0.5D,
                        this.posY + 0.5D,
                        this.posZ + 0.5D,
                        "fire.fire",
                        1.0F + this.rand.nextFloat(),
                        this.rand.nextFloat() * 0.7F + 0.3F,
                        false
                );
            }

            if (this.worldObj.getTotalWorldTime() % 2L == 0L) {
                this.worldObj.spawnParticle(
                        EnumParticleTypes.SMOKE_LARGE,
                        this.posX + (this.rand.nextDouble() - 0.5D) * this.width * 0.5D,
                        this.posY + this.rand.nextDouble() * this.height,
                        this.posZ + (this.rand.nextDouble() - 0.5D) * this.width * 0.5D,
                        0.0D, 0.0D, 0.0D
                );

                // Todo: replace crit magic with soul particle
                EnumParticleTypes accentParticle = this.isSoulActive() ? EnumParticleTypes.CRIT_MAGIC : EnumParticleTypes.LAVA;
                this.worldObj.spawnParticle(
                        accentParticle,
                        this.posX + (this.rand.nextDouble() - 0.5D) * (double) this.width,
                        this.posY + this.rand.nextDouble() * (double) this.height,
                        this.posZ + (this.rand.nextDouble() - 0.5D) * (double) this.width,
                        0.0D, 0.0D, 0.0D
                );
            }

            this.clientFireTime = MathHelper.clamp_float(
                    this.clientFireTime + (0.5F / 20.0F) * (this.isBurning() ? 1.0F : -1.0F),
                    0.0F,
                    1.0F
            );
                this.clientExtraSpin += this.clientFireTime * 4.0F;
        }

        super.onLivingUpdate();
    }

    @Override
    protected void updateAITasks() {
        // Make sensitive to water, as it's not a field in this codebasse
        if (this.isWet()) {
            this.attackEntityFrom(DamageSource.drown, 1.0F);
        }

        EntityLivingBase target = this.getAttackTarget();
        if (target != null && this.canAttackClass(target.getClass())) {
            double selfEyeY = this.posY + (double) this.getEyeHeight();
            double targetEyeY = target.posY + (double) target.getEyeHeight();
            double d = targetEyeY - (selfEyeY + (double) this.eyeOffset);

            if (this.eyeOffset > -1.0F && d > -3.0D) {
                // TODO: OPTIMISE
                Vec3 startVec = new Vec3(this.posX, selfEyeY, this.posZ);
                Vec3 endVec = new Vec3(this.posX, this.posY - 3.0D, this.posZ);
                MovingObjectPosition hitResult = this.worldObj.rayTraceBlocks(startVec, endVec, false, true, false);

                if (hitResult == null || hitResult.typeOfHit == MovingObjectPosition.MovingObjectType.MISS) {
                    if (targetEyeY > selfEyeY + (double) this.eyeOffset) {
                        this.motionY += (0.3D - this.motionY) * 0.6D;
                    }

                    // Horizontal pull toward target
                    double dx = target.posX - this.posX;
                    double dz = target.posZ - this.posZ;
                    double horizDist = MathHelper.sqrt_double(dx * dx + dz * dz);
                    if (horizDist > 1.0E-4D) {
                        this.motionX += (dx / horizDist) * 0.03D;
                        this.motionZ += (dz / horizDist) * 0.03D;
                    }
                }
            } else if (targetEyeY > selfEyeY + (double) this.eyeOffset) {
                this.motionY += (0.3D - this.motionY) * 0.6D;
                this.isAirBorne = true;
            }
        }

        if (this.worldObj.getTotalWorldTime() % 20L == 0L) {
            if (this.worldObj.getBlockState(new BlockPos(this)).getBlock() == Blocks.fire) {
                this.heal(1.0F);
            }

            int lastShields = this.getShieldsCount();
            int newShields = MathHelper.clamp_int((int) (5.0F * this.getHealth() / this.getMaxHealth()), 0, 4);
            this.setShieldCount(newShields);

            if (newShields < lastShields) {
                this.worldObj.playSoundAtEntity(this, "mob.irongolem.hit", 1.0F, 1.0F);
            } else if (newShields > lastShields) {
                this.worldObj.playSoundAtEntity(this, "random.orb", 0.7F, 2.0F);
            }
        }

        super.updateAITasks();
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (this == source.getEntity()) {
            return false;
        }

        if (!this.isBurning()) {
            Entity directEntity = source.getSourceOfDamage();
            // 1.8.9 has no WindCharge; deflect arrows based on active shield count
            if (directEntity instanceof EntityArrow) {
                if (this.rand.nextInt(4) < this.getShieldsCount()) {
                    this.worldObj.playSoundAtEntity(this, "random.anvil_land", 1.0F, 1.5F);
                    return false;
                }
            }
        }

        return super.attackEntityFrom(source, amount);
    }

    public void fall(float distance, float damageMultiplier)
    {
    }

    protected Item getDropItem()
    {
        return Items.blaze_rod;
    }

    /**
     * ========================== LOADING DATA AND STUFF ==========================
     */
    public boolean isBurning()
    {
        return this.isFireActive();
    }

    public boolean isFireActive() {
        return (this.dataWatcher.getWatchableObjectByte(WATCHER_FLAGS) & 1) != 0;
    }

    public void setFireActive(boolean fireActive) {
        byte b = this.dataWatcher.getWatchableObjectByte(WATCHER_FLAGS);
        if (fireActive) {
            b = (byte) (b | 1);
        } else {
            b = (byte) (b & ~1);
        }
        this.dataWatcher.updateObject(WATCHER_FLAGS, Byte.valueOf(b));
    }

    public boolean isSoulActive() {
        return (this.dataWatcher.getWatchableObjectByte(WATCHER_FLAGS) & 2) != 0;
    }

    public void setSoulActive(boolean soulActive) {
        byte b = this.dataWatcher.getWatchableObjectByte(WATCHER_FLAGS);
        if (soulActive) {
            b = (byte) (b | 2);
        } else {
            b = (byte) (b & ~2);
        }
        this.dataWatcher.updateObject(WATCHER_FLAGS, Byte.valueOf(b));
    }

    public int getShieldsCount() {
        return (this.dataWatcher.getWatchableObjectByte(WATCHER_FLAGS) & 28) / 4;
    }

    public void setShieldCount(int shieldsActive) {
        byte b = this.dataWatcher.getWatchableObjectByte(WATCHER_FLAGS);
        b = (byte) (b & ~28);
        b = (byte) (b | (4 * MathHelper.clamp_int(shieldsActive, 0, 4)));
        this.dataWatcher.updateObject(WATCHER_FLAGS, Byte.valueOf(b));
    }

    // OTHER STUFF:

    /**
     * Drop 0-2 items of this living's type
     *
     * @param wasRecentlyHit true if this this entity was recently hit by appropriate entity (generally only if player
     * or tameable)
     * @param lootingModifier level of enchanment to be applied to this drop
     */
    protected void dropFewItems(boolean wasRecentlyHit, int lootingModifier)
    {
        if (wasRecentlyHit)
        {
            this.dropItem(Items.blaze_rod, 1);
        }
    }

    public void setOnFire(boolean onFire)
    {
        this.setFireActive(onFire);
    }

    /**
     * Checks to make sure the light is not too bright where the mob is spawning
     */
    protected boolean isValidLightLevel()
    {
        return true;
    }

}
