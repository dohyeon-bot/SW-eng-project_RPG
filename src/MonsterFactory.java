public class MonsterFactory {
    public static final int LAST_STAGE = 5;

    public static Monster create(int stage) {
        if (stage == 1) {
            return new Monster("슬라임", 150, 12, new Skill[0]);
        } else if (stage == 2) {
            return new Monster("고블린", 220, 17, new Skill[0]);
        } else if (stage == 3) {
            return new Monster("오크", 300, 22, new Skill[] {
                new DamageSkill("Smash", TargetType.ENEMY, 3, 150)
            });
        } else if (stage == 4) {
            return new Monster("스켈레톤", 340, 26, new Skill[0]);
        } else if (stage == 5) {
            return new Monster("드래곤", 480, 20, new Skill[] {
                new DamageSkill("Death wing", TargetType.ENEMY, 7, 500),
                new DamageSkill("Breath", TargetType.ENEMY, 3, 300)
            });
        }
        return null;
    }
}
