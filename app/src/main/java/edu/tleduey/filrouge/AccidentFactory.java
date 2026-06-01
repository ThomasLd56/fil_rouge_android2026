package edu.tleduey.filrouge;

public interface AccidentFactory {
    Issue createIssue(String title, String description, Status status, String time);
}