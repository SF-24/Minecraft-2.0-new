package net.minecraft.client.model;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.EntityWildfire;
import net.minecraft.util.MathHelper;

public class ModelWildfire extends ModelBase {
    public final ModelRenderer[] rods = new ModelRenderer[12];
    public final ModelRenderer[] shields = new ModelRenderer[4];
    public final ModelRenderer head;
    public final ModelRenderer headWear; // Replaces PartNames.HAT
    public final ModelRenderer pillar;

    public ModelWildfire() {
        this.textureWidth = 64;
        this.textureHeight = 64;

        // Head & Hat (CubeDeformation 0.5F -> addBox scale param 0.5F)
        this.head = new ModelRenderer(this, 0, 0);
        this.head.addBox(-4.0F, -4.0F, -4.0F, 8, 8, 8);
        this.head.setRotationPoint(0.0F, -3.0F, 0.0F);

        this.headWear = new ModelRenderer(this, 0, 16);
        this.headWear.addBox(-4.0F, -4.0F, -4.0F, 8, 8, 8, 0.5F);
        this.head.addChild(this.headWear); // Child inherits parent's rotationPoint & angles

        // Pillar
        this.pillar = new ModelRenderer(this, 8, 32);
        this.pillar.addBox(-2.0F, 3.0F, -2.0F, 4, 18, 4);
        this.pillar.setRotationPoint(0.0F, 0.0F, 0.0F);

        // 12 Rods
        for (int i = 0; i < this.rods.length; i++) {
            this.rods[i] = new ModelRenderer(this, 0, 32);
            this.rods[i].addBox(-1.0F, 0.0F, -1.0F, 2, 8, 2);
            this.rods[i].setRotationPoint(0.0F, 0.0F, 0.0F);
        }

        // 4 Shields
        for (int i = 0; i < this.shields.length; i++) {
            this.shields[i] = new ModelRenderer(this, 32, 0);
            this.shields[i].addBox(-6.0F, 0.0F, 0.5F, 12, 22, 1);
            this.shields[i].setRotationPoint(0.0F, 0.0F, 0.0F);
        }
    }

    @Override
    public void render(Entity entityIn, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        this.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale, entityIn);

        this.head.render(scale);
        this.pillar.render(scale);

        for (ModelRenderer rod : this.rods) {
            rod.render(scale);
        }

        for (ModelRenderer shield : this.shields) {
            // ModelRenderer.showModel controls visibility in 1.8.9
            shield.render(scale);
        }
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor, Entity entityIn) {
        float shieldExtraSpin = 0.0F;
        float shieldAngle = 0.0F;
        int activeShields = 4;
        float bodyRot = 0.0F;

        if (entityIn instanceof EntityWildfire) {
            EntityWildfire wildfire = (EntityWildfire) entityIn;
            shieldExtraSpin = wildfire.clientExtraSpin; // Or shield extra spin
            shieldAngle = wildfire.clientFireTime;
            activeShields = wildfire.getShieldsCount();
        }

        if (entityIn instanceof EntityLivingBase) {
            EntityLivingBase living = (EntityLivingBase) entityIn;
            // Replicates RenderState.bodyRot interpolation
            float partialTicks = ageInTicks - entityIn.ticksExisted;
            bodyRot = this.interpolateRotation(living.prevRenderYawOffset, living.renderYawOffset, partialTicks);
        }

        float f = (ageInTicks + shieldExtraSpin) * (float) Math.PI * -0.03F + bodyRot * ((float) Math.PI / 180.0F);

        for (int i = 0; i < 4; i++) {
            this.rods[i].rotationPointY = 0.0F + MathHelper.cos(ageInTicks * 0.25F);
            this.rods[i].rotationPointX = MathHelper.cos(f) * 9.0F;
            this.rods[i].rotationPointZ = MathHelper.sin(f) * 9.0F;
            f += (float) Math.PI / 2.0F;
        }

        f = (float) (Math.PI / 4.0D) + ageInTicks * (float) Math.PI * 0.03F + bodyRot * ((float) Math.PI / 180.0F);

        for (int i = 4; i < 8; i++) {
            this.rods[i].rotationPointY = 5.0F + MathHelper.cos((i * 2 + ageInTicks) * 0.25F);
            this.rods[i].rotationPointX = MathHelper.cos(f) * 7.0F;
            this.rods[i].rotationPointZ = MathHelper.sin(f) * 7.0F;
            f += (float) Math.PI / 2.0F;
        }

        f = 0.47123894F + ageInTicks * (float) Math.PI * -0.08F + bodyRot * ((float) Math.PI / 180.0F);

        for (int i = 8; i < 12; i++) {
            this.rods[i].rotationPointY = 11.0F + MathHelper.cos((i * 1.5F + ageInTicks) * 0.5F);
            this.rods[i].rotationPointX = MathHelper.cos(f) * 5.0F;
            this.rods[i].rotationPointZ = MathHelper.sin(f) * 5.0F;
            f += (float) Math.PI / 2.0F;
        }

        f = (ageInTicks + shieldExtraSpin) * (float) Math.PI * -0.03F + (float) Math.PI / 4.0F + bodyRot * ((float) Math.PI / 180.0F);

        for (int i = 0; i < 4; i++) {
            this.shields[i].rotationPointY = -1.0F - MathHelper.cos(ageInTicks * 0.25F);
            this.shields[i].rotationPointX = MathHelper.cos(f) * 9.0F;
            this.shields[i].rotationPointZ = MathHelper.sin(f) * 9.0F;
            this.shields[i].rotateAngleY = -f - (float) Math.PI / 2.0F;
            this.shields[i].rotateAngleX = -0.25F - shieldAngle * ((float) Math.PI / 2.0F - 0.25F);
            f += (float) Math.PI / 2.0F;

            int ii = 2 * i;
            if (ii > 3) ii -= 3;
            this.shields[ii].showModel = activeShields > i;
        }

        this.pillar.rotateAngleY = f;
        this.pillar.rotationPointY = MathHelper.cos(ageInTicks * 0.25F);

        // netHeadYaw and headPitch are already relative in 1.8.9 setRotationAngles
        this.head.rotateAngleY = netHeadYaw * ((float) Math.PI / 180.0F);
        this.head.rotateAngleX = headPitch * ((float) Math.PI / 180.0F);
    }

    private float interpolateRotation(float prevYawOffset, float yawOffset, float partialTicks) {
        float f = yawOffset - prevYawOffset;
        while (f < -180.0F) f += 360.0F;
        while (f >= 180.0F) f -= 360.0F;
        return prevYawOffset + partialTicks * f;
    }
}