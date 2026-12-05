public interface GameService {
	
	// 직업 코드 (상수)
    int JOB_WARRIOR = 1;
    int JOB_MAGE = 2;
    int JOB_HEALER = 3;
	
	// 행동 코드 (상수)
	int ACTION_BASIC = 0;
	int ACTION_SKILL = 1;
	int ACTION_ULTIMATE = 2;
	
	// 게임 상태 코드 (상수)
	int STATUS_READY = 0;
	int STATUS_BATTLE = 1;
	int STATUS_STAGE_CLEAR = 2;
	int STATUS_DEFEAT = 3;
	int STATUS_VICTORY = 4;
	
	// 자동 대상 지정 (상수)
	int TARGET_AUTO = -1;
	
	// 직업 입력 순서대로 파티 구성 후 게임 시작
	boolean startGame(int[] jobOrder);
	
	// 현재 스테이지, 턴, 행동자와 캐릭터 상태 조회
	String[] getStatus();
	
	// 현재 행동자의 행동 목록과 쿨타임 조회
	String[] getActions();

	// 현재 행동자의 파티 인덱스 조회, 행동자가 없으면 -1
	int getCurrentActorIndex();
	
	// 현재 행동자의 행동 실행
	boolean act(int action, int targetIndex);
	
	// 직전 요청의 실행 결과, 또는 실패 사유 조회
	String[] getMessages();
	
	// 현재 게임 상태 코드 조회
	int getGameStatus();
	
	// 스테이지 클리어 후 다음 스테이지 시작
	boolean nextStage();

}
