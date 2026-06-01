package edu.tleduey.filrouge;

public interface ModelObservable {
    void addObserver(IssueObserver observer);
    void removeObserver(IssueObserver observer);
    void notifyObservers();
}
