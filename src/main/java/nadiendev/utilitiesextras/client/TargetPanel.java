package nadiendev.utilitiesextras.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import nadiendev.utilitiesextras.UtilitiesExtras;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;

/** Panel con retrato circular, tipo y vida de la entidad apuntada. */
public final class TargetPanel {

    // Medidas en píxeles de GUI antes de aplicar la escala; las texturas van al doble de resolución.
    private static final int WIDTH = 160;
    private static final int HEIGHT = 56;
    private static final int FRAME = 56;
    private static final int CENTER = FRAME / 2;
    private static final float PORTRAIT_RADIUS = 20.5F;
    private static final int BARS_X = 50;
    private static final int BARS_Y = 8;
    private static final int BARS_WIDTH = 110;
    private static final int BARS_HEIGHT = 36;
    private static final int FILL_X = BARS_X + 3;
    private static final int FILL_Y = BARS_Y + 24;
    private static final int FILL_WIDTH = 104;
    private static final int FILL_HEIGHT = 9;
    private static final int TEXT_CENTER = BARS_X + BARS_WIDTH / 2 + 2;
    private static final int TEXT_WIDTH = 96;
    private static final int MEDAL = 20;
    private static final int MEDAL_X = 1;
    private static final int MEDAL_Y = 35;

    private static final ResourceLocation FRAME_TEXTURE = texture("target_frame");
    private static final ResourceLocation PORTRAIT_TEXTURE = texture("target_portrait");
    private static final ResourceLocation BARS_TEXTURE = texture("target_bars");
    private static final ResourceLocation HEALTH_TEXTURE = texture("target_health");
    private static final ResourceLocation MEDALS_TEXTURE = texture("target_medallions");

    /** El orden es el de los medallones en la textura. */
    private enum Kind {
        HOSTILE, PASSIVE, UNDEAD, ARTHROPOD, BOSS, PLAYER
    }

    private static LivingEntity target;
    private static int linger;

    private TargetPanel() {
    }

    private static ResourceLocation texture(String name) {
        return UtilitiesExtras.id("textures/gui/" + name + ".png");
    }

    static void clear() {
        target = null;
        linger = 0;
    }

    static void tick(ClientLevel level, LocalPlayer player) {
        if (!ClientConfig.PANEL_ENABLED.get()) {
            clear();
            return;
        }
        LivingEntity looked = lookedAt(level, player);
        if (looked != null) {
            target = looked;
            linger = ClientConfig.PANEL_LINGER_TICKS.get();
        } else if (target != null && (target.isRemoved() || target.level() != level || --linger < 0)) {
            clear();
        }
    }

    private static LivingEntity lookedAt(ClientLevel level, LocalPlayer player) {
        double range = ClientConfig.PANEL_RANGE.get();
        Vec3 start = player.getEyePosition();
        Vec3 look = player.getViewVector(1.0F);
        Vec3 far = start.add(look.scale(range));
        HitResult block = level.clip(new ClipContext(start, far, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, player));
        Vec3 end = block.getType() == HitResult.Type.MISS ? far : block.getLocation();
        AABB box = player.getBoundingBox().expandTowards(look.scale(range)).inflate(1.0);
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(player, start, end, box,
                entity -> entity instanceof LivingEntity && !(entity instanceof ArmorStand)
                        && !entity.isSpectator() && !entity.isInvisible() && entity.isPickable(),
                start.distanceToSqr(end));
        return hit != null && hit.getEntity() instanceof LivingEntity living ? living : null;
    }

    static void renderLayer(GuiGraphics graphics, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (target == null || !ClientConfig.PANEL_ENABLED.get() || mc.options.hideGui || mc.getDebugOverlay().showDebugScreen()
                || mc.screen instanceof HudEditScreen) {
            return;
        }
        draw(graphics, target);
    }

    /** Para el editor de HUD: sin objetivo muestra al propio jugador. Devuelve la zona ocupada. */
    static Rect2i drawPreview(GuiGraphics graphics) {
        return draw(graphics, target != null ? target : Minecraft.getInstance().player);
    }

