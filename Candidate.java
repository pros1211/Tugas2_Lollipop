import java.util.List;

public class Candidate {
    private Component circle;
    private Component line;

    public Candidate(Component circle, Component line) {
        this.circle = circle;
        this.line = line;
    }

    public Component getCircle() {
        return this.circle;
    }

    public Component getLine() {
        return this.line;
    }
}