public class Effect {
    private String source;
    private int attackBonusPercent;
    private int extraDamagePercent;
    private boolean freeze;
    private int remainingTurns;

    public Effect(String source, int attackBonusPercent, int extraDamagePercent,
                  boolean freeze, int duration) {
        this.source = source;
        this.attackBonusPercent = attackBonusPercent;
        this.extraDamagePercent = extraDamagePercent;
        this.freeze = freeze;
        this.remainingTurns = duration;
    }

    public String getSource() { return source; }
    public int getAttackBonusPercent() { return attackBonusPercent; }
    public int getExtraDamagePercent() { return extraDamagePercent; }
    public boolean isFreeze() { return freeze; }
    public int getRemainingTurns() { return remainingTurns; }
    public boolean isExpired() { return remainingTurns <= 0; }

    public void tick() {
        if (remainingTurns > 0) {
            remainingTurns--;
        }
    }

    public String describe() {
        if (freeze) {
            return "빙결(남은 " + remainingTurns + "턴)";
        }
        String text = source + "(";
        if (attackBonusPercent != 0) {
            text = text + "공격력 +" + attackBonusPercent + "%, ";
        }
        if (extraDamagePercent != 0) {
            text = text + "추가 피해 " + extraDamagePercent + "%, ";
        }
        return text + "남은 " + remainingTurns + "턴)";
    }
}
