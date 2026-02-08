package clawmod.patches;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.helpers.CardLibrary;

import clawmod.ClawMultiMod;

@SpirePatch(
    clz = CardLibrary.class,
    method = "initialize"
)
public class RemoveOriginalClawPatch {
    @SpirePostfixPatch
    public static void Postfix() {
        if (ClawMultiMod.replaceOriginalClaw) {
            CardLibrary.cards.remove("Gash");
        }
    }
}
