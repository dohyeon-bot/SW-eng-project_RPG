public class DamageSkill extends BaseSkill {
    private int ratePercent;

    public DamageSkill(String name, int targetType, int cooldown, int ratePercent) {
        super(name, targetType, cooldown);
        this.ratePercent = ratePercent;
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
        if (!target.isAlive()) {
            addMessage(target.getName() + "은(는) 쓰러졌다.");
        }
    }
}
