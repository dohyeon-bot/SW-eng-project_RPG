public class Game implements GameService {
	
	private GameCharacter[] party;
	private Dungeon dungeon;
	private Battle battle;
	
	private int gameStatus = STATUS_READY;
	private String[] messages = new String[0];
	
	@Override
	public boolean startGame(int[] jobOrder) {
		// 요청할 때마다 메시지 구성
		messages = new String[0];
		// 오류 처리
		if (gameStatus != STATUS_READY) {
			messages = new String[] {"이미 시작한 게임입니다"};
			return false;
		}
		// 파티 구성
		if (!isValidJobOrder(jobOrder)) {
			messages = new String[] {
					"전사(1), 마법사(2), 힐러(3)로 파티를 구성하세요."
			};
			return false;
		}
		
		// 입력 검증이 끝난 후 게임 객체 생성
		party = createParty(jobOrder);
		dungeon = new Dungeon();
		battle = new Battle(party, dungeon.createMonster());
		
		gameStatus = STATUS_BATTLE;
		messages = new String[] {"1 스테이지 전투 시작"};

		for (String message : battle.getMessages()) {
			appendMessage(message);
		}
		updateGameStatus();

		return true;
	}
	
	@Override
	public String[] getStatus() {
		if (gameStatus == STATUS_READY) {
			return new String[] {"게임 시작 전입니다."};
		}
		
		String[] battleStatus = battle.getStatus();
		String[] status = new String[battleStatus.length + 3];
		
		status[0] = "========================================";
		status[1] = "          STAGE " + dungeon.getStage()
				+ " | TURN " + battle.getTurn();
		status[2] = "========================================";
		
		for (int i = 0; i < battleStatus.length; i++) {
			status[i + 3] = battleStatus[i];
		}
		
		return status;
	}
	
	@Override
	public String[] getActions() {
		if (gameStatus != STATUS_BATTLE) {
			return new String[0];
		}
		
		return battle.getActions().clone();
	}
	
	@Override
	public int getCurrentActorIndex() {
		if (gameStatus != STATUS_BATTLE) {
			return -1;
		}
		return battle.getCurrentActorIndex();
	}

	@Override
	public boolean act(int action, int targetIndex) {
		messages = new String[0];
		
		if (gameStatus != STATUS_BATTLE) {
			messages = new String[] {"전투 중에만 행동할 수 있습니다."};
			return false;
		}
		
		// 행동 검증과 실제 전투 진행은 Battle 클래스가 담당함
		boolean success = battle.act(action, targetIndex);
		
		// 실패한 경우 실패 사유 받아옴
		messages = battle.getMessages().clone();
		
		if (!success) {
			return false;
		}
		
		updateGameStatus();
		return true;
	}
	
	@Override
	public String[] getMessages() {
		return messages.clone();
	}
	
	@Override
	public int getGameStatus() {
		return gameStatus;
	}
	
	@Override
	public boolean nextStage() {
		messages = new String[0];
		
		if (gameStatus != STATUS_STAGE_CLEAR) {
			messages = new String[] {
					"스테이지에서 승리한 뒤 이동할 수 있습니다."
			};
			return false;
		}
		
		if (!dungeon.hasNextStage()) {
			messages = new String[] {"다음 스테이지가 없습니다."};
			return false;
		}
		dungeon.nextStage();
		
		// 기존 파티를 유지하고 새로운 전투 생성
		battle = new Battle(party, dungeon.createMonster());
		
		gameStatus = STATUS_BATTLE;
		messages = new String[] {
				dungeon.getStage() + " 스테이지 전투 시작"
		};

		for (String message : battle.getMessages()) {
			appendMessage(message);
		}
		updateGameStatus();
		
		return true;
	}
	
	private boolean isValidJobOrder(int[] jobOrder) {
        if (jobOrder == null || jobOrder.length != 3) {
            return false;
        }

        boolean[] selected = new boolean[4];

        for (int job : jobOrder) {
            if (job < JOB_WARRIOR || job > JOB_HEALER) {
                return false;
            }

            if (selected[job]) {
                return false;
            }

            selected[job] = true;
        }

        return true;
    }
	
	 private GameCharacter[] createParty(int[] jobOrder) {
	        GameCharacter[] newParty = new GameCharacter[3];

	        for (int i = 0; i < jobOrder.length; i++) {
	            switch (jobOrder[i]) {
	                case JOB_WARRIOR:
	                    newParty[i] = new Warrior();
	                    break;

	                case JOB_MAGE:
	                    newParty[i] = new Mage();
	                    break;

	                case JOB_HEALER:
	                    newParty[i] = new Healer();
	                    break;
	            }
	        }

	        return newParty;
	    }
	 
	 private void updateGameStatus() {
	        if (battle.isDefeat()) {
	            gameStatus = STATUS_DEFEAT;
	            appendMessage("파티가 전멸했습니다. 게임에서 패배했습니다.");
	        } else if (battle.isVictory()) {
	            if (dungeon.hasNextStage()) {
	                gameStatus = STATUS_STAGE_CLEAR;
	                appendMessage("스테이지에서 승리했습니다.");
	            } else {
	                gameStatus = STATUS_VICTORY;
	                appendMessage("모든 스테이지를 클리어했습니다!");
	            }
	        }
	    }
	 
	 private void appendMessage(String message) {
	        String[] newMessages = new String[messages.length + 1];

	        for (int i = 0; i < messages.length; i++) {
	            newMessages[i] = messages[i];
	        }

	        newMessages[messages.length] = message;
	        messages = newMessages;
	    }

}
