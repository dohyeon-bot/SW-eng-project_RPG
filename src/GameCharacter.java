package swteam1;

public abstract class GameCharacter {
    public static final int BASIC_ATTACK_RATE_PERCENT = 100;
    public static final int ACTION_FAILED = -1;
    private static final int MAX_EFFECTS = 5;

    private String name;
    private int hp;
    private int maxHp;
    private int baseAttack;
    private Skill[] skills = new Skill[0];
    private Effect[] effects = new Effect[MAX_EFFECTS];
    private int effectCount = 0;
    private GameCharacter[] allies = new GameCharacter[0];
    private GameCharacter[] enemies = new GameCharacter[0];
    private int lastExtraDamage = 0;
    private String[] turnEndMessages = new String[0];

    protected GameCharacter(String name, int maxHp, int attack) {
        this.name = name;
        this.maxHp = maxHp;
        this.hp = maxHp;
        this.baseAttack = attack;
    }

    protected void setSkills(Skill[] newSkills) {
        skills = new Skill[newSkills.length];
        for (int i = 0; i < newSkills.length; i++) {
            skills[i] = newSkills[i];
        }
    }

    public boolean isAlive() { return hp > 0; }
    public String getName() { return name; }
    public int getHp() { return hp; }
    public int getMaxHp() { return maxHp; }

    public int getAttack() {
        int bonus = 0;
        for (int i = 0; i < effectCount; i++) {
            bonus += effects[i].getAttackBonusPercent();
        }
        int calculated = baseAttack * (100 + bonus) / 100;
        return Math.max(0, calculated);
    }

    public int getExtraDamagePercent() {
        int sum = 0;
        for (int i = 0; i < effectCount; i++) {
            sum += effects[i].getExtraDamagePercent();
        }
        return Math.max(0, sum);
    }

    private int calculateMainDamage(int ratePercent) {
        if (ratePercent <= 0) {
            return 0;
        }
        int damage = getAttack() * ratePercent / 100;
        return Math.max(0, damage);
    }

    public int calculateAttackDamage(int ratePercent) {
        int baseDamage = calculateMainDamage(ratePercent);
        int extraPercent = getExtraDamagePercent();
        int extraDamage = 0;
        if (extraPercent > 0 && baseDamage > 0) {
            extraDamage = baseDamage * extraPercent / 100;
        }
        return baseDamage + extraDamage;
    }

    public int getBasicActionDamage() {
        return calculateAttackDamage(BASIC_ATTACK_RATE_PERCENT);
    }

    public int takeDamage(int amount) {
        if (amount < 0 || !isAlive()) {
            return 0;
        }
        int actual = Math.min(amount, hp);
        hp = hp - actual;
        return actual;
    }

    public int heal(int amount) {
        if (amount < 0 || !isAlive()) {
            return 0;
        }
        int actual = Math.min(amount, maxHp - hp);
        hp = hp + actual;
        return actual;
    }

    public int attackTarget(GameCharacter target, int ratePercent) {
        lastExtraDamage = 0;
        if (target == null || !target.isAlive()) {
            return 0;
        }
        int actualMain = target.takeDamage(calculateMainDamage(ratePercent));
        int percent = getExtraDamagePercent();
        if (percent > 0 && actualMain > 0) {
            int extraPlan = actualMain * percent / 100;
            if (extraPlan > 0) {
                lastExtraDamage = target.takeDamage(extraPlan);
            }
        }
        return actualMain + lastExtraDamage;
    }

    public int getLastExtraDamage() { return lastExtraDamage; }

    public int basicAction(GameCharacter target) {
        if (!canAct() || target == null || !target.isAlive()) {
            return ACTION_FAILED;
        }
        return attackTarget(target, BASIC_ATTACK_RATE_PERCENT);
    }

    public String getBasicActionName() { return "공격"; }

    public String basicActionMessage(GameCharacter target, int amount) {
        String text = name + "의 공격! " + target.getName() + "에게 " + amount + "의 피해를 입혔다.";
        if (lastExtraDamage > 0) {
            text = text + " (추가 피해 " + lastExtraDamage + " 포함)";
        }
        if (!target.isAlive()) {
            text = text + " " + target.getName() + "은(는) 쓰러졌다.";
        }
        return text;
    }

