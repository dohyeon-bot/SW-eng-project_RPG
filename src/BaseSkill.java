package swteam1;

public abstract class BaseSkill implements Skill {
    private static final int MAX_MESSAGES = 10;

    private String name;
    private int targetType;
    private int cooldown;
    private int remainingCooldown = 0;

    protected GameCharacter caster;
    protected GameCharacter[] allies = new GameCharacter[0];
    protected GameCharacter[] enemies = new GameCharacter[0];

    private String[] messages = new String[MAX_MESSAGES];
    private int messageCount = 0;

    protected BaseSkill(String name, int targetType, int cooldown) {
        this.name = name;
        this.targetType = targetType;
        this.cooldown = cooldown;
    }

    @Override public String getName() { return name; }
    @Override public int getTargetType() { return targetType; }
    @Override public int getRemainingCooldown() { return remainingCooldown; }

    @Override
    public int getExpectedDamage() {
        return 0;
    }

    public void bind(GameCharacter caster, GameCharacter[] allies, GameCharacter[] enemies) {
        this.caster = caster;
        this.allies = allies != null ? allies : new GameCharacter[0];
        this.enemies = enemies != null ? enemies : new GameCharacter[0];
    }

    @Override
    public boolean canUse(int targetIndex) {
        return checkFailure(targetIndex) == null;
    }

    @Override
    public boolean use(int targetIndex) {
        messageCount = 0;
        String failure = checkFailure(targetIndex);
        if (failure != null) {
            addMessage(failure);
            return false;
        }
        apply(targetIndex);
        remainingCooldown = cooldown;
        return true;
    }

    public void resetCooldown() {
        remainingCooldown = 0;
    }

    @Override
    public void onTurnEnd() {
        if (remainingCooldown > 0) {
            remainingCooldown--;
        }
    }

    @Override
    public String[] getMessages() {
        String[] copy = new String[messageCount];
        for (int i = 0; i < messageCount; i++) {
            copy[i] = messages[i];
        }
        return copy;
    }

    protected String checkFailure(int targetIndex) {
        if (caster == null) {
            return name + ": 시전자가 연결되지 않았다.";
        }
        if (!caster.isAlive()) {
            return caster.getName() + "은(는) 쓰러져서 스킬을 사용할 수 없다.";
        }
        if (remainingCooldown > 0) {
            return name + "은(는) 쿨타임이 " + remainingCooldown + "턴 남았다.";
        }
        if (targetType == TargetType.ENEMY) {
            if (targetIndex >= 0) {
                if (targetIndex >= enemies.length || enemies[targetIndex] == null
                        || !enemies[targetIndex].isAlive()) {
                    return "공격할 수 없는 대상이다.";
                }
            } else if (!hasAlive(enemies)) {
                return "공격할 대상이 없다.";
            }
        } else if (targetType == TargetType.ALLIES) {
            if (!hasAlive(allies)) {
                return "효과를 받을 생존 아군이 없다.";
            }
        }
        return null;
    }

    protected abstract void apply(int targetIndex);

    protected void addMessage(String message) {
        if (messageCount < MAX_MESSAGES) {
            messages[messageCount] = message;
            messageCount++;
        }
    }

    protected GameCharacter selectEnemy(int targetIndex) {
        if (targetIndex >= 0) {
            if (targetIndex >= enemies.length || enemies[targetIndex] == null
                    || !enemies[targetIndex].isAlive()) {
                return null;
            }
            return enemies[targetIndex];
        }
        return GameCharacter.pickRandomAlive(enemies);
    }

    private boolean hasAlive(GameCharacter[] group) {
        if (group == null) {
            return false;
        }
        for (int i = 0; i < group.length; i++) {
            if (group[i] != null && group[i].isAlive()) {
                return true;
            }
        }
        return false;
    }
}
