package com.enthusia.donors.sandbox.official.notifications;

import com.enthusia.donors.model.PaymentRecord;
import com.google.gson.*;
import net.kyori.adventure.text.*;
import net.kyori.adventure.text.event.*;
import net.kyori.adventure.text.format.*;
import java.util.*;

/** Confirmed payment thank-you; does not claim that a rank or gift entitlement was granted. */
public final class PaymentMessages {
    private static final TextColor GOLD = TextColor.color(16760909), ORANGE = TextColor.color(16747330), RED = TextColor.color(16011588);
    private static final int LABEL_WIDTH = 140;
    private PaymentMessages() { }
    public static List<Component> chat(PaymentRecord payment,int[] pixels,NotificationSettings settings) {
        return chat(payment,pixels,settings,false);
    }
    public static List<Component> chat(PaymentRecord payment,int[] pixels,NotificationSettings settings,boolean renewal) {
        if(pixels.length!=64)throw new IllegalArgumentException("Expected 8x8 face");
        Component name=Component.text(compact(payment.playerName()),GOLD)
                .clickEvent(ClickEvent.runCommand("/donors profile "+payment.playerUuid()))
                .hoverEvent(HoverEvent.showText(Component.text("View "+payment.playerName()+"'s donor profile")));
        Component store=settings.storeUrl().isBlank()?Component.empty():Component.text("Visit store",ORANGE)
                .clickEvent(ClickEvent.openUrl(settings.storeUrl())).hoverEvent(HoverEvent.showText(Component.text(settings.storeUrl())));
        List<Component> text=List.of(Component.empty(),name,Component.text(renewal?"Subscription renewed":"Donation received",ORANGE),
                chatLabel(products(payment,renewal),GOLD),settings.showAmounts()?chatLabel(amount(payment),GOLD):Component.empty(),
                Component.text("Thank you!",NamedTextColor.GRAY),store,Component.empty());
        Component divider=Component.text("\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500",RED);
        List<Component> lines=new ArrayList<>();lines.add(divider);
        lines.add(Component.text("ENTHUSIA",GOLD,TextDecoration.BOLD).append(Component.text(" \u25c6 ",ORANGE)).append(Component.text("DONATIONS",RED)));
        for(int y=0;y<8;y++) {
            Component face=Component.empty();for(int x=0;x<8;x++)face=face.append(Component.text("█",TextColor.color(pixels[y*8+x])));
            lines.add(face.append(Component.text(" ")).append(text.get(y)));
        }
        lines.add(divider);return List.copyOf(lines);
    }
    public static String discord(PaymentRecord payment,NotificationSettings settings) {
        return discord(payment,settings,false);
    }
    public static String discord(PaymentRecord payment,NotificationSettings settings,boolean renewal) {
        String name=payment.playerName().replace("\\","\\\\").replace("_","\\_").replace("*","\\*").replace("~","\\~").replace("`","\\`");
        String content="**"+name+(renewal?"** just renewed a subscription":"** just donated")+(settings.showAmounts()?" **"+amount(payment)+"**":"")+(renewal?" with Enthusia!":" to Enthusia!")+(payment.packageNames().isEmpty()?"":"\n"+escape(products(payment,renewal)))+"\nThank you for your support!"+(settings.storeUrl().isBlank()?"":"\n"+settings.storeUrl());
        if(content.length()>2000)throw new IllegalArgumentException("Donation message exceeds Discord limit");
        JsonObject json=new JsonObject();json.addProperty("content",content);json.addProperty("username","Enthusia Donations");
        JsonObject mentions=new JsonObject();mentions.add("parse",new JsonArray());json.add("allowed_mentions",mentions);return json.toString();
    }
    private static Component chatLabel(String full, TextColor color) {
        String compact=compact(full);
        Component component=Component.text(compact,color);
        return compact.equals(full)?component:component.hoverEvent(HoverEvent.showText(Component.text(full)));
    }
    private static String compact(String value) {
        if(value.codePoints().map(PaymentMessages::estimatedGlyphWidth).sum()<=LABEL_WIDTH)return value;
        int remaining=LABEL_WIDTH-estimatedGlyphWidth('\u2026');int end=0;
        while(end<value.length()){
            int cp=value.codePointAt(end);remaining-=estimatedGlyphWidth(cp);
            if(remaining<0)break;
            end+=Character.charCount(cp);
        }
        return value.substring(0,end).stripTrailing()+"\u2026";
    }
    private static int estimatedGlyphWidth(int cp){
        if(cp==32)return 4;
        return cp<128?7:16;
    }
    private static String products(PaymentRecord p,boolean renewal) {
        if (p.packageNames().isEmpty()) return "";
        String joined = String.join(", ", p.packageNames()).replaceAll("[\\p{Cntrl}]", " ");
        return (renewal?"Renewal: ":"Purchase: ") + (joined.length() > 400 ? joined.substring(0, 397) + "..." : joined);
    }
    private static String escape(String value) {
        return value.replace("\\", "\\\\").replace("_", "\\_").replace("*", "\\*")
                .replace("~", "\\~").replace("`", "\\`");
    }
    private static String amount(PaymentRecord p) {return p.amount().stripTrailingZeros().toPlainString()+" "+p.currency();}
}
