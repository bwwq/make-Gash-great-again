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
 * 祭爪 - 观者(Watcher)版爪击。
 *
 * 初始伤害4，每次使用所有祭爪伤害+1。
 * 第一次强化获得 保留 词条。
 * 每保留一回合伤害+3（此数值每次强化+2）。
 */
public class RitualClaw extends AbstractCard {
    public static final String ID = "clawmod:RitualClaw";
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings(ID);
    private static final String NAME = cardStrings.NAME;
    private static final String DESCRIPTION = cardStrings.DESCRIPTION;
    private static final String IMG = "blue/attack/claw";

    private static final int COST = 0;
    private static final int BASE_DAMAGE = 4;
    private static final int PER_USE_INCREASE = 1;
    private static final int BASE_RETAIN_BONUS = 3;
    private static final int RETAIN_BONUS_PER_UPGRADE = 2;

    private int retainDamageBonus = 0;

    public RitualClaw() {
        super(ID, NAME, IMG, COST, DESCRIPTION, CardType.ATTACK, CardColor.PURPLE,
                CardRarity.COMMON, CardTarget.ENEMY);
        this.baseDamage = BASE_DAMAGE;
        this.baseMagicNumber = PER_USE_INCREASE;
        this.magicNumber = this.baseMagicNumber;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        if (m != null) {
            addToBot(new VFXAction(new ClawEffect(m.hb.cX, m.hb.cY,
                    Color.PURPLE, Color.WHITE), 0.1f));
        }
        addToBot(new DamageAction(m,
                new DamageInfo(p, this.damage, this.damageTypeForTurn),
                AbstractGameAction.AttackEffect.NONE));
        // 所有祭爪伤害递增
        addToBot(new ClawIncreaseAction(this, this.magicNumber, RitualClaw.class));
        // 打出后重置保留加成
        this.baseDamage -= retainDamageBonus;
        retainDamageBonus = 0;
    }

    @Override
    public void onRetained() {
        if (this.timesUpgraded >= 1) {
            int bonus = BASE_RETAIN_BONUS + RETAIN_BONUS_PER_UPGRADE * (this.timesUpgraded - 1);
            retainDamageBonus += bonus;
            this.baseDamage += bonus;
            this.applyPowers();
            this.superFlash();
        }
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
        if (this.timesUpgraded == 1) {
            this.selfRetain = true;
        }
        this.rawDescription = buildDescription();
        initializeDescription();
    }

    private String buildDescription() {
        if (this.timesUpgraded >= 1) {
            int retainBonus = BASE_RETAIN_BONUS + RETAIN_BONUS_PER_UPGRADE * (this.timesUpgraded - 1);
            return cardStrings.EXTENDED_DESCRIPTION[0] + retainBonus + cardStrings.EXTENDED_DESCRIPTION[1];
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
        return new RitualClaw();
    }
}
