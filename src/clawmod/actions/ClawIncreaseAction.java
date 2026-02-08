package clawmod.actions;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

/**
 * 通用爪击伤害递增动作。
 * 打出爪击卡后，增加所有同类型爪击卡的baseDamage。
 * 参照原版GashAction的逻辑，使用Class匹配替代instanceof Claw。
 */
public class ClawIncreaseAction extends AbstractGameAction {
    private AbstractCard card;
    private Class<? extends AbstractCard> clawClass;

    public ClawIncreaseAction(AbstractCard card, int amount, Class<? extends AbstractCard> clawClass) {
        this.card = card;
        this.amount = amount;
        this.clawClass = clawClass;
    }

    @Override
    public void update() {
        // 增加当前打出的卡牌的baseDamage
        card.baseDamage += amount;
        card.applyPowers();

        AbstractPlayer p = AbstractDungeon.player;

        // 增加弃牌堆中所有同类型爪击卡的baseDamage
        for (AbstractCard c : p.discardPile.group) {
            if (clawClass.isInstance(c)) {
                c.baseDamage += amount;
                c.applyPowers();
            }
        }

        // 增加抽牌堆中所有同类型爪击卡的baseDamage
        for (AbstractCard c : p.drawPile.group) {
            if (clawClass.isInstance(c)) {
                c.baseDamage += amount;
                c.applyPowers();
            }
        }

        // 增加手牌中所有同类型爪击卡的baseDamage
        for (AbstractCard c : p.hand.group) {
            if (clawClass.isInstance(c)) {
                c.baseDamage += amount;
                c.applyPowers();
            }
        }

        this.isDone = true;
    }
}
