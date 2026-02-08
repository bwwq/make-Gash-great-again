package clawmod;

import basemod.BaseMod;
import basemod.interfaces.EditCardsSubscriber;
import basemod.interfaces.EditStringsSubscriber;
import com.evacipated.cardcrawl.modthespire.lib.SpireConfig;
import com.evacipated.cardcrawl.modthespire.lib.SpireInitializer;
import com.megacrit.cardcrawl.localization.CardStrings;

import java.util.Properties;

import clawmod.cards.ChickenClaw;
import clawmod.cards.SkillClaw;
import clawmod.cards.QuickClaw;
import clawmod.cards.RitualClaw;

@SpireInitializer
public class ClawMultiMod implements EditCardsSubscriber, EditStringsSubscriber {

    public static SpireConfig config;
    public static boolean replaceOriginalClaw = true;

    public static void initialize() {
        try {
            Properties defaults = new Properties();
            defaults.setProperty("replaceOriginalClaw", "true");
            config = new SpireConfig("ClawMultiMod", "config", defaults);
            replaceOriginalClaw = config.getBool("replaceOriginalClaw");
        } catch (Exception e) {
            replaceOriginalClaw = true;
        }
        new ClawMultiMod();
    }

    public ClawMultiMod() {
        BaseMod.subscribe(this);
    }

    @Override
    public void receiveEditStrings() {
        BaseMod.loadCustomStringsFile(CardStrings.class,
                "localization/zhs/ClawMod-Card-Strings.json");
    }

    @Override
    public void receiveEditCards() {
        BaseMod.addCard(new ChickenClaw());
        BaseMod.addCard(new SkillClaw());
        BaseMod.addCard(new QuickClaw());
        BaseMod.addCard(new RitualClaw());
    }
}
