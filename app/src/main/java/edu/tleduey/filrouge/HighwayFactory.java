package edu.tleduey.filrouge;

public class HighwayFactory implements AccidentFactory {
    @Override
    public Issue createIssue(String title, String description, Status status, String time) {
        String id = java.util.UUID.randomUUID().toString();
        Priority priority = Priority.HIGH;

        HighwayIssue highwayIssue = new HighwayIssue(
                id,
                title,
                description,
                time,
                priority,
                status
        );

        highwayIssue.addObserver(EmergencyService.getInstance());
        return highwayIssue;
    }
}
