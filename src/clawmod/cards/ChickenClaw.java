package clawmod.cards;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.animations.VFXAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.actions.common.HealAction;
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
 * 鸡爪 - 机器人(Defect)版爪击，替代原版爪击。
 *
 * 初始伤害3，每次使用所有鸡爪伤害+2。
 * 可多次强化，每次强化-2伤害。
 * 当伤害为负数时，回复自身生命值。
 */
public class ChickenClaw extends AbstractCard {
    public static final String ID = "clawmod:ChickenClaw";
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings(ID);
    private static final String NAME = cardStrings.NAME;
    private static final String DESCRIPTION = cardStrings.DESCRIPTION;
    private static final String[] EXTENDED = cardStrings.EXTENDED_DESCRIPTION;
    private static final String IMG = "blue/attack/claw";

    private static final int COST = 0;
    private static final int BASE_DAMAGE = 3;
    private static final int PER_USE_INCREASE = 2;

    private boolean isHealMode = false;

    public ChickenClaw() {
        super(ID, NAME, IMG, COST, DESCRIPTION, CardType.ATTACK, CardColor.BLUE,
                CardRarity.COMMON, CardTarget.ENEMY);
        this.baseDamage = BASE_DAMAGE;
        this.baseMagicNumber = PER_USE_INCREASE;
        this.magicNumber = this.baseMagicNumber;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        if (isHealMode) {
            // 负伤害模式：回复生命值
            addToBot(new HealAction(p, p, -this.baseDamage));
        } else {
            // 正常伤害模式
            if (m != null) {
                addToBot(new VFXAction(new ClawEffect(m.hb.cX, m.hb.cY,
                        Color.CYAN, Color.WHITE), 0.1f));
            }
            addToBot(new DamageAction(m,
                    new DamageInfo(p, this.damage, this.damageTypeForTurn),
                    AbstractGameAction.AttackEffect.NONE));
        }
        // 所有鸡爪伤害递增
        addToBot(new ClawIncreaseAction(this, this.magicNumber, ChickenClaw.class));
    }

    @Override
    public void applyPowers() {
        if (this.baseDamage < 0) {
            isHealMode = true;
            int healAmount = -this.baseDamage;
            this.damage = healAmount;
            this.rawDescription = EXTENDED[0] + healAmount + EXTENDED[1];
            this.target = CardTarget.SELF;
        } else {
            isHealMode = false;
            super.applyPowers();
            this.rawDescription = DESCRIPTION;
            this.target = CardTarget.ENEMY;
        }
        initializeDescription();
    }

    @Override
    public void calculateCardDamage(AbstractMonster mo) {
        if (this.baseDamage < 0) {
            isHealMode = true;
            int healAmount = -this.baseDamage;
            this.damage = healAmount;
            this.rawDescription = EXTENDED[0] + healAmount + EXTENDED[1];
            this.target = CardTarget.SELF;
        } else {
            isHealMode = false;
            super.calculateCardDamage(mo);
            this.rawDescription = DESCRIPTION;
            this.target = CardTarget.ENEMY;
        }
        initializeDescription();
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
        // 每次强化-2伤害
        this.baseDamage -= 2;
        initializeDescription();
    }

    @Override
    public AbstractCard makeCopy() {
        return new ChickenClaw();
    }
}
