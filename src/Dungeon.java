public class Dungeon {

    private static final int FIRST_STAGE = 1;
    private static final int LAST_STAGE = 5;

    private int stage;

    public Dungeon() {
        stage = FIRST_STAGE;
    }

    // 현재 스테이지 번호 반환
    public int getStage() {
        return stage;
    }

    // 현재 스테이지에 해당하는 몬스터 생성
    public Monster createMonster() {
        return new Monster(stage);
    }

    // 다음 스테이지 존재 여부 확인
    public boolean hasNextStage() {
        return stage < LAST_STAGE;
    }

    // 다음 스테이지로 이동
    public void nextStage() {
        if (hasNextStage()) {
            stage++;
        }
    }
}