    public void addEffect(Effect effect) {
        if (effect == null) {
            return;
        }
        for (int i = 0; i < effectCount; i++) {
            if (effects[i].getSource().equals(effect.getSource())) {
                effects[i] = effect;
                return;
            }
        }
        if (effectCount < MAX_EFFECTS) {
            effects[effectCount] = effect;
            effectCount++;
        } else {
            for (int i = 0; i < MAX_EFFECTS - 1; i++) {
                effects[i] = effects[i + 1];
            }
            effects[MAX_EFFECTS - 1] = effect;
        }
    }

    public boolean isFrozen() {
        for (int i = 0; i < effectCount; i++) {
            if (effects[i].isFreeze()) {
                return true;
            }
        }
        return false;
    }

    public boolean canAct() { return isAlive() && !isFrozen(); }

    public String[] getEffectDescriptions() {
        String[] result = new String[effectCount];
        for (int i = 0; i < effectCount; i++) {
            result[i] = effects[i].describe();
        }
        return result;
    }

    public Skill[] getSkills() {
        Skill[] copy = new Skill[skills.length];
        for (int i = 0; i < skills.length; i++) {
            copy[i] = skills[i];
        }
        return copy;
    }

    public Skill getSkill(int index) {
        if (index < 0 || index >= skills.length) {
            return null;
        }
        return skills[index];
    }

    public void bindSkills(GameCharacter[] allies, GameCharacter[] enemies) {
        this.allies = allies != null ? allies : new GameCharacter[0];
        this.enemies = enemies != null ? enemies : new GameCharacter[0];
        for (int i = 0; i < skills.length; i++) {
            if (skills[i] instanceof BaseSkill) {
                ((BaseSkill) skills[i]).bind(this, this.allies, this.enemies);
            }
        }
    }

    public void resetBattleState() {
        for (int i = 0; i < skills.length; i++) {
            if (skills[i] instanceof BaseSkill) {
                ((BaseSkill) skills[i]).resetCooldown();
            }
        }
        for (int i = 0; i < effectCount; i++) {
            effects[i] = null;
        }
        effectCount = 0;
        lastExtraDamage = 0;
        turnEndMessages = new String[0];
    }

    public void connectBattle(GameCharacter[] party, Monster monster) {
        bindSkills(party, new GameCharacter[] { monster });
    }

    protected GameCharacter[] getAllies() { return allies; }
    protected GameCharacter[] getEnemies() { return enemies; }

    public String[] onTurnEnd() {
        for (int i = 0; i < skills.length; i++) {
            skills[i].onTurnEnd();
        }
        String[] messages = new String[MAX_EFFECTS];
        int messageCount = 0;
        int i = 0;
        while (i < effectCount) {
            effects[i].tick();
            if (effects[i].isExpired()) {
                if (isAlive()) {
                    if (effects[i].isFreeze()) {
                        messages[messageCount] = name + "의 빙결이 해제되었다.";
                    } else {
                        messages[messageCount] = name + "의 " + effects[i].getSource() + " 효과가 종료되었다.";
                    }
                    messageCount++;
                }
                for (int j = i; j < effectCount - 1; j++) {
                    effects[j] = effects[j + 1];
                }
                effects[effectCount - 1] = null;
                effectCount--;
            } else {
                i++;
            }
        }
        String[] result = new String[messageCount];
        for (int k = 0; k < messageCount; k++) {
            result[k] = messages[k];
        }
        turnEndMessages = result;
        return result;
    }

    public String[] getTurnEndMessages() {
        String[] copy = new String[turnEndMessages.length];
        for (int i = 0; i < turnEndMessages.length; i++) {
            copy[i] = turnEndMessages[i];
        }
        return copy;
    }

    public static GameCharacter pickRandomAlive(GameCharacter[] group) {
        if (group == null) {
            return null;
        }
        int aliveCount = 0;
        for (int i = 0; i < group.length; i++) {
            if (group[i] != null && group[i].isAlive()) {
                aliveCount++;
            }
        }
        if (aliveCount == 0) {
            return null;
        }
        int pick = (int) (Math.random() * aliveCount);
        for (int i = 0; i < group.length; i++) {
            if (group[i] != null && group[i].isAlive()) {
                if (pick == 0) {
                    return group[i];
                }
                pick--;
            }
        }
        return null;
    }
}