    private static Rect2i draw(GuiGraphics graphics, LivingEntity target) {
        Font font = Minecraft.getInstance().font;
        float scale = ClientConfig.PANEL_SCALE.get().floatValue();
        HudAnchor anchor = ClientConfig.PANEL_ANCHOR.get();
        int x = anchor.x(graphics.guiWidth(), Math.round(WIDTH * scale), ClientConfig.PANEL_OFFSET_X.get());
        int y = anchor.y(graphics.guiHeight(), Math.round(HEIGHT * scale), ClientConfig.PANEL_OFFSET_Y.get());

        float max = Math.max(1.0F, target.getMaxHealth());
        float health = Math.clamp(target.getHealth(), 0.0F, max);
        float ratio = health / max;

        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(x, y, 0);
        pose.scale(scale, scale, scale);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        blit(graphics, BARS_TEXTURE, BARS_X, BARS_Y, BARS_WIDTH, BARS_HEIGHT);
        int filled = health > 0 ? Math.max(1, Math.round(FILL_WIDTH * ratio)) : 0;
        if (filled > 0) {
            if (ratio > 0.5F) {
                graphics.setColor(0.36F, 0.72F, 0.16F, 1.0F);
            } else if (ratio > 0.25F) {
                graphics.setColor(0.90F, 0.68F, 0.12F, 1.0F);
            } else {
                graphics.setColor(0.82F, 0.17F, 0.13F, 1.0F);
            }
            graphics.blit(HEALTH_TEXTURE, FILL_X, FILL_Y, filled, FILL_HEIGHT, 0.0F, 0.0F,
                    filled * 2, FILL_HEIGHT * 2, FILL_WIDTH * 2, FILL_HEIGHT * 2);
            graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        }
        drawCentered(graphics, font, target.getDisplayName(), BARS_Y + 8);
        String text = DamageNumbers.format(health) + "/" + DamageNumbers.format(max);
        if (target.getAbsorptionAmount() > 0) {
            text += " +" + DamageNumbers.format(target.getAbsorptionAmount());
        }
        drawCentered(graphics, font, Component.literal(text), FILL_Y + 1);
        if (ClientConfig.PANEL_SHOW_ARMOR.get() && target.getArmorValue() > 0) {
            drawCentered(graphics, font, Component.translatable("utilitiesextras.client.armor", target.getArmorValue()),
                    BARS_Y + BARS_HEIGHT + 2);
        }

        RenderSystem.enableBlend();
        blit(graphics, PORTRAIT_TEXTURE, 0, 0, FRAME, FRAME);
        if (ClientConfig.PANEL_SHOW_MODEL.get()) {
            renderPortrait(graphics, target, x, y, scale);
        }

        RenderSystem.enableBlend();
        blit(graphics, FRAME_TEXTURE, 0, 0, FRAME, FRAME);
        graphics.blit(MEDALS_TEXTURE, MEDAL_X, MEDAL_Y, MEDAL, MEDAL, kindOf(target).ordinal() * MEDAL * 2, 0.0F,
                MEDAL * 2, MEDAL * 2, MEDAL * 2 * Kind.values().length, MEDAL * 2);
        RenderSystem.disableBlend();
        pose.popPose();
        return new Rect2i(x, y, Math.round(WIDTH * scale), Math.round(HEIGHT * scale));
    }

    private static void blit(GuiGraphics graphics, ResourceLocation texture, int x, int y, int width, int height) {
        graphics.blit(texture, x, y, width, height, 0.0F, 0.0F, width * 2, height * 2, width * 2, height * 2);
    }

    /** Texto centrado en la barra; si no cabe se encoge. */
    private static void drawCentered(GuiGraphics graphics, Font font, Component text, int top) {
        int width = font.width(text);
        float fit = width > TEXT_WIDTH ? (float) TEXT_WIDTH / width : 1.0F;
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(TEXT_CENTER - width * fit / 2.0F, top + 4.0F * (1.0F - fit), 0);
        pose.scale(fit, fit, 1.0F);
        graphics.drawString(font, text, 0, 0, 0xFFFFFFFF, true);
        pose.popPose();
    }

    private static Kind kindOf(LivingEntity entity) {
        if (entity instanceof Player) {
            return Kind.PLAYER;
        }
        if (entity.getType().is(Tags.EntityTypes.BOSSES)) {
            return Kind.BOSS;
        }
        if (entity.getType().is(EntityTypeTags.UNDEAD)) {
            return Kind.UNDEAD;
        }
        if (entity.getType().is(EntityTypeTags.ARTHROPOD)) {
            return Kind.ARTHROPOD;
        }
        return entity instanceof Enemy || entity.getType().getCategory() == MobCategory.MONSTER ? Kind.HOSTILE : Kind.PASSIVE;
    }

