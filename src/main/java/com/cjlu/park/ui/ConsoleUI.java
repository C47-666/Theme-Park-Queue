package com.cjlu.park.ui;

import com.cjlu.park.db.Database;
import com.cjlu.park.domain.Ride;
import com.cjlu.park.engine.Park;
import com.cjlu.park.engine.RunConfig;
import com.cjlu.park.engine.SimulationEngine;
import com.cjlu.park.observe.ConsoleReporter;
import com.cjlu.park.persist.RunComparator;
import com.cjlu.park.persist.RunRecord;
import com.cjlu.park.policy.ArrivalStrategy;
import com.cjlu.park.policy.FastPassRatioPolicy;
import com.cjlu.park.policy.FifoPolicy;
import com.cjlu.park.policy.PoissonArrival;
import com.cjlu.park.policy.QueuePolicy;
import com.cjlu.park.policy.UniformArrival;
import com.cjlu.park.policy.VipFirstPolicy;
import com.cjlu.park.service.SimulationService;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

/**
 * The console user interface. It reads and validates input, and delegates every
 * decision to the engine; it holds no simulation logic of its own.
 */
public class ConsoleUI {

    private final Scanner scanner = new Scanner(System.in);
    private final SimulationService service = new SimulationService(Database.getDefault());
    private final RunComparator comparator = new RunComparator();

    private Park park = service.getParkService().loadPark("CJLU Theme Park");
    private final Set<String> closedRides = new HashSet<>();
    private ArrivalStrategy arrival = new UniformArrival();
    private QueuePolicy policy = new FifoPolicy();
    private static final RunConfig DEFAULTS = RunConfig.defaults();

    private int arrivalRate = DEFAULTS.getArrivalRatePerMinute();
    private long seed = DEFAULTS.getSeed();
    private int openMinute = DEFAULTS.getOpenMinute();
    private int closeMinute = DEFAULTS.getCloseMinute();
    private boolean verbose = false;

    private SimulationEngine engine;
    private RunRecord lastRecord;
    private boolean lastRecordSaved;

