public class Mage extends GameCharacter {
    public static final int MAX_HP = 100;
    public static final int ATTACK = 22;

    public Mage() {
        super("마법사", MAX_HP, ATTACK);
        setSkills(new Skill[] {
            new DamageSkill("Fireball", TargetType.ENEMY, 3, 130),
            new FreezeAttackSkill("Glacial spear", TargetType.ENEMY, 6, 250, 1)
        });
    }
}
