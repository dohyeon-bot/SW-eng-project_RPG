public interface Skill {
    String getName();

    int getTargetType();

    int getRemainingCooldown();

    boolean canUse(int targetIndex);

    boolean use(int targetIndex);

    void onTurnEnd();

    String[] getMessages();

    int getExpectedDamage();
}
