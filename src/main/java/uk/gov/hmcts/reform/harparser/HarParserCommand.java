package uk.gov.hmcts.reform.harparser;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

import java.io.File;
import java.io.IOException;
import java.util.List;

@Component
@Command(
    name = "har-parser",
    description = "Converts HAR files into Postman Collections.",
    mixinStandardHelpOptions = true // automatically adds the -h/--help flags
)
public final class HarParserCommand implements CommandLineRunner, Runnable {

    private final HarParserService harParserService;

    public HarParserCommand(HarParserService harParserService) {
        this.harParserService = harParserService;
    }

    @Option(names = {"-i", "--input"}, required = true, description = "Source .har file")
    private File inputFile;

    @Option(names = {"-o", "--output"}, required = true, description = "Output .json file")
    private File outputFile;

    @Option(names = {"-f", "--filter"}, required = false, description = "URL filter pattern")
    private String urlFilter;


    // Required it passes the raw terminal arguments into Picocli to parse them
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

        // VALIDATION
        if (!inputFile.exists() || inputFile.length() == 0) {
            System.err.println("ERROR: Target file is missing or empty at: " + inputFile.getAbsolutePath());
            System.exit(1);
        }

        try {
            List<HarEntry> entries = harParserService.parsePostRequests(inputFile, urlFilter);
            System.out.println("SUCCESS: Extracted " + entries.size() + " POST requests.");

            // TODO Milestone 3: Pass 'entries' to a PostmanGenerator service

        } catch (IOException e) {
            System.err.println("FATAL: Failed to read HAR file: " + e.getMessage());
            System.exit(1);
        }

    }


}
