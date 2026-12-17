package restaurant;

import restaurant.ui.ConsoleApp;
import restaurant.ui.DemoRunner;

/** Entry point. Run with --demo for the scripted walkthrough, otherwise interactive. */
public class Main {

    public static void main(String[] args) throws Exception {
        if (args.length > 0 && args[0].equals("--demo")) {
            DemoRunner.run();
        } else {
            new ConsoleApp().run();
        }
    }
}
