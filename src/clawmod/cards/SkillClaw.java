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
 * 技爪 - 战士(Ironclad)版爪击。
 *
 * 初始伤害3，每次使用所有技爪伤害+2。
 * 可多次强化：每次强化+1伤害，第偶数次强化+1攻击次数。
 */
public class SkillClaw extends AbstractCard {
    public static final String ID = "clawmod:SkillClaw";
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings(ID);
    private static final String NAME = cardStrings.NAME;
    private static final String DESCRIPTION = cardStrings.DESCRIPTION;
    private static final String IMG = "blue/attack/claw";

    private static final int COST = 0;
    private static final int BASE_DAMAGE = 3;
    private static final int PER_USE_INCREASE = 2;

    public SkillClaw() {
        super(ID, NAME, IMG, COST, DESCRIPTION, CardType.ATTACK, CardColor.RED,
                CardRarity.COMMON, CardTarget.ENEMY);
        this.baseDamage = BASE_DAMAGE;
        this.baseMagicNumber = PER_USE_INCREASE;
        this.magicNumber = this.baseMagicNumber;
    }

    private int getHitCount() {
        return 1 + this.timesUpgraded / 2;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        int hits = getHitCount();
        for (int i = 0; i < hits; i++) {
            if (m != null) {
                addToBot(new VFXAction(new ClawEffect(m.hb.cX, m.hb.cY,
                        Color.RED, Color.WHITE), 0.1f));
            }
            addToBot(new DamageAction(m,
                    new DamageInfo(p, this.damage, this.damageTypeForTurn),
                    AbstractGameAction.AttackEffect.NONE));
        }
        // 所有技爪伤害递增
        addToBot(new ClawIncreaseAction(this, this.magicNumber, SkillClaw.class));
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
        // 每次强化+1伤害
        this.baseDamage += 1;
        // 第偶数次强化+1攻击次数（通过getHitCount()自动计算）
        this.rawDescription = buildDescription();
        initializeDescription();
    }

    private String buildDescription() {
        int hits = getHitCount();
        if (hits > 1) {
            return cardStrings.EXTENDED_DESCRIPTION[0] + hits + cardStrings.EXTENDED_DESCRIPTION[1];
        }
        return DESCRIPTION;
    }

    @Override
    public void applyPowers() {
        super.applyPowers();
        this.rawDescription = buildDescription();
        initializeDescription();
    }

    @Override
    public AbstractCard makeCopy() {
        return new SkillClaw();
    }
}
