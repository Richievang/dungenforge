package dungeonforge.states;

import dungeonforge.core.Monster;
import dungeonforge.core.Player;

public class StunnedState implements MonsterState {

    @Override
    public boolean canAct() {
        return false;
    }

    @Override
    public MonsterState next(Monster self, Player player) {
        return new HuntingState().next(self, player);
    }

    @Override
    public String label() {
        return "stunned";
    }
}
