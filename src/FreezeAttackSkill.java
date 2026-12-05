public class FreezeAttackSkill extends BaseSkill {
    private int ratePercent;
    private int freezeTurns;

    public FreezeAttackSkill(String name, int targetType, int cooldown,
                             int ratePercent, int freezeTurns) {
        super(name, targetType, cooldown);
        this.ratePercent = ratePercent;
        this.freezeTurns = freezeTurns;
    }

    @Override
    public int getExpectedDamage() {
        if (caster == null) {
            return 0;
        }
        return caster.calculateAttackDamage(ratePercent);
    }

    @Override
    protected void apply(int targetIndex) {
        GameCharacter target = selectEnemy(targetIndex);
        if (target == null) {
            addMessage("공격할 대상이 없다.");
            return;
        }
        int total = caster.attackTarget(target, ratePercent);
        int extra = caster.getLastExtraDamage();
        String text = caster.getName() + "의 " + getName() + "! "
                + target.getName() + "에게 " + total + "의 피해를 입혔다.";
        if (extra > 0) {
            text = text + " (추가 피해 " + extra + " 포함)";
        }
        addMessage(text);
        if (target.isAlive()) {
            target.addEffect(new Effect(getName(), 0, 0, true, freezeTurns));
            addMessage(target.getName() + "은(는) " + freezeTurns + "턴 동안 빙결되었다.");
        } else {
            addMessage(target.getName() + "은(는) 쓰러졌다.");
        }
    }
}
