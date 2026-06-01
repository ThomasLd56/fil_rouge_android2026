package edu.tleduey.filrouge;

public class UrbanFactory implements AccidentFactory {
    @Override
    public Issue createIssue(String title, String description, Status status, String time) {
        String id = java.util.UUID.randomUUID().toString();
        Priority priority = Priority.LOW;

        UrbanIssue urbanIssue = new UrbanIssue(
                id,
                title,
                description,
                time,
                priority,
                status
        );

        urbanIssue.addObserver(EmergencyService.getInstance());
        return urbanIssue;
    }
}
