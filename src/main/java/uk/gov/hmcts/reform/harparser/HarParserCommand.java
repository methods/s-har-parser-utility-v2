package uk.gov.hmcts.reform.harparser;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

import java.io.File;

@Component
@Command(
    name = "har-parser",
    description = "A high-performance utility to convert massive HAR files into Postman Collections.",
    mixinStandardHelpOptions = true // automatically adds the -h/--help flags
)
public final class HarParserCommand implements CommandLineRunner, Runnable {

    @Option(names = {"-i", "--input"}, required = true, description = "Path to the source .har file")
        private File inputFile;

    @Option(names = {"-o", "--output"}, required = true, description = "Path to where the Postman .json should be " +
        "saved")
        private File outputFile;

    @Option(names = {"-f", "--filter"}, required = true, description = "Only include requests matching this URL pattern")
    private String urlFilter;

    // Required and only method
    // it passes the raw terminal arguments into Picocli to parse them
    @Override
        //<-- trailing ... allows the method to accept zero or many String arguments.
        // Inside the method, args behaves exactly like a standard array (String[])
        public void run(String... args) {
            new CommandLine(this).execute(args);
        }

    // This is the actual method that runs AFTER Picocli successfully parses the flags
    @Override
    public void run() {
        System.out.println("Starting HAR Parser Utility...");
        System.out.println("Input File Selected: " + inputFile.getAbsolutePath());
        System.out.println("Output Destination: " + outputFile.getAbsolutePath());

        if (urlFilter != null) {
            System.out.println("Applying URL Filter: " + urlFilter);
        }

        // VALIDATION
        if (!inputFile.exists() || inputFile.length() == 0) {
            System.err.println("ERROR: Target file is missing or empty at: " + inputFile.getAbsolutePath());
            System.exit(1);
        }

    }


}
