public class Healer extends GameCharacter {
    public static final int MAX_HP = 110;
    public static final int ATTACK = 10;
    public static final int HEAL_RATE_PERCENT = 300;

    public Healer() {
        super("힐러", MAX_HP, ATTACK);
        setSkills(new Skill[] {
            new BuffSkill("Bless", TargetType.ALLIES, 3, 30, 0, 3),
            new HealSkill("Pray", TargetType.ALLIES, 7, 100)
        });
    }

    @Override
    public int basicAction(GameCharacter target) {
        if (!canAct() || target == null || !target.isAlive()) {
            return ACTION_FAILED;
        }
        return target.heal(getAttack() * HEAL_RATE_PERCENT / 100);
    }

    @Override
    public int getBasicActionDamage() {
        return 0;
    }

    @Override
    public String getBasicActionName() { return "회복"; }

    @Override
    public String basicActionMessage(GameCharacter target, int amount) {
        return getName() + "의 회복! " + target.getName() + "의 HP가 " + amount + " 회복되었다. ("
                + target.getHp() + "/" + target.getMaxHp() + ")";
    }
}