    /** Modelo encuadrado en cabeza y torso, recortado al círculo mediante el búfer de profundidad. */
    private static void renderPortrait(GuiGraphics graphics, LivingEntity entity, int panelX, int panelY, float panelScale) {
        float diameter = PORTRAIT_RADIUS * 2.0F;
        float height = Math.max(0.1F, entity.getBbHeight());
        float width = Math.max(0.1F, entity.getBbWidth());
        // En los altos (humanoides, endermen) solo se ve la parte de arriba.
        float visible = height > width * 1.5F ? height * 0.58F : height;
        float size = Math.min(diameter / visible, diameter / (width * 1.15F)) * 0.88F;
        float modelHeight = height * size;
        float feet = modelHeight < diameter ? CENTER + modelHeight / 2.0F : CENTER - PORTRAIT_RADIUS + 5.0F + modelHeight;

        graphics.flush();
        // El recorte rectangular no sigue la pose: se calcula en coordenadas de pantalla.
        graphics.enableScissor(
                panelX + (int) Math.floor((CENTER - PORTRAIT_RADIUS) * panelScale),
                panelY + (int) Math.floor((CENTER - PORTRAIT_RADIUS) * panelScale),
                panelX + (int) Math.ceil((CENTER + PORTRAIT_RADIUS) * panelScale),
                panelY + (int) Math.ceil((CENTER + PORTRAIT_RADIUS) * panelScale));
        RenderSystem.enableDepthTest();
        // Profundidad muy cercana fuera del círculo: allí el modelo no llega a pintarse.
        writeCircleMask(graphics, 600.0F, PORTRAIT_RADIUS);

        float bodyRot = entity.yBodyRot;
        float yRot = entity.getYRot();
        float xRot = entity.getXRot();
        float headRotO = entity.yHeadRotO;
        float headRot = entity.yHeadRot;
        entity.yBodyRot = 205.0F;
        entity.setYRot(200.0F);
        entity.setXRot(0.0F);
        entity.yHeadRot = 195.0F;
        entity.yHeadRotO = 195.0F;

        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(0, 0, 150);
        // El renderizador ya aplica getScale(), que también está incluido en la caja de colisión.
        InventoryScreen.renderEntityInInventory(graphics, CENTER, feet, size, new Vector3f(),
                new Quaternionf().rotateZ((float) Math.PI), new Quaternionf(), entity);
        pose.popPose();

        entity.yBodyRot = bodyRot;
        entity.setYRot(yRot);
        entity.setXRot(xRot);
        entity.yHeadRotO = headRotO;
        entity.yHeadRot = headRot;

        // Devuelve la profundidad de todo el cuadrado al fondo para que el marco y las capas siguientes no queden tapados.
        RenderSystem.enableDepthTest();
        writeCircleMask(graphics, 0.0F, 0.0F);
        graphics.disableScissor();
    }

    /** Escribe solo profundidad en el cuadrado del retrato, menos un círculo del radio dado. */
    private static void writeCircleMask(GuiGraphics graphics, float z, float radius) {
        Matrix4f matrix = graphics.pose().last().pose();
        BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);
        float left = CENTER - PORTRAIT_RADIUS - 1.0F;
        float right = CENTER + PORTRAIT_RADIUS + 1.0F;
        float step = 0.5F;
        for (float top = left; top < right; top += step) {
            float dy = top + step / 2.0F - CENTER;
            float half = (float) Math.sqrt(Math.max(0.0F, radius * radius - dy * dy));
            quad(buffer, matrix, left, top, CENTER - half, top + step, z);
            quad(buffer, matrix, CENTER + half, top, right, top + step, z);
        }
        RenderSystem.setShader(GameRenderer::getPositionShader);
        RenderSystem.colorMask(false, false, false, false);
        RenderSystem.depthMask(true);
        RenderSystem.depthFunc(GL11.GL_ALWAYS);
        BufferUploader.drawWithShader(buffer.buildOrThrow());
        RenderSystem.depthFunc(GL11.GL_LEQUAL);
        RenderSystem.colorMask(true, true, true, true);
    }

    private static void quad(BufferBuilder buffer, Matrix4f matrix, float x1, float y1, float x2, float y2, float z) {
        buffer.addVertex(matrix, x1, y1, z);
        buffer.addVertex(matrix, x1, y2, z);
        buffer.addVertex(matrix, x2, y2, z);
        buffer.addVertex(matrix, x2, y1, z);
    }
}
