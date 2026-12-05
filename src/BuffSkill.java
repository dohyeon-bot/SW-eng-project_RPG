public class BuffSkill extends BaseSkill {
    private int attackBonusPercent;
    private int extraDamagePercent;
    private int duration;

    public BuffSkill(String name, int targetType, int cooldown,
                     int attackBonusPercent, int extraDamagePercent, int duration) {
        super(name, targetType, cooldown);
        this.attackBonusPercent = attackBonusPercent;
        this.extraDamagePercent = extraDamagePercent;
        this.duration = duration;
    }

    @Override
    protected void apply(int targetIndex) {
        String who;
        if (getTargetType() == TargetType.SELF) {
            caster.addEffect(new Effect(getName(), attackBonusPercent, extraDamagePercent, false, duration));
            who = caster.getName() + "의";
        } else {
            for (int i = 0; i < allies.length; i++) {
                if (allies[i] != null && allies[i].isAlive()) {
                    allies[i].addEffect(new Effect(getName(), attackBonusPercent, extraDamagePercent, false, duration));
                }
            }
            who = "파티 전체의";
        }
        String text = caster.getName() + "의 " + getName() + "! " + who + " 공격력이 "
                + duration + "턴 동안 " + attackBonusPercent + "% 증가했다.";
        if (extraDamagePercent > 0) {
            text = text + " (공격 시 피해량의 " + extraDamagePercent + "% 추가 피해)";
        }
        addMessage(text);
    }
}
