public class HealSkill extends BaseSkill {
    private int healPercentOfMax;

    public HealSkill(String name, int targetType, int cooldown, int healPercentOfMax) {
        super(name, targetType, cooldown);
        this.healPercentOfMax = healPercentOfMax;
    }

    @Override
    protected void apply(int targetIndex) {
        addMessage(caster.getName() + "의 " + getName() + "!");
        for (int i = 0; i < allies.length; i++) {
            GameCharacter t = allies[i];
            if (t != null && t.isAlive()) {
                int healed = t.heal(t.getMaxHp() * healPercentOfMax / 100);
                addMessage(t.getName() + "의 HP가 " + healed + " 회복되었다. ("
                        + t.getHp() + "/" + t.getMaxHp() + ")");
            }
        }
    }
}
