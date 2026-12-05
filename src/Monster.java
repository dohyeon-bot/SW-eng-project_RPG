public class Monster extends GameCharacter {
    public Monster(String name, int maxHp, int attack, Skill[] skills) {
        super(name, maxHp, attack);
        setSkills(skills);
    }

    public Skill chooseSkill() {
        Skill[] list = getSkills();

        int usableCount = 0;
        for (int i = 0; i < list.length; i++) {
            if (list[i] != null && list[i].canUse(TargetType.AUTO)) {
                usableCount++;
            }
        }
        if (usableCount == 0) {
            return null;
        }

        int pick = (int) (Math.random() * usableCount);
        for (int i = 0; i < list.length; i++) {
            if (list[i] != null && list[i].canUse(TargetType.AUTO)) {
                if (pick == 0) {
                    return list[i];
                }
                pick--;
            }
        }
        return null;
    }

    public String[] takeTurn() {
        if (!isAlive()) {
            return new String[0];
        }
        if (isFrozen()) {
            return new String[] { getName() + "은(는) 빙결되어 행동할 수 없다." };
        }
        Skill skill = chooseSkill();
        if (skill != null && skill.use(TargetType.AUTO)) {
            return skill.getMessages();
        }
        GameCharacter target = pickRandomAlive(getEnemies());
        if (target == null) {
            return new String[0];
        }
        int amount = basicAction(target);
        return new String[] { basicActionMessage(target, amount) };
    }
}
