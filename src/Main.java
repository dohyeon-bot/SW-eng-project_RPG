public class Main {

    public static void main(String[] args) {
        GameService service = new Game();
        ConsoleUI ui = new ConsoleUI(service);

        ui.run();
    }
}