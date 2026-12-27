package vexora.modules;

import java.util.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.MathHelper;
import vexora.VexoraClient;
import vexora.core.Category;
import vexora.core.Module;
import vexora.core.Setting;
import vexora.ui.Ui;
import vexora.ui.theme.Theme;

/** Configurable HUD elements. Every element has its own persistent position. */
public class HudModule extends Module {
    private final Setting.Toggle watermark = add(new Setting.Toggle("Watermark", true));
    private final Setting.Toggle showLogo = add(new Setting.Toggle("Watermark Logo", true));
    private final Setting.Toggle showTitle = add(new Setting.Toggle("Watermark Text", true));
    private final Setting.Toggle showFps = add(new Setting.Toggle("Watermark FPS", true));
    private final Setting.Toggle showPing = add(new Setting.Toggle("Watermark Ping", true));
    private final Setting.Toggle coordinates = add(new Setting.Toggle("Coordinates", true));
    private final Setting.Toggle armor = add(new Setting.Toggle("Armor", true));
    private final Setting.Toggle cooldowns = add(new Setting.Toggle("Cooldowns", true));
    private final Setting.Toggle potions = add(new Setting.Toggle("Potions", true));
    private final Setting.Toggle inventory = add(new Setting.Toggle("Inventory", false));
    private final Setting.Toggle arrayList = add(new Setting.Toggle("ArrayList", true));
    private final Setting.Toggle keybinds = add(new Setting.Toggle("Keybinds", true));
    private final Setting.Slider scale = add(new Setting.Slider("HUD Scale", 1.0, 0.6, 1.8));
    private final Setting.Color textColor = add(new Setting.Color("HUD Text Color", 0xFFFFFFFF));

    private final Setting.Slider wx = pos("Watermark X", 15), wy = pos("Watermark Y", 15);
    private final Setting.Slider cx = pos("Coordinates X", 15), cy = pos("Coordinates Y", 42);
    private final Setting.Slider ax = pos("Armor X", 15), ay = pos("Armor Y", 72);
    private final Setting.Slider dx = pos("Cooldowns X", 1250), dy = pos("Cooldowns Y", 470);
    private final Setting.Slider px = pos("Potions X", 15), py = pos("Potions Y", 180);
    private final Setting.Slider ix = pos("Inventory X", 15), iy = pos("Inventory Y", 300);
    private final Setting.Slider lx = pos("ArrayList X", 1250), ly = pos("ArrayList Y", 15);
    private final Setting.Slider kx = pos("Keybinds X", 15), ky = pos("Keybinds Y", 390);

    public HudModule() { super("HUD", Category.HUD, true); }
    private Setting.Slider pos(String n, double v) { return add(new Setting.Slider(n, v, 0, 2500)); }

