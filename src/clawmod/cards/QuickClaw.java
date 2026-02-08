package clawmod.cards;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.animations.VFXAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.vfx.combat.ClawEffect;
import com.badlogic.gdx.graphics.Color;

import clawmod.actions.ClawIncreaseAction;

/**
 * 急爪 - 猎人(Silent)版爪击。
 *
 * 初始伤害3，每次使用所有急爪伤害+1。
 * 可多次强化：每次强化使伤害增长量+1（即每次使用增加的伤害数值提升）。
 */
public class QuickClaw extends AbstractCard {
    public static final String ID = "clawmod:QuickClaw";
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings(ID);
    private static final String NAME = cardStrings.NAME;
    private static final String DESCRIPTION = cardStrings.DESCRIPTION;
    private static final String IMG = "blue/attack/claw";

    private static final int COST = 0;
    private static final int BASE_DAMAGE = 3;
    private static final int BASE_INCREASE = 1;

    public QuickClaw() {
        super(ID, NAME, IMG, COST, DESCRIPTION, CardType.ATTACK, CardColor.GREEN,
                CardRarity.COMMON, CardTarget.ENEMY);
        this.baseDamage = BASE_DAMAGE;
        this.baseMagicNumber = BASE_INCREASE;
        this.magicNumber = this.baseMagicNumber;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        if (m != null) {
            addToBot(new VFXAction(new ClawEffect(m.hb.cX, m.hb.cY,
                    Color.GREEN, Color.WHITE), 0.1f));
        }
        addToBot(new DamageAction(m,
                new DamageInfo(p, this.damage, this.damageTypeForTurn),
                AbstractGameAction.AttackEffect.NONE));
        // 伤害递增量 = 基础增量 + 升级次数
        int increaseAmount = this.baseMagicNumber;
        addToBot(new ClawIncreaseAction(this, increaseAmount, QuickClaw.class));
    }

    @Override
    public boolean canUpgrade() {
        return true;
    }

    @Override
    public void upgrade() {
        this.timesUpgraded++;
        this.upgraded = true;
        this.name = NAME + "+" + this.timesUpgraded;
        // 每次强化+1伤害增长量
        this.baseMagicNumber += 1;
        this.magicNumber = this.baseMagicNumber;
        initializeDescription();
    }

    @Override
    public AbstractCard makeCopy() {
        return new QuickClaw();
    }
}
