package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelWildfire;
import net.minecraft.entity.boss.EntityWildfire;
import net.minecraft.util.ResourceLocation;

public class RenderWildfire extends RenderLiving<EntityWildfire>
{
    private static final ResourceLocation wildfireTextures = new ResourceLocation("textures/entity/wildfire/wildfire.png");
    private static final ResourceLocation soulWildfireTextures = new ResourceLocation("textures/entity/wildfire/soul.png");

    public RenderWildfire(RenderManager renderManagerIn)
    {
        super(renderManagerIn, new ModelWildfire(), 0.5F);
    }

    /**
     * Returns the location of an entity's texture. Doesn't seem to be called unless you call Render.bindEntityTexture.
     */
    protected ResourceLocation getEntityTexture(EntityWildfire entity)
    {
        if(entity.isSoulActive()) {
            return soulWildfireTextures;
        }
        return wildfireTextures;
    }
}
