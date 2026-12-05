public class Warrior extends GameCharacter {
    public static final int MAX_HP = 160;
    public static final int ATTACK = 18;

    public Warrior() {
        super("전사", MAX_HP, ATTACK);
        setSkills(new Skill[] {
            new DamageSkill("Slash", TargetType.ENEMY, 2, 125),
            new BuffSkill("Infinity", TargetType.SELF, 5, 50, 30, 3)
        });
    }
}
