package net.minecraft.entity.ai;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.EntityWildfire;
import net.minecraft.entity.monster.EntityBlaze;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntitySmallFireball;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;

public class EBlazeAIFireballAttack extends EntityAIBase
{
    private EntityLiving blaze;
    private int field_179467_b;
    private int field_179468_c;

    public EBlazeAIFireballAttack(EntityLiving p_i45846_1_)
    {
        this.blaze = p_i45846_1_;
        this.setMutexBits(3);
    }

    public boolean shouldExecute()
    {
        EntityLivingBase entitylivingbase = this.blaze.getAttackTarget();
        return entitylivingbase != null && entitylivingbase.isEntityAlive();
    }

    public void startExecuting()
    {
        this.field_179467_b = 0;
    }

    public void resetTask()
    {
        if(blaze instanceof EntityBlaze) {
            ((EntityBlaze) blaze).setOnFire(false);
        } else if(blaze instanceof EntityWildfire) {
            ((EntityWildfire) blaze).setOnFire(false);
        }
    }

    public void updateTask()
    {
        --this.field_179468_c;
        EntityLivingBase entitylivingbase = this.blaze.getAttackTarget();
        double d0 = this.blaze.getDistanceSqToEntity(entitylivingbase);

        if (d0 < 4.0D)
        {
            if (this.field_179468_c <= 0)
            {
                this.field_179468_c = 20;
                this.blaze.attackEntityAsMob(entitylivingbase);
            }

            this.blaze.getMoveHelper().setMoveTo(entitylivingbase.posX, entitylivingbase.posY, entitylivingbase.posZ, 1.0D);
        }
        else if (d0 < 256.0D)
        {
            double d1 = entitylivingbase.posX - this.blaze.posX;
            double d2 = entitylivingbase.getEntityBoundingBox().minY + (double)(entitylivingbase.height / 2.0F) - (this.blaze.posY + (double)(this.blaze.height / 2.0F));
            double d3 = entitylivingbase.posZ - this.blaze.posZ;

            if (this.field_179468_c <= 0)
            {
                ++this.field_179467_b;

                if (this.field_179467_b == 1)
                {
                    this.field_179468_c = 60;
                    if(blaze instanceof EntityBlaze) {
                        ((EntityBlaze) blaze).setOnFire(true);
                    } else if(blaze instanceof EntityWildfire) {
                        ((EntityWildfire) blaze).setOnFire(true);
                    }
                }
                else if (this.field_179467_b <= 4)
                {
                    this.field_179468_c = 6;
                }
                else
                {
                    this.field_179468_c = 100;
                    this.field_179467_b = 0;
                    if(blaze instanceof EntityBlaze) {
                        ((EntityBlaze) blaze).setOnFire(false);
                    }  else if(blaze instanceof EntityWildfire) {
                        ((EntityWildfire) blaze).setOnFire(false);
                    }
                }

                if (this.field_179467_b > 1)
                {
                    float f = MathHelper.sqrt_float(MathHelper.sqrt_double(d0)) * 0.5F;
                    this.blaze.worldObj.playAuxSFXAtEntity((EntityPlayer)null, 1009, new BlockPos((int)this.blaze.posX, (int)this.blaze.posY, (int)this.blaze.posZ), 0);

                    for (int i = 0; i < 1; ++i)
                    {
                        EntitySmallFireball entitysmallfireball = new EntitySmallFireball(this.blaze.worldObj, this.blaze, d1 + this.blaze.getRNG().nextGaussian() * (double)f, d2, d3 + this.blaze.getRNG().nextGaussian() * (double)f);
                        entitysmallfireball.posY = this.blaze.posY + (double)(this.blaze.height / 2.0F) + 0.5D;
                        this.blaze.worldObj.spawnEntityInWorld(entitysmallfireball);
                    }
                }
            }

            this.blaze.getLookHelper().setLookPositionWithEntity(entitylivingbase, 10.0F, 10.0F);
        }
        else
        {
            this.blaze.getNavigator().clearPathEntity();
            this.blaze.getMoveHelper().setMoveTo(entitylivingbase.posX, entitylivingbase.posY, entitylivingbase.posZ, 1.0D);
        }

        super.updateTask();
    }
}
