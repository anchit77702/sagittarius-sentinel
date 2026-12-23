package com.sagittarius.sentinel.preview;
import java.util.List;

public final class RouterDemo {
    record Case(String input, ExpertRouter.Stage expected) {}
    public static void main(String[] args) {
        if (args.length > 0) {
            var result = ExpertRouter.choose(String.join(" ", args));
            System.out.println(result.stage() + " | " + result.reason());
            return;
        }
        List<Case> cases = List.of(
            new Case("What is the capital of France?", ExpertRouter.Stage.TEXT),
            new Case("Explain a Python function", ExpertRouter.Stage.CODE),
            new Case("Refactor the entire codebase", ExpertRouter.Stage.LAPTOP_CODE),
            new Case("Create a calendar schedule", ExpertRouter.Stage.WORKFLOW),
            new Case("Read the selected photo", ExpertRouter.Stage.IMAGE),
            new Case("Transcribe this audio", ExpertRouter.Stage.AUDIO),
            new Case("Analyze the selected video", ExpertRouter.Stage.VIDEO),
            new Case("Do not open WhatsApp", ExpertRouter.Stage.NO_ACTION),
            new Case("Just quoting: open the app", ExpertRouter.Stage.NO_ACTION),
            new Case("", ExpertRouter.Stage.CLARIFY)
        );
        int passed = 0;
        for (Case test : cases) {
            var actual = ExpertRouter.choose(test.input()).stage();
            if(actual != test.expected()) throw new AssertionError(test.input() + " expected " + test.expected() + " got " + actual);
            System.out.println("PASS: " + test.expected() + " | " + test.input());
            passed++;
        }
        System.out.println("Verified " + passed + "/" + cases.size() + " synthetic route-selection cases. No tasks executed.");
    }
}
