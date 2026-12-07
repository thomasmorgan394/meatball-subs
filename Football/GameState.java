import java.util.Random;

public class GameState {
    private final Team home;
    private final Team away;
    private Team possession;

    private int quarter = 1;
    private int clockSeconds = 15 * 60;   // 15 minute quarters
    private int down = 1;
    private int yardsToGo = 10;
    private int fieldPosition = 25;       // yards from the offense's own end zone (0 to 100)

    public GameState(Team home, Team away) {
        this.home = home;
        this.away = away;
        this.possession = home;
    }

    public Team getPossession() {
        return possession;
    }

    public boolean isGameOver() {
        return quarter > 4;
    }

    // playType: 1 = run, 2 = short pass, 3 = deep pass, 4 = field goal, 5 = punt
    public void runPlay(int playType, Random random) {
        if (playType == 1) {
            rushPlay(random);
        } else if (playType == 2) {
            shortPass(random);
        } else if (playType == 3) {
            deepPass(random);
        } else if (playType == 4) {
            fieldGoal(random);
        } else {
            punt(random);
        }
        checkQuarter();
    }

    public String playName(int playType) {
        if (playType == 1) return "a run";
        if (playType == 2) return "a short pass";
        if (playType == 3) return "a deep pass";
        if (playType == 4) return "a field goal attempt";
        return "a punt";
    }

    // The computer opponent's play calling
    public int chooseComputerPlay(Random random) {
        int distance = (100 - fieldPosition) + 17;   // field goal distance
        if (down == 4) {
            if (distance <= 50) {
                return 4;
            } else if (fieldPosition < 55) {
                return 5;
            } else {
                return 2;   // go for it
            }
        }
        int roll = random.nextInt(100);
        if (roll < 45) {
            return 1;
        } else if (roll < 80) {
            return 2;
        } else {
            return 3;
        }
    }

    // ----- Plays -----

    private void rushPlay(Random random) {
        clockSeconds -= 40;
        if (random.nextInt(100) < 3) {
            System.out.println("Fumble! Turnover.");
            turnover();
            return;
        }
        int yards = random.nextInt(11) - 1;   // -1 to 9 yards
        System.out.println("Run for " + yards + " yards.");
        advance(yards);
    }

    private void shortPass(Random random) {
        int roll = random.nextInt(100);
        if (roll < 3) {
            clockSeconds -= 20;
            System.out.println("Intercepted!");
            turnover();
        } else if (roll < 68) {
            clockSeconds -= 30;
            int yards = 4 + random.nextInt(9);   // 4 to 12 yards
            System.out.println("Short pass complete for " + yards + " yards.");
            advance(yards);
        } else {
            clockSeconds -= 10;
            System.out.println("Pass incomplete.");
            advance(0);
        }
    }

    private void deepPass(Random random) {
        int roll = random.nextInt(100);
        if (roll < 8) {
            clockSeconds -= 20;
            System.out.println("Intercepted!");
            turnover();
        } else if (roll < 40) {
            clockSeconds -= 30;
            int yards = 15 + random.nextInt(26);   // 15 to 40 yards
            System.out.println("Deep pass complete for " + yards + " yards!");
            advance(yards);
        } else {
            clockSeconds -= 10;
            System.out.println("Deep pass incomplete.");
            advance(0);
        }
    }

    private void fieldGoal(Random random) {
        clockSeconds -= 10;
        int distance = (100 - fieldPosition) + 17;
        int chance;
        if (distance <= 30) {
            chance = 95;
        } else if (distance <= 40) {
            chance = 85;
        } else if (distance <= 50) {
            chance = 65;
        } else if (distance <= 60) {
            chance = 30;
        } else {
            chance = 0;
        }
        System.out.println(distance + " yard field goal attempt...");
        if (random.nextInt(100) < chance) {
            System.out.println("It's good! " + possession.getName() + " scores 3 points.");
            possession.addPoints(3);
            startDrive(otherTeam(), 25);
        } else {
            System.out.println("The kick is no good! Turnover.");
            turnover();
        }
    }

    private void punt(Random random) {
        clockSeconds -= 15;
        int yards = 35 + random.nextInt(16); 
        int landing = fieldPosition + yards;
        System.out.println(possession.getName() + " punts " + yards + " yards.");
        if (landing >= 100) {
            System.out.println("Touchback.");
            startDrive(otherTeam(), 20);
        } else {
            startDrive(otherTeam(), 100 - landing);
        }
    }

    private void advance(int yards) {
        fieldPosition += yards;
        yardsToGo -= yards;
        if (fieldPosition >= 100) {
            touchdown();
        } else if (yardsToGo <= 0) {
            down = 1;
            yardsToGo = Math.min(10, 100 - fieldPosition);
            System.out.println("First down!");
        } else {
            down++;
            if (down > 4) {
                System.out.println("Turnover on downs!");
                turnover();
            }
        }
    }

    private void touchdown() {
        System.out.println("TOUCHDOWN " + possession.getName() + "! Extra point is good.");
        possession.addPoints(7);
        startDrive(otherTeam(), 25);
    }
    private void turnover() {
        startDrive(otherTeam(), 100 - fieldPosition);
        // Other team gets the ball where the play ended
    }

    private void startDrive(Team team, int position) {
        possession = team;
        fieldPosition = position;
        down = 1;
        yardsToGo = 10;
    }

    private Team otherTeam() {
        if (possession == home) {
            return away;
        }
        return home;
    }

    private void checkQuarter() {
        if (clockSeconds <= 0) {
            quarter++;
            clockSeconds = 15 * 60;
            if (quarter == 3) {
                System.out.println("--- Halftime ---");
                startDrive(away, 25);
            } else if (quarter <= 4) {
                System.out.println("--- End of quarter ---");
            }
        }
    }
    public void printStatus() {
        int minutes = clockSeconds / 60;
        int seconds = clockSeconds % 60;
        System.out.printf("Q%d %d:%02d | %s %d - %s %d | %s has the ball | %s & %d at %s%n",
                quarter, minutes, seconds,
                home.getName(), home.getScore(),
                away.getName(), away.getScore(),
                possession.getName(),
                ordinal(down), yardsToGo, describeFieldPosition());
    }

    public void printFinalScore() {
        System.out.println("===== FINAL =====");
        System.out.println(home.getName() + " " + home.getScore() + " - "
                + away.getName() + " " + away.getScore());
        if (home.getScore() > away.getScore()) {
            System.out.println(home.getName() + " win!");
        } else if (away.getScore() > home.getScore()) {
            System.out.println(away.getName() + " win!");
        } else {
            System.out.println("It's a tie!");
        }
    }

    private String describeFieldPosition() {
        if (fieldPosition <= 50) return "own " + fieldPosition;
        return "opp " + (100 - fieldPosition);
    }
    // This is just for clarification on where the ball/field position is

    private String ordinal(int n) {
        switch (n) {
            case 1: return "1st";
            case 2: return "2nd";
            case 3: return "3rd";
            default: return n + "th";
        }
    }
}
