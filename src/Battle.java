import java.util.ArrayList;
import java.util.Random;

public class Battle {

    private final GameCharacter[] party;
    private final Monster monster;

    private final Random random = new Random();
    private final ArrayList<String> messages = new ArrayList<>();

    private int turn = 1;
    private int currentIndex = 0;

    public Battle(GameCharacter[] party, Monster monster) {
        // 배열은 복사하되, 안에 들어 있는 캐릭터 객체는 공유한다.
        this.party = party.clone();
        this.monster = monster;

        // 각 캐릭터의 스킬에 현재 전투 정보를 연결한다.
        for (GameCharacter member : this.party) {
            member.connectBattle(this.party, monster);
        }

        monster.connectBattle(this.party, monster);

        // 첫 번째로 행동할 캐릭터를 결정한다.
        prepareNextActor();
    }

    // 현재 턴, 행동자, 아군과 몬스터의 상태를 반환한다.
    public String[] getStatus() {
        ArrayList<String> status = new ArrayList<>();

        status.add("");
        status.add("--------------- 파티 ---------------");

        for (int i = 0; i < party.length; i++) {
            status.add(formatStatus(party[i]));
        }

        status.add("");
        status.add("-------------- 몬스터 --------------");
        status.add(formatStatus(monster));

        status.add("");
        status.add("[몬스터 스킬]");
        status.add("기본 공격 (데미지: "
                + monster.getBasicActionDamage() + ")");

        // 기본 공격 다음에 백엔드가 제공한 스킬 순서대로 표시한다.
        for (Skill skill : monster.getSkills()) {
            status.add(formatSkill(skill));
        }

        if (isFinished()) {
            status.add("");
            status.add("전투가 종료되었습니다.");
        }

        return status.toArray(new String[0]);
    }

    // 현재 행동자의 기본 행동과 스킬 정보를 반환한다.
    public String[] getActions() {
        if (isFinished()) {
            return new String[0];
        }

        GameCharacter actor = party[currentIndex];
        Skill[] skills = actor.getSkills();

        String basicName =
                actor instanceof Healer ? "기본 회복" : "기본 공격";

        // 실제 계산과 정수 변환은 백엔드의 조회 메서드에서 처리한다.
        if (!(actor instanceof Healer)) {
            basicName += " (데미지: " + actor.getBasicActionDamage() + ")";
        }

        return new String[]{
            GameService.ACTION_BASIC + ": " + basicName,
            formatSkill(GameService.ACTION_SKILL, skills[0]),
            formatSkill(GameService.ACTION_ULTIMATE, skills[1])
        };
    }

    public int getTurn() {
        return turn;
    }

    public int getCurrentActorIndex() {
        return isFinished() ? -1 : currentIndex;
    }

    // 현재 아군의 행동을 실행한다.
    public boolean act(int action, int targetIndex) {
        messages.clear();

        if (isFinished()) {
            messages.add("이미 종료된 전투입니다.");
            return false;
        }

        GameCharacter actor = party[currentIndex];
        boolean success;

        if (action == GameService.ACTION_BASIC) {
            success = executeBasicAction(actor, targetIndex);

        } else if (action == GameService.ACTION_SKILL
                || action == GameService.ACTION_ULTIMATE) {
            success = executeSkill(actor, action, targetIndex);

        } else {
            messages.add("잘못된 행동 번호입니다.");
            return false;
        }

        // 실패했다면 행동 순서를 유지한다.
        if (!success) {
            return false;
        }

        // 행동 직후 승패를 확인한다.
        if (isFinished()) {
            currentIndex = -1;
            return true;
        }

        currentIndex++;

        // 다음 아군을 찾거나, 몬스터 행동과 턴 종료를 진행한다.
        prepareNextActor();

        return true;
    }

    // 직전 요청에서 발생한 메시지들을 반환한다.
    public String[] getMessages() {
        return messages.toArray(new String[0]);
    }

    // 몬스터가 사망했다면 승리한 것이다.
    public boolean isVictory() {
        return !monster.isAlive();
    }

    // 생존한 아군이 없다면 패배한 것이다.
    public boolean isDefeat() {
        for (GameCharacter member : party) {
            if (member.isAlive()) {
                return false;
            }
        }

        return true;
    }

    private boolean isFinished() {
        return isVictory() || isDefeat();
    }

    // 기본 공격 또는 기본 회복을 실행한다.
    private boolean executeBasicAction(
            GameCharacter actor, int targetIndex) {

        GameCharacter target;

        if (actor instanceof Healer) {
            // 힐러는 사용자가 지정한 아군을 회복한다.
            if (targetIndex < 0 || targetIndex >= party.length) {
                messages.add("올바른 아군 위치를 선택하세요.");
                return false;
            }

            target = party[targetIndex];

            if (!target.isAlive()) {
                messages.add("사망한 아군은 회복할 수 없습니다.");
                return false;
            }

        } else {
            // 공격 대상은 현재 몬스터로 자동 지정한다.
            if (targetIndex != GameService.TARGET_AUTO) {
                messages.add("기본 공격의 대상은 자동으로 결정됩니다.");
                return false;
            }

            target = monster;
        }

        // 실제 피해와 회복 계산은 캐릭터 클래스에서 처리한다.
        int amount = actor.basicAction(target);

        String result =
                actor instanceof Healer ? "회복량: " : "피해량: ";

        messages.add(actor.getName() + " → " + target.getName()
                + ", " + result + amount);

        if (!target.isAlive()) {
            messages.add(target.getName() + " 사망");
        }

        return true;
    }

