package Tambola;
import java.util.*;
interface Game {
    void startGame(Scanner scanner);
}
class InvalidTicketException extends Exception {
    public InvalidTicketException(String message) {
        super(message);
    }
}
class Player {
    private String playerName;
    private Ticket playerTicket;
    public Player(String playerName, Ticket playerTicket) {
        this.playerName = playerName;
        this.playerTicket = playerTicket;
    }
    public String getPlayerName() {
        return playerName;
    }
    public Ticket getPlayerTicket() {
        return playerTicket;
    }
}
class Ticket {
    private Set<Integer> ticketNumbers;
    private Set<Integer> markedNumbers;
    public Ticket(Set<Integer> ticketNumbers)
            throws InvalidTicketException {
        if (ticketNumbers == null || ticketNumbers.size() != 9)
            throw new InvalidTicketException(
                "Ticket must contain 9 different numbers");
        for (int number : ticketNumbers) {
            if (number < 1 || number > 90)
                throw new InvalidTicketException(
                    "Numbers must be between 1 and 90");
        }
        this.ticketNumbers = new LinkedHashSet<>(ticketNumbers);
        this.markedNumbers = new HashSet<>();
    }
    public void markNumber(int calledNumber) {
        if (ticketNumbers.contains(calledNumber))
            markedNumbers.add(calledNumber);
    }
    public boolean isCompleted() {
        return markedNumbers.size() == 9;
    }
    public void displayTicket() {
        System.out.println("Ticket: " + ticketNumbers);
        System.out.println("Marked: " + markedNumbers);
    }
}
class NumberCaller {
    private Set<Integer> calledNumbers;
    public NumberCaller() {
        calledNumbers = new HashSet<>();
    }
    public boolean validateNumber(int calledNumber)
            throws InvalidTicketException {
        if (calledNumber < 1 || calledNumber > 90)
            throw new InvalidTicketException(
                "Number must be between 1 and 90");
        if (!calledNumbers.add(calledNumber))
            throw new InvalidTicketException(
                "Number already called");
        return true;
    }
}
class TambolaGame implements Game {
    private List<Player> players;
    private NumberCaller numberCaller;
    public TambolaGame(List<Player> players) {
        this.players = players;
        numberCaller = new NumberCaller();
    }
    public void startGame(Scanner scanner) {
        System.out.println("\nTambola Game Started!");
        for (Player player : players) {
            System.out.println("\n" + player.getPlayerName());
            player.getPlayerTicket().displayTicket();
        }
        while (true) {
            System.out.print("\nEnter called number (0 to stop): ");
            int calledNumber = scanner.nextInt();
            if (calledNumber == 0) {
                System.out.println("Game stopped!");
                break;
            }
            try {
                numberCaller.validateNumber(calledNumber);
            } catch (InvalidTicketException exception) {
                System.out.println("Error: " + exception.getMessage());
                continue;
            }
            System.out.println("Called Number: " + calledNumber);
            for (Player player : players) {
                player.getPlayerTicket().markNumber(calledNumber);
                if (player.getPlayerTicket().isCompleted()) {
                    System.out.println("\nWinner: "
                            + player.getPlayerName());
                    player.getPlayerTicket().displayTicket();
                    return;
                }
            }
            for (Player player : players) {
                System.out.println("\n" + player.getPlayerName());
                player.getPlayerTicket().displayTicket();
            }
        }
    }
}
public class Main {
    public static Ticket generateTicket(Scanner scanner)
            throws InvalidTicketException {
        Set<Integer> ticketNumbers = new LinkedHashSet<>();
        System.out.println("Enter 9 different numbers (1-90):");
        for (int index = 1; index <= 9; index++) {
            int number = scanner.nextInt();

            if (number < 1 || number > 90)
                throw new InvalidTicketException(
                    "Number must be between 1 and 90");

            if (!ticketNumbers.add(number))
                throw new InvalidTicketException(
                    "Duplicate ticket number");
        }
        return new Ticket(ticketNumbers);
    }
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        try {
            runGame(scanner);
        } catch (InvalidTicketException exception) {
            System.out.println("Error: " + exception.getMessage());
        }
        scanner.close();
    }
    public static void runGame(Scanner scanner)
            throws InvalidTicketException {

        List<Player> playerList = new ArrayList<>();
        System.out.print("Enter number of players: ");
        int playerCount = scanner.nextInt();
        scanner.nextLine();
        if (playerCount <= 0)
            throw new InvalidTicketException(
                "At least one player is required");

        for (int index = 1; index <= playerCount; index++) {
            System.out.print("Enter player name: ");
            String playerName = scanner.nextLine();

            System.out.println("Ticket for " + playerName);

            Ticket playerTicket = generateTicket(scanner);
            scanner.nextLine();

            playerList.add(new Player(playerName, playerTicket));
        }
        new TambolaGame(playerList).startGame(scanner);
    }
}