    @Override public void onHudRender(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!isEnabled() || mc.player == null || mc.options.hudHidden) return;
        Theme t = VexoraClient.theme();
        float s = (float) scale.value;
        int color = textColor.argb;
        if (watermark.value) drawWatermark(ctx, mc, t, s, color);
        if (coordinates.value) drawCoordinates(ctx, mc, t, s, color);
        if (armor.value) drawArmor(ctx, mc, t, s);
        if (cooldowns.value) drawCooldowns(ctx, mc, t, s, color);
        if (potions.value) drawPotions(ctx, mc, t, s, color);
        if (inventory.value) drawInventory(ctx, mc, t, s);
        if (arrayList.value) drawArrayList(ctx, mc, t, s, color);
        if (keybinds.value) drawKeybinds(ctx, mc, t, s, color);
        if (mc.currentScreen instanceof ChatScreen) drawEditorHints(ctx, mc, t, s);
    }

    private void drawWatermark(DrawContext c, MinecraftClient mc, Theme t, float s, int color) {
        StringBuilder b = new StringBuilder();
        if (showTitle.value) b.append("VEXORA CLIENT");
        if (showFps.value) { if (!b.isEmpty()) b.append("  |  "); b.append("FPS: ").append(mc.getCurrentFps()); }
        if (showPing.value && mc.getNetworkHandler() != null) {
            PlayerListEntry e = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            if (e != null) { if (!b.isEmpty()) b.append("  |  "); b.append("PING: ").append(e.getLatency()).append("ms"); }
        }
        int textW = Ui.width(b.toString()); int logoW = showLogo.value ? 13 : 0;
        int x = (int) wx.value, y = (int) wy.value, w = Math.max(34, textW + logoW + 18), h = 22;
        panel(c,t,x,y,w,h);
        if (showLogo.value) Ui.icon(c, vexora.ui.Icon.LOGO, x+7,y+6,10,t.accent());
        Ui.text(c,b.toString(),x+7+logoW,y+7,color);
    }
    private void drawCoordinates(DrawContext c, MinecraftClient mc, Theme t, float s, int color) {
        String text = String.format(Locale.ROOT,"XYZ: %.1f  %.1f  %.1f",mc.player.getX(),mc.player.getY(),mc.player.getZ());
        boxText(c,t,(int)cx.value,(int)cy.value,text,color);
    }
    private void drawArmor(DrawContext c, MinecraftClient mc, Theme t, float s) {
        int x=(int)ax.value,y=(int)ay.value; panel(c,t,x,y,100,24);
        EquipmentSlot[] slots={EquipmentSlot.HEAD,EquipmentSlot.CHEST,EquipmentSlot.LEGS,EquipmentSlot.FEET};
        for(int i=0;i<slots.length;i++){
            int sx=x+5+i*23;
            ItemStack st=mc.player.getEquippedStack(slots[i]);
            if(!st.isEmpty()){
                c.drawItem(st,sx,y+3);
                if(st.isDamageable()){
                    int max=st.getMaxDamage(), damage=st.getDamage();
                    int remaining=Math.max(0,max-damage);
                    int barW=18;
                    int filled=max<=0?0:(int)(barW*(remaining/(float)max));
                    c.fill(sx,y+21,sx+barW,y+22,t.line());
                    if(filled>0)c.fill(sx,y+21,sx+filled,y+22,remaining>max*.5f?0xFF55DD77:remaining>max*.2f?0xFFFFC34D:0xFFFF5555);
                }
            } else {
                c.fill(sx+3,y+7,sx+16,y+20,Theme.alpha(t.line(),0.8f));
            }
        }
    }
    private void drawCooldowns(DrawContext c, MinecraftClient mc, Theme t, float s, int color) {
        float pearl=mc.player.getItemCooldownManager().getCooldownProgress(Items.ENDER_PEARL.getDefaultStack(),mc.getRenderTickCounter().getTickProgress(true));
        float combat=mc.player.getAttackCooldownProgress(0.0f);
        boolean pearlActive=pearl>0.001f, combatActive=combat<0.995f;
        if(!pearlActive&&!combatActive)return;
        int rows=(pearlActive?1:0)+(combatActive?1:0);int x=(int)dx.value,y=(int)dy.value;
        panel(c,t,x,y,145,20+rows*14);Ui.text(c,"Cooldowns",x+8,y+5,t.accent());int row=y+20;
        if(pearlActive){Ui.text(c,"Pearl",x+8,row,color);Ui.text(c,Math.round(pearl*100)+"%",x+103,row,color);row+=14;}
        if(combatActive){Ui.text(c,"Combat",x+8,row,color);Ui.text(c,Math.round((1f-combat)*100)+"%",x+103,row,color);}
    }
    private void drawPotions(DrawContext c, MinecraftClient mc, Theme t, float s, int color) {
        Collection<StatusEffectInstance> effects=mc.player.getStatusEffects(); if(effects.isEmpty()) return;
        int x=(int)px.value,y=(int)py.value,w=150,h=20+effects.size()*13; panel(c,t,x,y,w,h);
        Ui.text(c,"Potions",x+8,y+6,t.accent()); int row=y+21;
        for(StatusEffectInstance e:effects){
            String name=e.getEffectType().value().getName().getString();
            int amp=e.getAmplifier()+1; int ticks=e.getDuration();
            String time=ticks<0?"∞":String.format(Locale.ROOT,"%d:%02d",ticks/1200,(ticks/20)%60);
            String line=name+(amp>1?" "+amp:"");
            Ui.text(c,Ui.trim(line,95),x+8,row,color); Ui.text(c,time,x+w-42,row,color); row+=13;
        }
    }
    private void drawInventory(DrawContext c, MinecraftClient mc, Theme t, float s) {
        int x=(int)ix.value,y=(int)iy.value; panel(c,t,x,y,162,76);
        for(int i=0;i<27;i++){int sx=x+5+(i%9)*17,sy=y+5+(i/9)*22; ItemStack st=mc.player.getInventory().getStack(i+9); if(!st.isEmpty()) { c.drawItem(st,sx,sy); if(st.getCount()>1) c.drawStackOverlay(mc.textRenderer,st,sx,sy); }}
    }
    private void drawArrayList(DrawContext c, MinecraftClient mc, Theme t, float s, int color) {
        List<String> names=VexoraClient.MODULES.modules.stream().filter(m->m!=this&&m.isEnabled()).map(m->m.name).sorted((a,b)->Integer.compare(Ui.width(b),Ui.width(a))).toList();
        int y=(int)ly.value; for(String n:names){int w=Ui.width(n)+14; int x=Math.max(0,Math.min((int)lx.value,mc.getWindow().getScaledWidth()-w)); panel(c,t,x,y,w,17); Ui.text(c,n,x+7,y+5,color); y+=19;}
    }
    private void drawKeybinds(DrawContext c,MinecraftClient mc,Theme t,float s,int color){
        List<Module> bound=VexoraClient.MODULES.modules.stream().filter(m->m.key.code>=0).toList();
        if(bound.isEmpty())return;int x=(int)kx.value,y=(int)ky.value,w=138;panel(c,t,x,y,w,20+bound.size()*14);Ui.text(c,"Keybinds",x+8,y+5,t.accent());int row=y+20;
        for(Module m:bound){String key=InputUtil.Type.KEYSYM.createFromCode(m.key.code).getLocalizedText().getString();Ui.text(c,Ui.trim(m.name,82),x+8,row,color);Ui.text(c,key,x+w-34,row,m.isEnabled()?t.accent():t.muted());row+=14;}
    }
    private void boxText(DrawContext c,Theme t,int x,int y,String text,int color){int w=Ui.width(text)+14;panel(c,t,x,y,w,20);Ui.text(c,text,x+7,y+6,color);}
    private void panel(DrawContext c,Theme t,int x,int y,int w,int h){Ui.panel(c,t,x,y,w,h,t.panel());}

    private void drawEditorHints(DrawContext c,MinecraftClient mc,Theme t,float s){
        // Invisible drag regions: no boxes or Minecraft debug-like outlines over the game.
    }

    public boolean editorClick(double x,double y){
        Setting.Slider[] xs={wx,cx,ax,dx,px,ix,lx,kx}, ys={wy,cy,ay,dy,py,iy,ly,ky}; int[][] boxes={{160,22},{150,20},{100,24},{145,48},{150,48},{162,76},{110,80},{138,76}};
        for(int i=0;i<xs.length;i++) if(x>=xs[i].value&&x<=xs[i].value+boxes[i][0]&&y>=ys[i].value&&y<=ys[i].value+boxes[i][1]){dragIndex=i;dragOffsetX=x-xs[i].value;dragOffsetY=y-ys[i].value;return true;} return false;
    }
    private int dragIndex=-1; private double dragOffsetX,dragOffsetY;
    public boolean isEditorDragging(){return dragIndex>=0;}
    public void editorDrag(double x,double y){Setting.Slider[] xs={wx,cx,ax,dx,px,ix,lx,kx},ys={wy,cy,ay,dy,py,iy,ly,ky};if(dragIndex>=0){xs[dragIndex].set(x-dragOffsetX);ys[dragIndex].set(y-dragOffsetY);}}
    public void editorRelease(){dragIndex=-1;}
}
