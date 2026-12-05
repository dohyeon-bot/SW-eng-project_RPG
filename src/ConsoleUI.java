import java.util.NoSuchElementException;
import java.util.Scanner;

public class ConsoleUI {

    private final GameService service;
    private final Scanner scanner = new Scanner(System.in);
    private int[] jobOrder;

    public ConsoleUI(GameService service) {
        this.service = service;
    }

    public void run() {
        System.out.println("===== 턴제 RPG =====");

        try {
            while (true) {
                int status = service.getGameStatus();

                switch (status) {
                    case GameService.STATUS_READY:
                        startGame();
                        break;

                    case GameService.STATUS_BATTLE:
                        playAction();
                        break;

                    case GameService.STATUS_STAGE_CLEAR:
                        drawGameScreen();

                        System.out.println("1: 다음 스테이지");
                        System.out.println("0: 게임 종료");

                        if (readInt("선택: ", 0, 1) == 0) {
                            System.out.println("게임을 종료합니다.");
                            return;
                        }

                        service.nextStage();
                        break;

                    case GameService.STATUS_DEFEAT:
                        drawGameScreen();
                        System.out.println("게임에서 패배했습니다.");
                        return;

                    case GameService.STATUS_VICTORY:
                        drawGameScreen();
                        System.out.println("모든 스테이지를 클리어했습니다!");
                        return;

                    default:
                        System.out.println("알 수 없는 게임 상태입니다.");
                        return;
                }
            }
        } catch (NoSuchElementException e) {
            System.out.println("\n입력이 종료되어 게임을 마칩니다.");
        }
    }

    private void startGame() {
        System.out.println("\n===== 파티 구성 =====");
        System.out.println("1: 전사");
        System.out.println("2: 마법사");
        System.out.println("3: 힐러");
        System.out.println("직업을 하나씩 선택하세요.");
        System.out.println("입력한 순서대로 전투에서 행동합니다.");

        int[] selectedJobs = new int[3];

        for (int i = 0; i < selectedJobs.length; i++) {
            selectedJobs[i] = readInt(
                    (i + 1) + "번째 파티원: ", 1, 3);
        }

        if (service.startGame(selectedJobs)) {
            jobOrder = selectedJobs.clone();
        } else {
            printLines(service.getMessages());
        }
    }

    private void playAction() {
        drawGameScreen();

        int actorIndex = service.getCurrentActorIndex();
        System.out.println("\n[현재 행동: "
                + getJobName(jobOrder[actorIndex]) + "]");
        printLines(service.getActions());
        int action = readInt("행동 번호: ",
                GameService.ACTION_BASIC, GameService.ACTION_ULTIMATE);

        int targetIndex = GameService.TARGET_AUTO;

        if (action == GameService.ACTION_BASIC
                && jobOrder[actorIndex] == GameService.JOB_HEALER) {
            targetIndex = readHealTarget();
        }

        service.act(action, targetIndex);

    }

    // 요청 결과는 다음 화면의 최신 상태 아래에 함께 표시한다.
    private void drawGameScreen() {
        clearScreen();
        printLines(service.getStatus());

        String[] messages = service.getMessages();
        if (messages.length > 0) {
            System.out.println("\n[직전 행동]");
            for (String message : messages) {
                // 추가 피해는 총 데미지에 포함하고, 괄호 안내만 화면에서 숨긴다.
                System.out.println(message.replaceAll(
                        "\\s*\\(추가 피해 \\d+%? 포함\\)", ""));
            }
        }

        System.out.println();
    }

    private void clearScreen() {
        String terminal = System.getenv("TERM");
        boolean supportsClear = System.console() != null
                && (System.getenv("WT_SESSION") != null
                    || (terminal != null && !terminal.equals("dumb")));

        if (supportsClear) {
            // ANSI 화면 지우기 및 커서를 왼쪽 위로 이동한다.
            System.out.print("\033[2J\033[H");
            System.out.flush();
        } else {
            // Eclipse 등에서는 제어 문자 대신 새 화면을 구분한다.
            System.out.println();
        }
    }

    private int readHealTarget() {
        System.out.println("\n===== 회복 대상 선택 =====");

        for (int i = 0; i < jobOrder.length; i++) {
            System.out.println(i + ": " + getJobName(jobOrder[i]) + " 회복");
        }

        return readInt("대상 번호: ", 0, jobOrder.length - 1);
    }

    private String getJobName(int job) {
        switch (job) {
            case GameService.JOB_WARRIOR:
                return "전사";
            case GameService.JOB_MAGE:
                return "마법사";
            case GameService.JOB_HEALER:
                return "힐러";
            default:
                throw new IllegalArgumentException("잘못된 직업 코드: " + job);
        }
    }

    private int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);

            String input = scanner.nextLine().trim();

            try {
                int value = Integer.parseInt(input);

                if (value >= min && value <= max) {
                    return value;
                }

                System.out.println(
                        min + "~" + max + " 사이의 번호를 입력하세요.");

            } catch (NumberFormatException e) {
                System.out.println("정수를 입력하세요.");
            }
        }
    }

    private void printLines(String[] lines) {
        for (String line : lines) {
            System.out.println(line);
        }
    }
}