    // 일반 스킬 또는 궁극기를 실행한다.
    private boolean executeSkill(
            GameCharacter actor, int action, int targetIndex) {

        if (targetIndex != GameService.TARGET_AUTO) {
            messages.add("현재 스킬의 대상은 자동으로 결정됩니다.");
            return false;
        }

        int skillIndex =
                action == GameService.ACTION_SKILL ? 0 : 1;

        Skill skill = actor.getSkills()[skillIndex];

        // 스킬 객체가 사용 조건을 검사하고 효과를 적용한다.
        boolean success = skill.use(GameService.TARGET_AUTO);

        addMessages(skill.getMessages());

        return success;
    }

    // 다음으로 행동할 아군을 찾는다.
    private void prepareNextActor() {
        while (!isFinished()) {

            while (currentIndex < party.length) {
                GameCharacter member = party[currentIndex];

                if (!member.isAlive()) {
                    currentIndex++;
                    continue;
                }

                if (member.isFrozen()) {
                    messages.add(member.getName()
                            + "은(는) 빙결로 행동을 건너뜁니다.");

                    currentIndex++;
                    continue;
                }

                // 행동 가능한 아군을 찾았으므로 사용자 입력을 기다린다.
                return;
            }

            // 모든 아군의 행동이 끝났으면 몬스터가 행동한다.
            executeMonsterAction();

            if (isFinished()) {
                break;
            }

            endTurn();

            if (isFinished()) {
                break;
            }

            turn++;
            currentIndex = 0;
        }

        currentIndex = -1;
    }

    private void executeMonsterAction() {
        messages.add("[몬스터 행동]");

        if (monster.isFrozen()) {
            messages.add(monster.getName()
                    + "은(는) 빙결 상태입니다.");
            return;
        }

        GameCharacter target = chooseRandomTarget();

        // 무작위로 고른 대상을 몬스터의 스킬에도 연결한다.
        monster.setTarget(target);

        // 몬스터가 우선순위에 따라 사용할 스킬을 선택한다.
        Skill skill = monster.selectSkill();

        if (skill != null) {
            boolean success =
                    skill.use(GameService.TARGET_AUTO);

            addMessages(skill.getMessages());

            if (success) {
                return;
            }
        }

        // 사용할 수 있는 스킬이 없으면 기본 공격한다.
        int damage = monster.basicAction(target);

        messages.add(monster.getName() + " → " + target.getName()
                + ", 피해량: " + damage);

        if (!target.isAlive()) {
            messages.add(target.getName() + " 사망");
        }
    }

    // 생존한 아군 중 한 명을 무작위로 선택한다.
    private GameCharacter chooseRandomTarget() {
        ArrayList<GameCharacter> aliveMembers = new ArrayList<>();

        for (GameCharacter member : party) {
            if (member.isAlive()) {
                aliveMembers.add(member);
            }
        }

        int index = random.nextInt(aliveMembers.size());

        return aliveMembers.get(index);
    }

    // 모든 전투 참여자의 턴 종료 처리를 진행한다.
    private void endTurn() {
        for (GameCharacter member : party) {
            member.onTurnEnd();
            addTurnEndMessages(member.getTurnEndMessages());
        }

        monster.onTurnEnd();
        addTurnEndMessages(monster.getTurnEndMessages());

        // 스킬의 onTurnEnd()는 캐릭터 내부에서 호출한다.
        // 여기서 직접 호출하면 쿨타임이 중복으로 감소한다.
    }

    private String formatStatus(GameCharacter character) {
        return character.getName()
                + " | HP: " + character.getHp()
                + "/" + character.getMaxHp()
                + " | 공격력: " + character.getAttack();
    }

    private String formatSkill(int action, Skill skill) {
        return action + ": " + formatSkill(skill);
    }

    private String formatSkill(Skill skill) {
        String details = "남은 쿨타임: " + skill.getRemainingCooldown();

        // 0 데미지의 공격도 표시하며, 강화·회복 스킬은 제외한다.
        if (skill instanceof DamageSkill || skill instanceof FreezeAttackSkill) {
            details = "데미지: " + skill.getExpectedDamage() + " / " + details;
        }

        return skill.getName() + " (" + details + ")";
    }

    private void addTurnEndMessages(String[] newMessages) {
        for (String message : newMessages) {
            // 빙결 해제 안내만 숨기고 다른 효과의 만료 안내는 유지한다.
            if (message.contains("빙결") && message.contains("해제")) {
                continue;
            }
            messages.add(message);
        }
    }

    private void addMessages(String[] newMessages) {
        for (String message : newMessages) {
            messages.add(message);
        }
    }
}
