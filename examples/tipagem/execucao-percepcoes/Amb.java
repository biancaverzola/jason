import jason.asSyntax.*;
import jason.environment.*;

public class Amb extends Environment {
    @Override
    public void init(String[] args) {
        addPercept(Literal.parseLiteral("temperatura(forno, \"quente\")"));
    }
}