    public void run() {
        printBanner();
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Choice: ");
            try {
                running = handle(choice);
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println(" !! " + e.getMessage());
            } catch (RuntimeException e) {
                // The interface must never terminate with a stack trace (FR-21).
                System.out.println(" !! Something went wrong: " + e.getMessage());
            }
        }
        System.out.println("Goodbye.");
    }

    private boolean handle(int choice) {
        switch (choice) {
            case 1:
                configurePark();
                return true;
            case 2:
                configureArrival();
                return true;
            case 3:
                configurePolicy();
                return true;
            case 4:
                startRun();
                return true;
            case 5:
                advanceClock();
                return true;
            case 6:
                runFullDay();
                return true;
            case 7:
                inspectLiveState();
                return true;
            case 8:
                showReport();
                return true;
            case 9:
                persistRun();
                return true;
            case 10:
                compareSavedRuns();
                return true;
            case 11:
                verbose = !verbose;
                System.out.println(" Verbose mode is now " + (verbose ? "ON" : "OFF") + ".");
                return true;
            case 0:
                return false;
            default:
                System.out.println(" !! Unknown option: " + choice
                        + ". Enter a number between 0 and 11.");
                return true;
        }
    }

    // ------------------------------------------------------------ actions
    private void configurePark() {
        System.out.println();
        System.out.println(" Rides in " + park.getName() + ":");
        List<Ride> rides = park.getRides();
        for (int i = 0; i < rides.size(); i++) {
            Ride ride = rides.get(i);
            System.out.printf("  %d) %-14s capacity=%-3d dwell=%-2d minHeight=%-4d %s%s%n",
                    i + 1, ride.getName(), ride.getCapacity(), ride.getDwellMin(),
                    ride.getMinHeightCm(), ride.isAvailableToday() ? "open" : "CLOSED",
                    ride.isPremium() ? " (premium)" : "");
        }
        System.out.println("  0) back");
        int index = readInt("Toggle which ride (0 to go back): ");
        if (index == 0) {
            return;
        }
        if (index < 1 || index > rides.size()) {
            throw new IllegalArgumentException("there is no ride number " + index
                    + "; choose between 1 and " + rides.size());
        }
        Ride ride = rides.get(index - 1);
        ride.setAvailableToday(!ride.isAvailableToday());
        ride.setOpen(ride.isAvailableToday());
        if (ride.isAvailableToday()) {
            closedRides.remove(ride.getName());
        } else {
            closedRides.add(ride.getName());
        }
        invalidateRun();
        System.out.println(" " + ride.getName() + " is now "
                + (ride.isAvailableToday() ? "open." : "closed for maintenance (FR-1)."));
    }

    private void configureArrival() {
        System.out.println();
        System.out.println(" Arrival pattern (FR-2):");
        System.out.println("  1) Uniform");
        System.out.println("  2) Poisson");
        int option = readInt("Choice: ");
        if (option == 1) {
            arrival = new UniformArrival();
        } else if (option == 2) {
            arrival = new PoissonArrival();
        } else {
            throw new IllegalArgumentException("choose 1 or 2, not " + option);
        }
        int rate = readInt("Guests per minute (0-200): ");
        if (rate < 0 || rate > 200) {
            throw new IllegalArgumentException("the arrival rate must be between 0 and 200");
        }
        arrivalRate = rate;
        invalidateRun();
        System.out.println(" Arrival pattern is now " + arrival.name()
                + " at " + arrivalRate + " guests/minute.");
    }

    private void configurePolicy() {
        System.out.println();
        System.out.println(" Queue policy (FR-3):");
        System.out.println("  1) First in, first out");
        System.out.println("  2) FastPass ratio");
        System.out.println("  3) VIP first");
        int option = readInt("Choice: ");
        if (option == 1) {
            policy = new FifoPolicy();
        } else if (option == 2) {
            int ratio = readInt("FastPass guests per regular guest (1-10): ");
            if (ratio < 1 || ratio > 10) {
                throw new IllegalArgumentException("the ratio must be between 1 and 10");
            }
            policy = new FastPassRatioPolicy(ratio);
        } else if (option == 3) {
            policy = new VipFirstPolicy();
        } else {
            throw new IllegalArgumentException("choose 1, 2 or 3, not " + option);
        }
        invalidateRun();
        System.out.println(" Queue policy is now " + policy.name() + ".");
    }

    private void startRun() {
        long chosenSeed = readLong("Random seed [" + seed + "]: ", seed);
        int chosenOpen = readInt("Opening minute [" + openMinute + "]: ", openMinute);
        int chosenClose = readInt("Closing minute [" + closeMinute + "]: ", closeMinute);
        if (chosenClose <= chosenOpen) {
            throw new IllegalArgumentException("the closing minute must be after the opening minute");
        }
        seed = chosenSeed;
        openMinute = chosenOpen;
        closeMinute = chosenClose;

        // Every run starts from a clean park. Reusing the previous Park object
        // would carry its queues and guests into the new day.
        park = service.getParkService().loadPark("CJLU Theme Park");
        for (Ride ride : park.getRides()) {
            if (closedRides.contains(ride.getName())) {
                ride.setAvailableToday(false);
                // The first engine tick would close it anyway, but the state
                // shown before that tick must already be closed.
                ride.setOpen(false);
            }
        }

        RunConfig config = new RunConfig(park.getName(), openMinute, closeMinute,
                arrivalRate, seed);
        engine = new SimulationEngine(park, config, arrival, policy);
        engine.addObserver(new ConsoleReporter(verbose));
        lastRecord = null;
        lastRecordSaved = false;
        System.out.println();
        System.out.println(" New run ready (FR-4).");
        System.out.println("   park       : " + config.getParkName());
        System.out.println("   hours      : " + openMinute + " to " + closeMinute
                + " minutes (" + config.getDayLength() + " simulated minutes)");
        System.out.println("   arrival    : " + arrival.name() + " at " + arrivalRate + "/min");
        System.out.println("   policy     : " + policy.name());
        System.out.println("   seed       : " + seed + "  (the same seed always reproduces this run)");
    }

    private void advanceClock() {
        SimulationEngine active = requireEngine();
        int minutes = readInt("Advance by how many minutes? ", 60);
        if (minutes < 0) {
            throw new IllegalArgumentException("minutes cannot be negative");
        }
        active.step(minutes);
        System.out.println(" Simulated minute is now " + active.getClock().now()
                + " of " + active.getConfig().getCloseMinute() + ".");
        if (active.isDayFinished()) {
            if (lastRecord != null) {
                System.out.println(" This run has already finished - use option 8 for the report.");
                return;
            }
            // Stepping past closing time is a normal way to finish a day. The
            // run still has to produce a record and offer to save it, otherwise
            // the user is left with no report and no way to persist the day.
            lastRecord = active.runDay();
            lastRecordSaved = false;
            System.out.println(" The park has closed; the report is shown below (FR-17).");
            promptToSave();
        }
    }

    private void runFullDay() {
        SimulationEngine active = requireEngine();
        if (active.isDayFinished()) {
            if (lastRecord == null) {
                lastRecord = active.runDay();
                lastRecordSaved = false;
            } else {
                new ConsoleReporter(false).onRunFinished(lastRecord);
            }
            System.out.println(" Done. The run report is shown below (FR-17).");
            promptToSave();
            return;
        }
        System.out.println();
        System.out.println(" Running the rest of the day...");
        lastRecord = active.runDay();
        lastRecordSaved = false;
        System.out.println(" Done. The run report is shown below (FR-17).");
        promptToSave();
    }

    /** Asks once whether the last completed run should go into the history. */
    private void promptToSave() {
        if (lastRecord == null) {
            return;
        }
        if (lastRecordSaved) {
            System.out.println(" This run is already saved as " + lastRecord.getRunId() + ".");
            return;
        }
        String answer = readLine("Save this run for later comparison? (y/n) [y]: ");
        if (answer.isEmpty() || answer.equalsIgnoreCase("y")) {
            try {
                service.save(lastRecord);
                lastRecordSaved = true;
                System.out.println(" Saved as " + lastRecord.getRunId() + " (FR-18).");
            } catch (RuntimeException e) {
                System.out.println(" !! The run could not be saved: " + e.getMessage());
            }
        }
    }

    private void inspectLiveState() {
        SimulationEngine active = requireEngine();
        System.out.println();
        System.out.println(" Live state at simulated minute " + active.getClock().now()
                + " of " + active.getConfig().getCloseMinute() + " (FR-20):");
        System.out.printf("  %-14s %8s %10s %10s %8s%n",
                "ride", "queue", "wait(min)", "on board", "status");
        for (Ride ride : active.getPark().getRides()) {
            System.out.printf("  %-14s %8d %10d %10d %8s%n",
                    ride.getName(), ride.getQueue().size(), ride.estimatedWait(),
                    ride.getOnBoard().size(), ride.isOpen() ? "open" : "closed");
        }
        System.out.println("  guests admitted so far: " + active.getStats().getArrivals());
    }

    private void showReport() {
        if (lastRecord == null) {
            System.out.println(" No run has been completed yet - use option 6 first.");
            return;
        }
        new ConsoleReporter(false).onRunFinished(lastRecord);
    }

    private void persistRun() {
        if (lastRecord == null) {
            System.out.println(" No run has been completed yet - use option 6 first.");
            return;
        }
        if (lastRecordSaved) {
            System.out.println(" " + lastRecord.getRunId() + " is already saved.");
            return;
        }
        try {
            service.save(lastRecord);
            lastRecordSaved = true;
            System.out.println(" Saved " + lastRecord.getRunId() + " (FR-18).");
        } catch (RuntimeException e) {
            System.out.println(" !! The run could not be saved: " + e.getMessage());
        }
    }

    private void compareSavedRuns() {
        List<RunRecord> saved = service.allRecords();
        if (saved.isEmpty()) {
            System.out.println(" No saved runs yet. Complete a run and save it first (FR-19).");
            return;
        }
        System.out.println();
        System.out.println(" Saved runs:");
        for (int i = 0; i < saved.size(); i++) {
            RunRecord record = saved.get(i);
            System.out.printf("  %d) %-46s policy=%-20s averageWait=%s%n",
                    i + 1, record.getRunId(), record.getPolicyName(),
                    record.getStats().containsKey("averageWait")
                            ? String.format("%.2f", record.getStats().get("averageWait")) : "-");
        }
        System.out.println(" Enter the numbers to compare, separated by commas (for example 1,2),");
        System.out.println(" or press Enter on its own to compare every saved run.");
        String answer = readLine("Selection: ").trim();

        List<RunRecord> selected = new ArrayList<>();
        if (answer.isEmpty()) {
            selected.addAll(saved);
        } else {
            for (String token : answer.split(",")) {
                String trimmed = token.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                int index;
                try {
                    index = Integer.parseInt(trimmed);
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("\"" + trimmed + "\" is not a run number");
                }
                if (index < 1 || index > saved.size()) {
                    throw new IllegalArgumentException("there is no saved run number " + index);
                }
                selected.add(saved.get(index - 1));
            }
        }
        if (selected.isEmpty()) {
            System.out.println(" Nothing selected.");
            return;
        }
        System.out.println();
        System.out.println(comparator.compare(selected));
    }

    /**
     * Throws the current run away when the configuration changes, so that a run
     * can never be reported under settings it was not simulated with.
     */
    private void invalidateRun() {
        if (engine != null) {
            engine = null;
            lastRecord = null;
            lastRecordSaved = false;
            System.out.println(" The current run was discarded - use option 4 to start a new one.");
        }
    }

    private SimulationEngine requireEngine() {
        if (engine == null) {
            throw new IllegalStateException("no run is active - use option 4 to start one");
        }
        return engine;
    }

    // ------------------------------------------------------------ input
    private void printBanner() {
        System.out.println("=========================================================");
        System.out.println(" Theme Park Queue Simulation and Decision Support System");
        System.out.println(" COMP603 / ENSE600 - Assignment 2 (Project 2)");
        System.out.println("=========================================================");
    }

    private void printMenu() {
        System.out.println();
        System.out.println("---------------------------------------------------------");
        System.out.println("  1) Configure park and rides            (FR-1)");
        System.out.println("  2) Configure arrival pattern            (FR-2)");
        System.out.println("  3) Configure queue policy               (FR-3)");
        System.out.println("  4) Start a new run                      (FR-4)");
        System.out.println("  5) Advance the clock                    (FR-5)");
        System.out.println("  6) Run the full park day                (FR-6)");
        System.out.println("  7) Inspect live state                   (FR-20)");
        System.out.println("  8) View statistics report               (FR-17)");
        System.out.println("  9) Persist the run                      (FR-18)");
        System.out.println(" 10) Compare saved runs                   (FR-19)");
        System.out.println(" 11) Toggle verbose tracing               (FR-21)");
        System.out.println("  0) Quit                                 (FR-21)");
        System.out.println("---------------------------------------------------------");
    }

    /**
     * Reads an integer, re-prompting until the input parses. This is what keeps
     * the interface free of exceptions under invalid input (FR-21).
     */
    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = nextLine();
            if (line.isEmpty()) {
                continue;
            }
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println(" !! \"" + line + "\" is not a whole number. Try again.");
            }
        }
    }

    /** Reads an integer, falling back to the default when the line is empty. */
    private int readInt(String prompt, int defaultValue) {
        System.out.print(prompt);
        String line = nextLine();
        if (line.isEmpty()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(line);
        } catch (NumberFormatException e) {
            System.out.println(" !! \"" + line + "\" is not a whole number; using "
                    + defaultValue + ".");
            return defaultValue;
        }
    }

    private long readLong(String prompt, long defaultValue) {
        System.out.print(prompt);
        String line = nextLine();
        if (line.isEmpty()) {
            return defaultValue;
        }
        try {
            return Long.parseLong(line);
        } catch (NumberFormatException e) {
            System.out.println(" !! \"" + line + "\" is not a whole number; using "
                    + defaultValue + ".");
            return defaultValue;
        }
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        return nextLine();
    }

    private String nextLine() {
        return scanner.hasNextLine() ? scanner.nextLine().trim() : "";
    }
}
